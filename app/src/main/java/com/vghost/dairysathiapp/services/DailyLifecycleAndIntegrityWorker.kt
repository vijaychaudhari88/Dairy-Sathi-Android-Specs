package com.vghost.dairysathiapp.services

import android.content.Context
import androidx.room.withTransaction
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AiRecordEntity
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.CalvingRecordEntity
import com.vghost.dairysathiapp.data.local.entity.DataIntegrityLogEntity
import com.vghost.dairysathiapp.data.local.entity.FarmActivityEntity
import com.vghost.dairysathiapp.data.local.entity.HeatRecordEntity
import com.vghost.dairysathiapp.data.local.entity.PregnancyTestEntity
import com.vghost.dairysathiapp.data.local.entity.ProductionStatusEntity
import com.vghost.dairysathiapp.domain.model.ProductionDimension
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Slice2AgeGroup
import com.vghost.dairysathiapp.domain.rules.DailyLifeClock
import kotlinx.coroutines.yield
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.util.UUID

class DailyLifecycleAndIntegrityWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = overrideDb ?: DairySathiDatabase.build(applicationContext)
        val nowMs = overrideClockMs()
        val todayEpochDay = overrideEpochDayClock()
        var chunkCounter = 0

        val farmers = db.farmerDao().getAll()
        for (farmer in farmers) {
            val farmerId = farmer.farmerId
            chunkCounter += processLifecycleChunks(db, farmerId, todayEpochDay, nowMs)
            runEightCategoryIntegrityScan(db, farmerId, todayEpochDay, nowMs)
            runColdArchiveAndPurge(db, farmerId, todayEpochDay, nowMs)
        }

        lastProcessedChunkCount = chunkCounter
        DailyLifecycleScheduler.recordAuditRun(applicationContext, nowMs)
        return Result.success()
    }

    private suspend fun processLifecycleChunks(
        db: DairySathiDatabase,
        farmerId: String,
        todayEpochDay: Long,
        nowMs: Long
    ): Int {
        val activeAnimals = db.animalDao().getAllForFarmer(farmerId)
            .filter { it.status != "TRASHED" }
        val existingActivities = db.farmActivityDao().getForFarmer(farmerId)
        val loggedKeys = existingActivities.mapTo(HashSet()) { "${it.animalId}:${it.activityType}" }

        var chunks = 0
        for (chunk in activeAnimals.chunked(CHUNK_SIZE)) {
            db.withTransaction {
                for (animal in chunk) {
                    processAnimalLifecycle(db, animal, todayEpochDay, nowMs, loggedKeys)
                }
            }
            chunks++
            yield()
        }
        return chunks
    }

    private suspend fun processAnimalLifecycle(
        db: DairySathiDatabase,
        initialAnimal: AnimalEntity,
        todayEpochDay: Long,
        nowMs: Long,
        loggedKeys: MutableSet<String>
    ) {
        var animal = initialAnimal
        var changed = false
        val sex = runCatching { Sex.valueOf(animal.sex) }.getOrDefault(Sex.FEMALE)
        val currentGroup = animal.ageGroup?.let { runCatching { Slice2AgeGroup.valueOf(it) }.getOrNull() }

        // 1. Daily Life Clock age_group promotions (never HEIFER -> ADULT by age alone)
        if (animal.dobEpochDay != null && currentGroup != Slice2AgeGroup.ADULT) {
            val evaluated = DailyLifeClock.evaluateAgeGroup(
                sex = sex,
                dobEpochDay = animal.dobEpochDay,
                lactationNumber = animal.lactationNumber ?: 0,
                todayEpochDay = todayEpochDay,
                fallbackGroup = currentGroup
            )
            if (evaluated.name != animal.ageGroup) {
                val previous = animal.ageGroup
                animal = animal.copy(ageGroup = evaluated.name, updatedAt = nowMs)
                changed = true
                db.farmActivityDao().insert(
                    FarmActivityEntity(
                        activityId = UUID.randomUUID().toString(),
                        farmerId = animal.farmerId,
                        animalId = animal.animalId,
                        activityType = "AGE_GROUP_PROMOTION",
                        summaryKey = "activity.age_group_promoted",
                        summaryArgsJson = """{"from":"$previous","to":"${evaluated.name}"}""",
                        occurredAt = nowMs
                    )
                )
            }
        }

        // 48-month nulliparous Heifer Low Fertility advisory
        if (sex == Sex.FEMALE && animal.ageGroup == Slice2AgeGroup.HEIFER.name &&
            animal.lactationNumber == 0 && animal.dobEpochDay != null &&
            (todayEpochDay - animal.dobEpochDay) >= DailyLifeClock.LOW_FERTILITY_HEIFER_DAYS
        ) {
            logActivityOnce(
                db = db,
                loggedKeys = loggedKeys,
                farmerId = animal.farmerId,
                animalId = animal.animalId,
                activityType = "LOW_FERTILITY_ADVISORY",
                summaryKey = "activity.heifer_low_fertility",
                nowMs = nowMs
            )
        }

        // 2. Day-8 RECENTLY_CALVED expiry (leaves MILKING active)
        val postPartum = db.productionStatusDao()
            .getByAnimalDimension(animal.animalId, ProductionDimension.POST_PARTUM.name)
        if (postPartum != null && postPartum.stage == "RECENTLY_CALVED" &&
            animal.lastCalvingDateEpochDay != null &&
            (todayEpochDay - animal.lastCalvingDateEpochDay) > 7L
        ) {
            db.productionStatusDao().deactivateDimension(animal.animalId, ProductionDimension.POST_PARTUM.name)
        }

        // 3. Day-60 VWP expiry -> OPEN activation + Day-90+ Post-Calving Breeding Pending
        val reproStatus = db.productionStatusDao()
            .getByAnimalDimension(animal.animalId, ProductionDimension.REPRODUCTION.name)
        if (sex == Sex.FEMALE && animal.ageGroup == Slice2AgeGroup.ADULT.name &&
            animal.lastCalvingDateEpochDay != null
        ) {
            val daysPostCalving = todayEpochDay - animal.lastCalvingDateEpochDay
            if (daysPostCalving >= 60L && reproStatus == null) {
                db.productionStatusDao().insert(
                    ProductionStatusEntity(
                        productionId = UUID.randomUUID().toString(),
                        farmerId = animal.farmerId,
                        animalId = animal.animalId,
                        dimension = ProductionDimension.REPRODUCTION.name,
                        stage = "OPEN",
                        isActive = true,
                        createdAt = nowMs,
                        updatedAt = nowMs,
                        userRecordedAt = nowMs,
                        deviceLastModified = nowMs
                    )
                )
            }
            val noHeatSinceCalving = animal.lastHeatDateEpochDay == null ||
                animal.lastHeatDateEpochDay < animal.lastCalvingDateEpochDay
            val noAiSinceCalving = animal.lastBreedingDateEpochDay == null ||
                animal.lastBreedingDateEpochDay < animal.lastCalvingDateEpochDay
            if (daysPostCalving >= 90L && noHeatSinceCalving && noAiSinceCalving) {
                logActivityOnce(
                    db = db,
                    loggedKeys = loggedKeys,
                    farmerId = animal.farmerId,
                    animalId = animal.animalId,
                    activityType = "POST_CALVING_BREEDING_PENDING",
                    summaryKey = "breeding.alert.overdue_heat",
                    nowMs = nowMs
                )
            }
        }

        // 4. Day-5 grace warning & Day-8 is_grandfathered = true ratchet for PURCHASED animals
        if (animal.acquisitionType == "PURCHASED" && !animal.isGrandfathered) {
            val entryDay = animal.dateOfEntryEpochDay ?: animal.purchaseDateEpochDay
            if (entryDay != null) {
                val daysSinceEntry = todayEpochDay - entryDay
                if (daysSinceEntry >= 8L) {
                    animal = animal.copy(isGrandfathered = true, updatedAt = nowMs)
                    changed = true
                } else if (daysSinceEntry in 5L..7L) {
                    logActivityOnce(
                        db = db,
                        loggedKeys = loggedKeys,
                        farmerId = animal.farmerId,
                        animalId = animal.animalId,
                        activityType = "PURCHASE_GRACE_WARNING",
                        summaryKey = "activity.purchase_grace_warning",
                        nowMs = nowMs
                    )
                }
            }
        }

        // 5. Barren watchlist scans (365d no Heat/AI, 730d no confirmed pregnancy)
        val activeRepro = reproStatus?.stage
        if (sex == Sex.FEMALE && animal.ageGroup == Slice2AgeGroup.ADULT.name &&
            activeRepro != "BARREN" && activeRepro != "PREGNANT" &&
            animal.lastCalvingDateEpochDay != null
        ) {
            val daysSinceCalving = todayEpochDay - animal.lastCalvingDateEpochDay
            val noHeat = animal.lastHeatDateEpochDay == null ||
                animal.lastHeatDateEpochDay < animal.lastCalvingDateEpochDay
            val noAi = animal.lastBreedingDateEpochDay == null ||
                animal.lastBreedingDateEpochDay < animal.lastCalvingDateEpochDay
            if (daysSinceCalving >= 730L && animal.conceptionDateEpochDay == null) {
                logActivityOnce(
                    db = db,
                    loggedKeys = loggedKeys,
                    farmerId = animal.farmerId,
                    animalId = animal.animalId,
                    activityType = "BARREN_WATCHLIST_730D",
                    summaryKey = "breeding.alert.barren_730d",
                    nowMs = nowMs
                )
            } else if (daysSinceCalving >= 365L && noHeat && noAi) {
                logActivityOnce(
                    db = db,
                    loggedKeys = loggedKeys,
                    farmerId = animal.farmerId,
                    animalId = animal.animalId,
                    activityType = "BARREN_WATCHLIST_365D",
                    summaryKey = "breeding.alert.barren_365d",
                    nowMs = nowMs
                )
            }
        }

        if (changed) {
            db.animalDao().update(animal)
        }
    }

    private suspend fun runEightCategoryIntegrityScan(
        db: DairySathiDatabase,
        farmerId: String,
        todayEpochDay: Long,
        nowMs: Long
    ) {
        db.withTransaction {
            val animals = db.animalDao().getAllForFarmer(farmerId)
            val animalById = animals.associateBy { it.animalId }
            val heats = db.heatRecordDao().getAllForFarmer(farmerId)
            val ais = db.aiRecordDao().getAllForFarmer(farmerId)
            val aiById = ais.associateBy { it.aiId }
            val pds = db.pregnancyTestDao().getAllForFarmer(farmerId)
            val calvings = db.calvingRecordDao().getAllForFarmer(farmerId)
            val statuses = db.productionStatusDao().getAllForFarmer(farmerId)
            val txs = db.financialTransactionDao().getAllForFarmer(farmerId)
            val deletions = db.deletionMetadataDao().getAllForFarmer(farmerId)

            val logs = mutableListOf<DataIntegrityLogEntity>()

            // Scan 1: Orphaned records (excluding is_grandfathered == true)
            for (calving in calvings) {
                val mother = animalById[calving.animalId]
                if (mother != null && !mother.isGrandfathered && calving.linkedAiId == null) {
                    logs += logEntry(farmerId, "CALVING", calving.calvingId, "ORPHANED_RECORD", "WARNING", todayEpochDay, nowMs, "Calving missing linked_ai_id")
                }
            }
            for (pd in pds) {
                val animal = animalById[pd.animalId]
                if (animal != null && !animal.isGrandfathered && pd.linkedAiId == null) {
                    logs += logEntry(farmerId, "PREGNANCY_TEST", pd.testId, "ORPHANED_RECORD", "WARNING", todayEpochDay, nowMs, "PD missing linked_ai_id")
                }
            }
            for (tx in txs) {
                if (tx.isAutoGenerated && !tx.referenceJson.contains("linked_record_id")) {
                    logs += logEntry(farmerId, "FINANCIAL_TRANSACTION", tx.transactionId, "ORPHANED_RECORD", "ERROR", todayEpochDay, nowMs, "Auto-generated transaction missing linked_record_id")
                }
            }

            // Scan 2: Date conflicts (UTC / epoch day order & DOB/Exit bounds)
            for (pd in pds) {
                val ai = pd.linkedAiId?.let { aiById[it] }
                if (ai != null && pd.pdDateEpochDay < ai.aiDateEpochDay) {
                    logs += logEntry(farmerId, "PREGNANCY_TEST", pd.testId, "DATE_CONFLICT", "ERROR", todayEpochDay, nowMs, "pd_date < ai_date")
                }
                checkDobAndExitBounds(animalById[pd.animalId], pd.pdDateEpochDay, "PREGNANCY_TEST", pd.testId, farmerId, todayEpochDay, nowMs, logs)
            }
            for (calving in calvings) {
                val ai = calving.linkedAiId?.let { aiById[it] }
                if (ai != null && calving.calvingDateEpochDay < ai.aiDateEpochDay) {
                    logs += logEntry(farmerId, "CALVING", calving.calvingId, "DATE_CONFLICT", "ERROR", todayEpochDay, nowMs, "calving_date < ai_date")
                }
                checkDobAndExitBounds(animalById[calving.animalId], calving.calvingDateEpochDay, "CALVING", calving.calvingId, farmerId, todayEpochDay, nowMs, logs)
            }
            for (heat in heats) {
                checkDobAndExitBounds(animalById[heat.animalId], heat.heatDateEpochDay, "HEAT", heat.heatId, farmerId, todayEpochDay, nowMs, logs)
            }
            for (ai in ais) {
                checkDobAndExitBounds(animalById[ai.animalId], ai.aiDateEpochDay, "AI", ai.aiId, farmerId, todayEpochDay, nowMs, logs)
            }

            // Scan 3: Status inconsistencies
            val statusesByAnimal = statuses.groupBy { it.animalId }
            for (animal in animals.filter { it.status == "ACTIVE" }) {
                val active = statusesByAnimal[animal.animalId].orEmpty().filter { it.isActive }
                val dupDims = active.groupBy { it.dimension }.filter { it.value.size > 1 }
                if (dupDims.isNotEmpty()) {
                    logs += logEntry(farmerId, "ANIMAL", animal.animalId, "STATUS_INCONSISTENCY", "ERROR", todayEpochDay, nowMs, "Duplicate active stages in same dimension")
                }
                val repro = active.firstOrNull { it.dimension == ProductionDimension.REPRODUCTION.name }?.stage
                if (animal.conceptionDateEpochDay != null && repro != "PREGNANT") {
                    logs += logEntry(farmerId, "ANIMAL", animal.animalId, "STATUS_INCONSISTENCY", "ERROR", todayEpochDay, nowMs, "Conception date set without PREGNANT stage")
                }
                val lact = active.firstOrNull { it.dimension == ProductionDimension.LACTATION.name }?.stage
                if (animal.dryDateEpochDay != null && animal.dryDateEpochDay <= todayEpochDay && lact == "MILKING") {
                    logs += logEntry(farmerId, "ANIMAL", animal.animalId, "STATUS_INCONSISTENCY", "WARNING", todayEpochDay, nowMs, "Past dry_date with MILKING stage")
                }
            }

            // Scan 4: Missing expected records (PENDING AI > 85d without valid PD; PREGNANT > 320d Cow / > 350d Buffalo)
            val validPdByAi = pds.filter { pd ->
                val ai = pd.linkedAiId?.let { aiById[it] }
                ai != null && pd.pdDateEpochDay >= ai.aiDateEpochDay
            }.groupBy { it.linkedAiId }
            for (ai in ais) {
                if ((todayEpochDay - ai.aiDateEpochDay) > 85L && validPdByAi[ai.aiId].isNullOrEmpty()) {
                    logs += logEntry(farmerId, "AI", ai.aiId, "MISSING_EXPECTED_RECORD", "WARNING", todayEpochDay, nowMs, "AI > 85d without PD")
                }
            }
            for (animal in animals.filter { it.status == "ACTIVE" && it.conceptionDateEpochDay != null }) {
                val maxDays = if (animal.species == "BUFFALO") 350L else 320L
                if ((todayEpochDay - animal.conceptionDateEpochDay!!) > maxDays) {
                    logs += logEntry(farmerId, "ANIMAL", animal.animalId, "MISSING_EXPECTED_RECORD", "ERROR", todayEpochDay, nowMs, "PREGNANT past max gestation without calving")
                }
            }

            // Scan 5: Broken mother_id/father_id & duplicate active tag_number/name
            val activeAnimals = animals.filter { it.status == "ACTIVE" }
            for (animal in activeAnimals) {
                if (animal.motherId != null && !animalById.containsKey(animal.motherId)) {
                    logs += logEntry(farmerId, "ANIMAL", animal.animalId, "BROKEN_LINEAGE_OR_DUPLICATE", "WARNING", todayEpochDay, nowMs, "Broken mother_id")
                }
                if (animal.fatherId != null && !animalById.containsKey(animal.fatherId)) {
                    logs += logEntry(farmerId, "ANIMAL", animal.animalId, "BROKEN_LINEAGE_OR_DUPLICATE", "WARNING", todayEpochDay, nowMs, "Broken father_id")
                }
            }
            activeAnimals.mapNotNull { it.tagNumber }.groupingBy { it }.eachCount().filter { it.value > 1 }.keys.forEach { dupTag ->
                logs += logEntry(farmerId, "ANIMAL", dupTag, "BROKEN_LINEAGE_OR_DUPLICATE", "ERROR", todayEpochDay, nowMs, "Duplicate active tag_number")
            }
            activeAnimals.groupingBy { it.name }.eachCount().filter { it.value > 1 }.keys.forEach { dupName ->
                logs += logEntry(farmerId, "ANIMAL", dupName, "BROKEN_LINEAGE_OR_DUPLICATE", "ERROR", todayEpochDay, nowMs, "Duplicate active name")
            }

            // Scan 6: Incomplete Quick-Entry stats counted WITHOUT mutating animals.updated_at
            val incompleteCount = activeAnimals.count { it.dobEpochDay == null || it.tagNumber == null || it.breed.isBlank() }
            if (incompleteCount > 0) {
                logs += logEntry(farmerId, "FARM", farmerId, "INCOMPLETE_QUICK_ENTRY", "INFO", todayEpochDay, nowMs, """{"incomplete_count":$incompleteCount}""")
            }

            // Scan 7: deletion_metadata consistency check & >30d Trash purge
            val pendingDeletionByAnimal = deletions.filter { it.entityType == "ANIMAL" && it.restoredAt == null }
                .associateBy { it.entityId }
            for (animal in animals) {
                if (animal.status == "TRASHED" && !pendingDeletionByAnimal.containsKey(animal.animalId)) {
                    logs += logEntry(farmerId, "ANIMAL", animal.animalId, "SOFT_DELETE_CONSISTENCY", "WARNING", todayEpochDay, nowMs, "TRASHED animal missing deletion_metadata")
                }
            }
            val expiredAnimals = db.deletionMetadataDao().getExpiredAnimals(nowMs).filter { it.farmerId == farmerId }
            if (expiredAnimals.isNotEmpty()) {
                db.animalDao().deleteByIds(expiredAnimals.map { it.entityId })
                db.deletionMetadataDao().deleteByIds(expiredAnimals.map { it.deletionId })
            }
            db.formDraftDao().deleteExpired(nowMs)
            db.backupRecordDao().deleteExpired(nowMs)

            // Scan 8: Self-healing recalculation of stale summary counters on animals
            val calvingsByAnimal = calvings.groupBy { it.animalId }
            val aisByAnimal = ais.groupBy { it.animalId }
            val heatsByAnimal = heats.groupBy { it.animalId }
            val pdsByAnimal = pds.groupBy { it.animalId }

            for (animal in animals.filter { it.status != "TRASHED" }) {
                val aCalvings = calvingsByAnimal[animal.animalId].orEmpty()
                val aAis = aisByAnimal[animal.animalId].orEmpty()
                val aHeats = heatsByAnimal[animal.animalId].orEmpty()
                val aPds = pdsByAnimal[animal.animalId].orEmpty()

                val expectedTotalCalvings = aCalvings.size
                val expectedLastCalving = aCalvings.maxOfOrNull { it.calvingDateEpochDay }
                val expectedLastAi = aAis.maxOfOrNull { it.aiDateEpochDay }
                val expectedLastHeat = aHeats.maxOfOrNull { it.heatDateEpochDay }
                val expectedAttempts = aAis.size
                val resetDay = maxOf(
                    expectedLastCalving ?: Long.MIN_VALUE,
                    aPds.filter { it.result == "POSITIVE" }.maxOfOrNull { it.pdDateEpochDay } ?: Long.MIN_VALUE
                )
                val expectedFailures = aAis.count { ai ->
                    ai.aiDateEpochDay > resetDay && aPds.any { it.linkedAiId == ai.aiId && it.result == "NEGATIVE" }
                }

                if (animal.totalCalvings != expectedTotalCalvings ||
                    animal.lastCalvingDateEpochDay != expectedLastCalving ||
                    animal.lastBreedingDateEpochDay != expectedLastAi ||
                    animal.lastHeatDateEpochDay != expectedLastHeat ||
                    animal.breedingAttempts != expectedAttempts ||
                    animal.consecutiveAiFailures != expectedFailures
                ) {
                    db.animalDao().update(
                        animal.copy(
                            motherId = animal.motherId?.takeIf { animalById.containsKey(it) },
                            fatherId = animal.fatherId?.takeIf { animalById.containsKey(it) },
                            totalCalvings = expectedTotalCalvings,
                            lastCalvingDateEpochDay = expectedLastCalving,
                            lastBreedingDateEpochDay = expectedLastAi,
                            lastHeatDateEpochDay = expectedLastHeat,
                            breedingAttempts = expectedAttempts,
                            consecutiveAiFailures = expectedFailures,
                            updatedAt = nowMs
                        )
                    )
                    logs += logEntry(farmerId, "ANIMAL", animal.animalId, "SUMMARY_COUNTER_REPAIRED", "INFO", todayEpochDay, nowMs, "Recalculated stale summary counters")
                }
            }

            logs.forEach { db.dataIntegrityLogDao().insert(it) }
        }
    }

    private suspend fun runColdArchiveAndPurge(
        db: DairySathiDatabase,
        farmerId: String,
        todayEpochDay: Long,
        nowMs: Long
    ) {
        val coldCutoff = todayEpochDay - COLD_ARCHIVE_DAYS
        val alertCutoff = todayEpochDay - DISMISSED_ALERT_RETENTION_DAYS

        db.withTransaction {
            val oldHeats = db.heatRecordDao().getAllForFarmer(farmerId).filter { it.heatDateEpochDay < coldCutoff }
            val oldAis = db.aiRecordDao().getAllForFarmer(farmerId).filter { it.aiDateEpochDay < coldCutoff }
            val oldPds = db.pregnancyTestDao().getAllForFarmer(farmerId).filter { it.pdDateEpochDay < coldCutoff }

            if (oldHeats.isNotEmpty() || oldAis.isNotEmpty() || oldPds.isNotEmpty()) {
                writeColdArchiveFile(farmerId, todayEpochDay, oldHeats, oldAis, oldPds)
                if (oldPds.isNotEmpty()) db.pregnancyTestDao().deleteByIds(oldPds.map { it.testId })
                if (oldAis.isNotEmpty()) db.aiRecordDao().deleteByIds(oldAis.map { it.aiId })
                if (oldHeats.isNotEmpty()) db.heatRecordDao().deleteByIds(oldHeats.map { it.heatId })
            }

            db.dismissedAlertArchiveDao().purgeExpiredForFarmer(farmerId, alertCutoff)
        }
    }

    private fun writeColdArchiveFile(
        farmerId: String,
        todayEpochDay: Long,
        heats: List<HeatRecordEntity>,
        ais: List<AiRecordEntity>,
        pds: List<PregnancyTestEntity>
    ) {
        val dir = File(applicationContext.filesDir, "cold_archive").apply { mkdirs() }
        val payload = JSONObject().apply {
            put("farmer_id", farmerId)
            put("archived_at_epoch_day", todayEpochDay)
            put("heat_records", JSONArray(heats.map { JSONObject().put("heat_id", it.heatId).put("animal_id", it.animalId).put("heat_date_epoch_day", it.heatDateEpochDay) }))
            put("ai_records", JSONArray(ais.map { JSONObject().put("ai_id", it.aiId).put("animal_id", it.animalId).put("ai_date_epoch_day", it.aiDateEpochDay) }))
            put("pregnancy_tests", JSONArray(pds.map { JSONObject().put("test_id", it.testId).put("animal_id", it.animalId).put("pd_date_epoch_day", it.pdDateEpochDay) }))
        }
        File(dir, "${farmerId}_archive_${todayEpochDay}.json").writeText(payload.toString())
    }

    private fun checkDobAndExitBounds(
        animal: AnimalEntity?,
        eventEpochDay: Long,
        entityType: String,
        entityId: String,
        farmerId: String,
        todayEpochDay: Long,
        nowMs: Long,
        logs: MutableList<DataIntegrityLogEntity>
    ) {
        if (animal == null) return
        if (animal.dobEpochDay != null && eventEpochDay < animal.dobEpochDay) {
            logs += logEntry(farmerId, entityType, entityId, "DATE_CONFLICT", "ERROR", todayEpochDay, nowMs, "event_date < dob")
        }
        if ((animal.status == "SOLD" || animal.status == "DECEASED") &&
            animal.exitDateEpochDay != null && eventEpochDay > animal.exitDateEpochDay
        ) {
            logs += logEntry(farmerId, entityType, entityId, "DATE_CONFLICT", "ERROR", todayEpochDay, nowMs, "event_date > exit_date")
        }
    }

    private suspend fun logActivityOnce(
        db: DairySathiDatabase,
        loggedKeys: MutableSet<String>,
        farmerId: String,
        animalId: String,
        activityType: String,
        summaryKey: String,
        nowMs: Long
    ) {
        val key = "$animalId:$activityType"
        if (loggedKeys.add(key)) {
            db.farmActivityDao().insert(
                FarmActivityEntity(
                    activityId = UUID.randomUUID().toString(),
                    farmerId = farmerId,
                    animalId = animalId,
                    activityType = activityType,
                    summaryKey = summaryKey,
                    summaryArgsJson = null,
                    occurredAt = nowMs
                )
            )
        }
    }

    private fun logEntry(
        farmerId: String,
        entityType: String,
        entityId: String?,
        category: String,
        severity: String,
        todayEpochDay: Long,
        nowMs: Long,
        message: String
    ) = DataIntegrityLogEntity(
        logId = UUID.randomUUID().toString(),
        farmerId = farmerId,
        entityType = entityType,
        entityId = entityId,
        checkCategory = category,
        severity = severity,
        descriptionJson = JSONObject().put("message", message).toString(),
        detectedAtEpochDay = todayEpochDay,
        createdAt = nowMs,
        updatedAt = nowMs,
        userRecordedAt = nowMs,
        deviceLastModified = nowMs
    )

    companion object {
        const val CHUNK_SIZE = 50
        const val COLD_ARCHIVE_DAYS = 730L
        const val DISMISSED_ALERT_RETENTION_DAYS = 365L

        @Volatile
        var lastProcessedChunkCount: Int = 0
            private set

        @Volatile
        private var overrideDb: DairySathiDatabase? = null

        @Volatile
        private var overrideClockMs: () -> Long = { System.currentTimeMillis() }

        @Volatile
        private var overrideEpochDayClock: () -> Long = { LocalDate.now().toEpochDay() }

        fun overrideDependencies(
            database: DairySathiDatabase,
            clockMs: () -> Long = { System.currentTimeMillis() },
            epochDayClock: () -> Long = { LocalDate.now().toEpochDay() }
        ) {
            overrideDb = database
            overrideClockMs = clockMs
            overrideEpochDayClock = epochDayClock
        }
    }
}
