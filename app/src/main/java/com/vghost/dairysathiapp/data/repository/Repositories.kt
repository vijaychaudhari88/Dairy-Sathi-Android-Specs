package com.vghost.dairysathiapp.data.repository

import androidx.room.withTransaction
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.DeletionMetadataEntity
import com.vghost.dairysathiapp.data.local.entity.FormDraftEntity
import com.vghost.dairysathiapp.data.local.entity.ShedEntity
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.RestoreResult
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.model.TagConflict
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import com.vghost.dairysathiapp.domain.rules.PhoneticSearchMatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.util.UUID

class RoomAnimalRepository(
    private val db: DairySathiDatabase,
    private val phoneticMatcher: PhoneticSearchMatcher
) {
    private val animalDao = db.animalDao()
    private val deletionDao = db.deletionMetadataDao()

    fun observeAnimals(farmerId: FarmerId): Flow<List<Animal>> =
        animalDao.observeByFarmer(farmerId.value).map { list -> list.map { it.toDomain() } }

    fun observeAnimalById(farmerId: FarmerId, animalId: AnimalId): Flow<Animal?> =
        animalDao.observeById(farmerId.value, animalId.value).map { it?.toDomain() }

    suspend fun checkTagConflict(
        farmerId: FarmerId,
        tagNumber: String,
        excludeId: AnimalId? = null
    ): TagConflict {
        val normalized = AnimalDomainRules.normalizeTag(tagNumber) ?: return TagConflict.None
        val existing = animalDao.findByTagNumber(farmerId.value, normalized) ?: return TagConflict.None
        if (excludeId != null && existing.animalId == excludeId.value) return TagConflict.None
        val label = AnimalDomainRules.formatDisplayLabel(existing.name, existing.tagNumber)
        return when (AnimalStatus.valueOf(existing.status)) {
            AnimalStatus.ACTIVE -> TagConflict.ExistsInActive(AnimalId(existing.animalId), label)
            AnimalStatus.ARCHIVED -> TagConflict.ExistsInArchived(AnimalId(existing.animalId), label)
            AnimalStatus.TRASHED -> TagConflict.ExistsInTrash(AnimalId(existing.animalId), label)
        }
    }

    suspend fun isActiveNameTaken(
        farmerId: FarmerId,
        name: String,
        excludeId: AnimalId? = null
    ): Boolean {
        val trimmed = name.trim()
        val count = animalDao.countActiveByName(farmerId.value, trimmed)
        if (count == 0) return false
        if (excludeId == null) return true
        val existing = animalDao.getById(farmerId.value, excludeId.value)
        return !(existing != null && existing.status == AnimalStatus.ACTIVE.name && existing.name == trimmed && count == 1)
    }

    suspend fun upsertAnimal(animal: Animal): Result<Unit> = runCatching {
        require(AnimalDomainRules.validateAnimalName(animal.name)) { "Invalid animal name" }
        val normalizedTag = AnimalDomainRules.normalizeTag(animal.tagNumber)
        require(AnimalDomainRules.validateTagFormat(normalizedTag)) { "Invalid tag format" }
        val cleanRepro = AnimalDomainRules.normalizeReproStatus(animal.sex, animal.reproStatus)
        val tokens = phoneticMatcher.buildPhoneticTokens(
            name = animal.name,
            tagNumber = normalizedTag,
            previousTags = animal.previousTags,
            breed = animal.breed
        )
        val entity = animal.copy(tagNumber = normalizedTag, reproStatus = cleanRepro).toEntity(tokens)
        animalDao.upsert(entity)
    }

    suspend fun replaceTag(farmerId: FarmerId, animalId: AnimalId, newTag: String, nowEpochMs: Long): Result<Unit> = runCatching {
        val normalizedNew = AnimalDomainRules.normalizeTag(newTag)
        require(normalizedNew != null && AnimalDomainRules.validateTagFormat(normalizedNew)) { "Invalid replacement tag" }
        db.withTransaction {
            val current = animalDao.getById(farmerId.value, animalId.value) ?: error("Animal not found: ${animalId.value}")
            val updatedPrev = buildList {
                addAll(decodeStringList(current.previousTagsJson))
                current.tagNumber?.let { if (it != normalizedNew && !contains(it)) add(it) }
            }
            val tokens = phoneticMatcher.buildPhoneticTokens(
                name = current.name,
                tagNumber = normalizedNew,
                previousTags = updatedPrev,
                breed = current.breed
            )
            animalDao.replaceTagFields(
                farmerId = current.farmerId,
                animalId = current.animalId,
                newTag = normalizedNew,
                previousTagsJson = encodeStringList(updatedPrev),
                previousTagsSearch = updatedPrev.joinToString(" "),
                phoneticTokens = tokens,
                updatedAt = nowEpochMs
            )
        }
    }

    suspend fun softDeleteAnimal(farmerId: FarmerId, animalId: AnimalId, nowEpochMs: Long): Result<Unit> = runCatching {
        db.withTransaction {
            val current = animalDao.getById(farmerId.value, animalId.value) ?: error("Animal not found: ${animalId.value}")
            animalDao.updateStatus(current.farmerId, current.animalId, AnimalStatus.TRASHED.name, nowEpochMs)
            deletionDao.insert(
                DeletionMetadataEntity(
                    deletionId = UUID.randomUUID().toString(),
                    farmerId = current.farmerId,
                    entityType = "ANIMAL",
                    entityId = current.animalId,
                    parentEntityId = current.shedId,
                    deletedAt = nowEpochMs,
                    purgeAfter = nowEpochMs + THIRTY_DAYS_MS,
                    cascadePayloadJson = "{}"
                )
            )
        }
    }

    suspend fun restoreFromTrash(farmerId: FarmerId, animalId: AnimalId, overrideName: String? = null): RestoreResult {
        return db.withTransaction {
            val current = animalDao.getById(farmerId.value, animalId.value) ?: error("Animal not found: ${animalId.value}")
            val candidateName = (overrideName ?: current.name).trim()
            val collisions = animalDao.countActiveByName(current.farmerId, candidateName)
            if (collisions > 0) {
                val suffix = current.tagNumber ?: current.animalId.take(4).uppercase()
                RestoreResult.NameCollision(
                    conflictingName = candidateName,
                    suggestedName = "$candidateName-$suffix"
                )
            } else {
                val nowMs = System.currentTimeMillis()
                animalDao.restoreActive(current.farmerId, current.animalId, candidateName, nowMs)
                deletionDao.markRestored(current.animalId, nowMs)
                RestoreResult.Restored
            }
        }
    }

    suspend fun purgeExpiredTrash(nowEpochMs: Long) {
        db.withTransaction {
            val expired = deletionDao.getExpiredAnimals(nowEpochMs)
            if (expired.isEmpty()) return@withTransaction
            animalDao.deleteByIds(expired.map { it.entityId })
            deletionDao.deleteByIds(expired.map { it.deletionId })
        }
    }

    suspend fun searchOffline(farmerId: FarmerId, query: String): List<Animal> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return emptyList()
        val ftsQuery = buildFtsQuery(trimmed)
        if (ftsQuery.isNotEmpty()) {
            val ftsHits = animalDao.searchFts(farmerId.value, ftsQuery, limit = 200)
            if (ftsHits.isNotEmpty()) return ftsHits.map { it.toDomain() }
        }
        val qLower = trimmed.lowercase()
        val maxDist = if (qLower.length <= 4) 1 else 2
        val prefixCandidates = animalDao.listNonTrashedByPrefix(
            farmerId.value,
            "%${qLower.take(2)}%",
            limit = 200
        ).ifEmpty {
            animalDao.listNonTrashedByPrefix(farmerId.value, "%${qLower.take(1)}%", limit = 200)
        }.ifEmpty {
            animalDao.listNonTrashedBounded(farmerId.value, limit = 200)
        }
        return prefixCandidates.filter { entity ->
            entity.phoneticTokens.split(' ').any { token ->
                token.startsWith(qLower) ||
                    phoneticMatcher.boundedLevenshteinDistance(qLower, token, maxDistance = maxDist) != null
            }
        }.map { it.toDomain() }
    }

    suspend fun permanentlyDeleteAnimal(animalId: AnimalId, deletionId: String?) {
        db.withTransaction {
            animalDao.deleteByIds(listOf(animalId.value))
            if (deletionId != null) {
                deletionDao.deleteByIds(listOf(deletionId))
            }
        }
    }

    private fun buildFtsQuery(raw: String): String {
        val rawTokens = raw.split(Regex("\\s+"))
            .map { it.replace(Regex("[\"'*():]"), "").trim().lowercase() }
            .filter { it.isNotEmpty() }
        val phoneticVariants = rawTokens.flatMap { token ->
            val abugidaCollapsed = token.replace(Regex("(?<=[^aeiou])a"), "")
            listOf(
                token,
                abugidaCollapsed,
                token.replace("ou", "au").replace("oo", "u").replace("ee", "i").replace("aa", "a")
            )
        }
        val transliterated = phoneticMatcher.transliterateLatinToIndicKeys(raw)
        val allTerms = (phoneticVariants + transliterated).distinct().filter { it.isNotEmpty() }
        return allTerms.joinToString(" OR ") { "$it*" }
    }

    private fun Animal.toEntity(phoneticTokens: String) = AnimalEntity(
        animalId = animalId.value,
        farmerId = farmerId.value,
        tagNumber = tagNumber,
        previousTagsJson = encodeStringList(previousTags),
        previousTagsSearch = previousTags.joinToString(" "),
        phoneticTokens = phoneticTokens,
        name = name.trim(),
        species = species.name,
        breed = breed,
        sex = sex.name,
        ageEstimatorMode = ageEstimatorMode.name,
        dobEpochDay = dobEpochDay,
        ageGroup = ageGroup?.name,
        lactationNumber = lactationNumber,
        motherId = motherId?.value,
        fatherId = fatherId?.value,
        shedId = shedId?.value,
        reproStatus = reproStatus?.name,
        isQuarantined = isQuarantined,
        withdrawalEndEpochDay = withdrawalEndEpochDay,
        acquisitionType = acquisitionType.name,
        purchaseDateEpochDay = purchaseDateEpochDay,
        isGrandfathered = isGrandfatheredStored,
        photoPath = photoPath,
        status = status.name,
        createdAt = createdAtEpochMs,
        updatedAt = updatedAtEpochMs
    )

    private fun AnimalEntity.toDomain() = Animal(
        animalId = AnimalId(animalId),
        farmerId = FarmerId(farmerId),
        tagNumber = tagNumber,
        previousTags = decodeStringList(previousTagsJson),
        name = name,
        species = Species.valueOf(species),
        breed = breed,
        sex = Sex.valueOf(sex),
        ageEstimatorMode = AgeEstimatorMode.valueOf(ageEstimatorMode),
        dobEpochDay = dobEpochDay,
        ageGroup = ageGroup?.let { AgeGroup.valueOf(it) },
        lactationNumber = lactationNumber,
        motherId = motherId?.let { AnimalId(it) },
        fatherId = fatherId?.let { AnimalId(it) },
        shedId = shedId?.let { ShedId(it) },
        reproStatus = reproStatus?.let { ReproStatus.valueOf(it) },
        isQuarantined = isQuarantined,
        withdrawalEndEpochDay = withdrawalEndEpochDay,
        acquisitionType = AcquisitionType.valueOf(acquisitionType),
        purchaseDateEpochDay = purchaseDateEpochDay,
        isGrandfatheredStored = isGrandfathered,
        photoPath = photoPath,
        status = AnimalStatus.valueOf(status),
        createdAtEpochMs = createdAt,
        updatedAtEpochMs = updatedAt
    )

    private fun encodeStringList(items: List<String>): String =
        JSONArray(items).toString()

    private fun decodeStringList(json: String): List<String> {
        if (json.isBlank() || json == "[]") return emptyList()
        val arr = JSONArray(json)
        return List(arr.length()) { idx -> arr.getString(idx) }
    }

    companion object {
        private const val THIRTY_DAYS_MS = 30L * 86_400_000L
    }
}

class RoomShedRepository(private val db: DairySathiDatabase) {
    private val shedDao = db.shedDao()
    private val animalDao = db.animalDao()
    private val deletionDao = db.deletionMetadataDao()

    fun observeSheds(farmerId: FarmerId): Flow<List<ShedEntity>> =
        shedDao.observeActiveSheds(farmerId.value)

    suspend fun upsertShed(shed: ShedEntity): Result<Unit> = runCatching {
        shedDao.upsert(shed)
    }

    suspend fun softDeleteShed(shedId: ShedId, nowEpochMs: Long): Result<Unit> = runCatching {
        db.withTransaction {
            val shed = shedDao.getById(shedId.value) ?: error("Shed not found: ${shedId.value}")
            val activeCount = animalDao.countActiveInShed(shedId.value)
            require(activeCount == 0) { "Cannot delete shed with $activeCount active animals" }
            shedDao.markDeleted(shedId.value)
            deletionDao.insert(
                DeletionMetadataEntity(
                    deletionId = UUID.randomUUID().toString(),
                    farmerId = shed.farmerId,
                    entityType = "SHED",
                    entityId = shed.shedId,
                    parentEntityId = null,
                    deletedAt = nowEpochMs,
                    purgeAfter = nowEpochMs + 30L * 86_400_000L,
                    cascadePayloadJson = "{}"
                )
            )
        }
    }
}

class RoomDraftRepository(private val db: DairySathiDatabase) {
    private val draftDao = db.formDraftDao()

    suspend fun getDraft(
        farmerId: FarmerId,
        formType: String,
        targetEntityId: String = "NEW"
    ): FormDraftEntity? = draftDao.getDraft(farmerId.value, formType, targetEntityId)

    suspend fun upsertDraftNonCancellable(draft: FormDraftEntity) {
        withContext(NonCancellable) {
            draftDao.upsert(draft)
        }
    }

    suspend fun deleteDraft(farmerId: FarmerId, formType: String, targetEntityId: String = "NEW") {
        draftDao.deleteDraft(farmerId.value, formType, targetEntityId)
    }

    suspend fun pruneExpired(nowEpochMs: Long) {
        draftDao.deleteExpired(nowEpochMs)
    }
}
