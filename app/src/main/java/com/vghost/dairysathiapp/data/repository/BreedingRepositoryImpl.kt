package com.vghost.dairysathiapp.data.repository

import androidx.room.withTransaction
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AiRecordEntity
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.CalfDetailEntity
import com.vghost.dairysathiapp.data.local.entity.CalvingRecordEntity
import com.vghost.dairysathiapp.data.local.entity.EditHistoryEntity
import com.vghost.dairysathiapp.data.local.entity.FarmActivityEntity
import com.vghost.dairysathiapp.data.local.entity.FinancialTransactionEntity
import com.vghost.dairysathiapp.data.local.entity.HeatRecordEntity
import com.vghost.dairysathiapp.data.local.entity.PregnancyTestEntity
import com.vghost.dairysathiapp.data.local.entity.ProductionStatusEntity
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.AiId
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BreedingHubSummary
import com.vghost.dairysathiapp.domain.model.BreedingTimelineEvent
import com.vghost.dairysathiapp.domain.model.BullType
import com.vghost.dairysathiapp.domain.model.CalfBirthStatus
import com.vghost.dairysathiapp.domain.model.CalfCountType
import com.vghost.dairysathiapp.domain.model.CalvingId
import com.vghost.dairysathiapp.domain.model.ExitReason
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.HeatEntryMethod
import com.vghost.dairysathiapp.domain.model.HeatId
import com.vghost.dairysathiapp.domain.model.HeatIntensity
import com.vghost.dairysathiapp.domain.model.HistoryId
import com.vghost.dairysathiapp.domain.model.Paise
import com.vghost.dairysathiapp.domain.model.PdId
import com.vghost.dairysathiapp.domain.model.PdResult
import com.vghost.dairysathiapp.domain.model.PdTestOutcome
import com.vghost.dairysathiapp.domain.model.PendingAiAction
import com.vghost.dairysathiapp.domain.model.ProductionDimension
import com.vghost.dairysathiapp.domain.model.ProductionStage
import com.vghost.dairysathiapp.domain.model.RecordAiRequest
import com.vghost.dairysathiapp.domain.model.RecordCalvingRequest
import com.vghost.dairysathiapp.domain.model.RecordHeatRequest
import com.vghost.dairysathiapp.domain.model.RecordPdRequest
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.SemenType
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.repository.BreedingRepository
import com.vghost.dairysathiapp.domain.rules.CalvingDomainValidator
import com.vghost.dairysathiapp.domain.rules.EstrusAndAiCalculator
import com.vghost.dairysathiapp.domain.rules.PdAndBreedingKpiCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class BreedingRepositoryImpl(private val db: DairySathiDatabase) : BreedingRepository {

    private val animalDao = db.animalDao()
    private val productionStatusDao = db.productionStatusDao()
    private val heatRecordDao = db.heatRecordDao()
    private val aiRecordDao = db.aiRecordDao()
    private val pregnancyTestDao = db.pregnancyTestDao()
    private val calvingRecordDao = db.calvingRecordDao()
    private val calfDetailDao = db.calfDetailDao()
    private val financialTransactionDao = db.financialTransactionDao()
    private val editHistoryDao = db.editHistoryDao()
    private val farmActivityDao = db.farmActivityDao()

    override fun observeTab3Hub(farmerId: FarmerId, todayEpochDay: Long): Flow<BreedingHubSummary> =
        animalDao.observeByFarmer(farmerId.value).map { animals ->
            val inHeat = animals.count { it.reproStatus == ReproStatus.IN_HEAT.name }
            val bredAi = animals.count { it.reproStatus == ReproStatus.BRED_AI.name }
            val pregnant = animals.count { it.reproStatus == ReproStatus.PREGNANT.name }
            val dry = animals.count { it.reproStatus == ReproStatus.DRY.name }
            val overdueBreed = animals.count { it.lastBreedingDateEpochDay == null || todayEpochDay - it.lastBreedingDateEpochDay > 120 }
            val repeatBreeder = animals.count { it.consecutiveAiFailures >= 3 }
            BreedingHubSummary(
                farmerId = farmerId,
                todayEpochDay = todayEpochDay,
                inHeatCount = inHeat,
                bredAiCount = bredAi,
                pregnantCount = pregnant,
                dryCount = dry,
                overdueBreedCount = overdueBreed,
                repeatBreederCount = repeatBreeder,
                watchlistAnimalIds = animals
                    .filter { it.consecutiveAiFailures >= 3 || overdueBreedCondition(it, todayEpochDay) }
                    .map { AnimalId(it.animalId) }
            )
        }

    private fun overdueBreedCondition(a: AnimalEntity, todayEpochDay: Long): Boolean =
        a.lastBreedingDateEpochDay == null || todayEpochDay - a.lastBreedingDateEpochDay > 120

    override fun observeAnimalTimeline(animalId: AnimalId): Flow<List<BreedingTimelineEvent>> =
        throw UnsupportedOperationException("Timeline aggregation is implemented in T04")

    override suspend fun recordHeat(request: RecordHeatRequest): Result<HeatId> = runCatching {
        val heatId = HeatId(UUID.randomUUID().toString())
        val nowMs = System.currentTimeMillis()
        val (normalizedSymptoms, escalatedIntensity) =
            EstrusAndAiCalculator.normalizeSymptomsAndIntensity(request.symptoms, request.intensity)

        db.withTransaction {
            val current = animalDao.getById(request.farmerId.value, request.animalId.value) ?: error("Animal not found: ${request.animalId.value}")
            requireActiveFemale(current)

            if (current.reproStatus == ReproStatus.PREGNANT.name || current.reproStatus == ReproStatus.BARREN.name) {
                require(request.categoryCConfirmed) {
                    "Category C confirmation required for ${current.reproStatus} animal"
                }
            }

            heatRecordDao.upsert(
                HeatRecordEntity(
                    heatId = heatId.value,
                    farmerId = current.farmerId,
                    animalId = current.animalId,
                    heatDateEpochDay = request.heatDateEpochDay,
                    intensity = escalatedIntensity.name,
                    symptomsJson = normalizedSymptoms.joinToString(prefix = "[\"", postfix = "\"]", separator = "\",\"")
                        .let { if (normalizedSymptoms.isEmpty()) "[]" else it },
                    entryMethod = request.entryMethod.name,
                    notes = request.notes,
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )

            // Auto-fail prior pending AI when >= 36h (18+d Cow / 20+d Buffalo)
            val heatMs = request.heatTimestampMs ?: (request.heatDateEpochDay * MS_PER_DAY)
            val failureDelta = autoFailPendingAiIfEligible(current, heatMs, request.heatDateEpochDay, nowMs, force = false)

            val newFailures = current.consecutiveAiFailures + failureDelta
            animalDao.update(
                current.copy(
                    reproStatus = ReproStatus.IN_HEAT.name,
                    lastHeatDateEpochDay = request.heatDateEpochDay,
                    conceptionDateEpochDay = null,
                    expectedCalvingDateEpochDay = null,
                    dryDateEpochDay = null,
                    barrenReason = null,
                    barrenMarkedEpochDay = null,
                    consecutiveAiFailures = newFailures,
                    repeatBreederFlag = newFailures >= 3,
                    updatedAt = nowMs
                )
            )

            setProductionStage(current.farmerId, current.animalId, ProductionDimension.REPRODUCTION, ProductionStage.OPEN, nowMs)

            farmActivityDao.insert(
                FarmActivityEntity(
                    activityId = UUID.randomUUID().toString(),
                    farmerId = current.farmerId,
                    animalId = current.animalId,
                    activityType = "HEAT_RECORDED",
                    summaryKey = "ACTIVITY_HEAT_RECORDED",
                    summaryArgsJson = """{"intensity":"${escalatedIntensity.name}"}""",
                    occurredAt = nowMs
                )
            )
        }
        heatId
    }

    override suspend fun recordAi(request: RecordAiRequest): Result<AiId> = runCatching {
        val aiId = AiId(UUID.randomUUID().toString())
        val nowMs = System.currentTimeMillis()

        db.withTransaction {
            val current = animalDao.getById(request.farmerId.value, request.animalId.value) ?: error("Animal not found: ${request.animalId.value}")
            requireActiveFemale(current)

            // Inbreeding hard block
            if (!request.sireId.isNullOrBlank() && !current.fatherId.isNullOrBlank()) {
                require(request.sireId != current.fatherId) {
                    "Hard-blocked: inbreeding detected (Selected_Sire_ID == Animal.Sire_ID)"
                }
            }

            val aiMs = request.aiTimestampMs ?: (request.aiDateEpochDay * MS_PER_DAY + 10L * MS_PER_HOUR)
            val failureDelta = autoFailPendingAiIfEligible(
                current, aiMs, request.aiDateEpochDay, nowMs, force = request.autoFailConfirmed
            )

            // Resolve or create 48h backward proxy heat (unless explicitly skipped)
            val resolvedHeatId = request.heatId?.value ?: if (request.skipProxyHeat) {
                null
            } else {
                resolveOrCreateBackwardProxyHeat(
                    current = current,
                    aiEpochDay = request.aiDateEpochDay,
                    aiMs = aiMs,
                    nowMs = nowMs
                )
            }

            aiRecordDao.upsert(
                AiRecordEntity(
                    aiId = aiId.value,
                    farmerId = current.farmerId,
                    animalId = current.animalId,
                    heatId = resolvedHeatId,
                    aiDateEpochDay = request.aiDateEpochDay,
                    semenType = request.semenType.name,
                    bullType = request.bullType?.name,
                    sireId = request.sireId,
                    costPaise = request.costPaise?.value,
                    notes = request.notes,
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )

            val species = Species.valueOf(current.species)
            val expectedCalving = PdAndBreedingKpiCalculator.computeExpectedCalvingEpochDay(species, request.aiDateEpochDay)
            val newFailures = current.consecutiveAiFailures + failureDelta
            animalDao.update(
                current.copy(
                    reproStatus = ReproStatus.BRED_AI.name,
                    lastBreedingDateEpochDay = request.aiDateEpochDay,
                    expectedCalvingDateEpochDay = expectedCalving,
                    breedingAttempts = current.breedingAttempts + 1,
                    consecutiveAiFailures = newFailures,
                    repeatBreederFlag = newFailures >= 3,
                    updatedAt = nowMs
                )
            )

            setProductionStage(current.farmerId, current.animalId, ProductionDimension.REPRODUCTION, ProductionStage.OPEN, nowMs)

            if (request.costPaise != null && request.costPaise.value > 0L) {
                financialTransactionDao.insert(
                    FinancialTransactionEntity(
                        transactionId = UUID.randomUUID().toString(),
                        farmerId = current.farmerId,
                        animalId = current.animalId,
                        transactionType = "EXPENSE",
                        amountPaise = request.costPaise.value,
                        isAutoGenerated = true,
                        transactionDateEpochDay = request.aiDateEpochDay,
                        referenceJson = """{"type":"AI","id":"${aiId.value}"}""",
                        notes = "AI service",
                        createdAt = nowMs,
                        updatedAt = nowMs,
                        userRecordedAt = nowMs,
                        deviceLastModified = nowMs
                    )
                )
            }

            farmActivityDao.insert(
                FarmActivityEntity(
                    activityId = UUID.randomUUID().toString(),
                    farmerId = current.farmerId,
                    animalId = current.animalId,
                    activityType = "AI_RECORDED",
                    summaryKey = "ACTIVITY_AI_RECORDED",
                    summaryArgsJson = """{"semenType":"${request.semenType.name}"}""",
                    occurredAt = nowMs
                )
            )
        }
        aiId
    }

    override suspend fun verifyProxyHeat(heatId: HeatId, farmerId: FarmerId): Result<Unit> = runCatching {
        val heat = heatRecordDao.getById(heatId.value) ?: error("Heat not found: ${heatId.value}")
        require(heat.farmerId == farmerId.value) { "Heat does not belong to farmer" }
    }

    override suspend fun recordPd(request: RecordPdRequest): Result<PdId> = runCatching {
        val pdValidation = PdAndBreedingKpiCalculator.evaluatePdWindow(request.daysPostAi)
        require(!pdValidation.requiresHardBlock) { "Hard-blocked: PD cannot be recorded before 21 days post-AI" }

        val pdId = PdId(UUID.randomUUID().toString())
        val nowMs = System.currentTimeMillis()

        db.withTransaction {
            val current = animalDao.getById(request.farmerId.value, request.animalId.value) ?: error("Animal not found: ${request.animalId.value}")
            requireActiveFemale(current)

            val linkedAi = request.linkedAiId?.let { aiRecordDao.getById(it.value) }
            pregnancyTestDao.upsert(
                PregnancyTestEntity(
                    testId = pdId.value,
                    farmerId = current.farmerId,
                    animalId = current.animalId,
                    linkedAiId = linkedAi?.aiId ?: request.linkedAiId?.value,
                    pdDateEpochDay = request.pdDateEpochDay,
                    daysPostAi = request.daysPostAi,
                    outcome = request.outcome.name,
                    result = request.result.name,
                    notes = request.notes,
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )

            val species = Species.valueOf(current.species)
            when (request.outcome) {
                PdTestOutcome.PREGNANT -> {
                    val conceptionDay = linkedAi?.aiDateEpochDay ?: (request.pdDateEpochDay - request.daysPostAi)
                    val ecd = PdAndBreedingKpiCalculator.computeExpectedCalvingEpochDay(species, conceptionDay)
                    val dryDate = PdAndBreedingKpiCalculator.computeDryTargetEpochDay(species, ecd)
                    animalDao.update(
                        current.copy(
                            reproStatus = ReproStatus.PREGNANT.name,
                            conceptionDateEpochDay = conceptionDay,
                            expectedCalvingDateEpochDay = ecd,
                            dryDateEpochDay = dryDate,
                            barrenReason = null,
                            barrenMarkedEpochDay = null,
                            updatedAt = nowMs
                        )
                    )
                    setProductionStage(current.farmerId, current.animalId, ProductionDimension.REPRODUCTION, ProductionStage.PREGNANT, nowMs)
                }
                PdTestOutcome.NOT_PREGNANT -> {
                    val failures = current.consecutiveAiFailures + 1
                    animalDao.update(
                        current.copy(
                            reproStatus = ReproStatus.OPEN.name,
                            consecutiveAiFailures = failures,
                            repeatBreederFlag = failures >= 3,
                            conceptionDateEpochDay = null,
                            expectedCalvingDateEpochDay = null,
                            dryDateEpochDay = null,
                            updatedAt = nowMs
                        )
                    )
                    setProductionStage(current.farmerId, current.animalId, ProductionDimension.REPRODUCTION, ProductionStage.OPEN, nowMs)
                }
                PdTestOutcome.INCONCLUSIVE -> {
                    // Keep BRED_AI / PENDING
                }
            }

            if (request.costPaise != null && request.costPaise.value > 0L) {
                financialTransactionDao.insert(
                    FinancialTransactionEntity(
                        transactionId = UUID.randomUUID().toString(),
                        farmerId = current.farmerId,
                        animalId = current.animalId,
                        transactionType = "EXPENSE",
                        amountPaise = request.costPaise.value,
                        isAutoGenerated = true,
                        transactionDateEpochDay = request.pdDateEpochDay,
                        referenceJson = """{"type":"PD","id":"${pdId.value}"}""",
                        notes = "Pregnancy diagnosis",
                        createdAt = nowMs,
                        updatedAt = nowMs,
                        userRecordedAt = nowMs,
                        deviceLastModified = nowMs
                    )
                )
            }
        }
        pdId
    }

    override suspend fun recordCalving(request: RecordCalvingRequest): Result<CalvingId> = runCatching {
        val calvingId = CalvingId(UUID.randomUUID().toString())
        val nowMs = System.currentTimeMillis()

        db.withTransaction {
            val current = animalDao.getById(request.farmerId.value, request.animalId.value) ?: error("Animal not found: ${request.animalId.value}")
            requireActiveFemale(current)

            val species = Species.valueOf(current.species)
            var linkedAi = request.linkedAiId?.let { aiRecordDao.getById(it.value) }
                ?: aiRecordDao.getForAnimal(current.animalId).firstOrNull()

            // Category D placeholder backfill if missing AI
            if (linkedAi == null && request.placeholderBackfillIfMissingAi) {
                val placeholderAiDay = request.calvingDateEpochDay - species.standardGestationDays
                val placeholderAiId = UUID.randomUUID().toString()
                linkedAi = AiRecordEntity(
                    aiId = placeholderAiId,
                    farmerId = current.farmerId,
                    animalId = current.animalId,
                    heatId = null,
                    aiDateEpochDay = placeholderAiDay,
                    semenType = SemenType.CONVENTIONAL.name,
                    bullType = null,
                    sireId = null,
                    notes = "Category D placeholder backfill",
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
                aiRecordDao.upsert(linkedAi)
                pregnancyTestDao.upsert(
                    PregnancyTestEntity(
                        testId = UUID.randomUUID().toString(),
                        farmerId = current.farmerId,
                        animalId = current.animalId,
                        linkedAiId = placeholderAiId,
                        pdDateEpochDay = placeholderAiDay + 60L,
                        daysPostAi = 60,
                        outcome = PdTestOutcome.PREGNANT.name,
                        result = PdResult.POSITIVE.name,
                        notes = "Category D placeholder backfill",
                        createdAt = nowMs,
                        updatedAt = nowMs,
                        userRecordedAt = nowMs,
                        deviceLastModified = nowMs
                    )
                )
            }

            val dateDecision = CalvingDomainValidator.validateCalvingDates(
                species = species,
                calvingEpochDay = request.calvingDateEpochDay,
                aiEpochDay = linkedAi?.aiDateEpochDay,
                lastCalvingEpochDay = current.lastCalvingDateEpochDay,
                todayEpochDay = request.todayEpochDay
            )

            val gestationDays = linkedAi?.let { (request.calvingDateEpochDay - it.aiDateEpochDay).toInt() }
            val calfStatuses = if (request.calfCountType == CalfCountType.TWIN) {
                listOf(request.calf1BirthStatus, request.calf2BirthStatus ?: request.calfBirthStatus)
            } else {
                listOf(request.calf1BirthStatus)
            }
            val outcome = CalvingDomainValidator.evaluateOutcome(
                species = species,
                gestationDays = gestationDays,
                calfStatuses = calfStatuses,
                hasUterineProlapse = request.hasUterineProlapse
            )

            if (!outcome.createsCalvingRecord) {
                // Abortion (<250d Cow / <270d Buffalo)
                require(request.calvingDateEpochDay <= request.todayEpochDay) { "Future date blocked" }
                applyPregnancyLossInternal(current, request.calvingDateEpochDay, "ABORTION", nowMs)
                return@withTransaction
            }

            require(dateDecision.allowed) { "Calving date rejected by biological/inter-calving guard" }

            if (request.calfCountType == CalfCountType.TWIN &&
                request.calf1Tag != null && request.calf2Tag != null
            ) {
                require(CalvingDomainValidator.validateTwinTags(request.calf1Tag, request.calf2Tag)) {
                    "Twin tags must be non-blank and distinct (Calf1.Tag != Calf2.Tag)"
                }
            }

            calvingRecordDao.upsert(
                CalvingRecordEntity(
                    calvingId = calvingId.value,
                    farmerId = current.farmerId,
                    animalId = current.animalId,
                    linkedAiId = linkedAi?.aiId,
                    calvingDateEpochDay = request.calvingDateEpochDay,
                    calvingType = request.calvingType.name,
                    calfCountType = request.calfCountType.name,
                    calfBirthStatus = request.calfBirthStatus.name,
                    postCalvingHealth = request.postCalvingHealth.name,
                    notes = request.notes,
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )

            val nextLactation = if (outcome.incrementsLactation) (current.lactationNumber ?: 0) + 1 else (current.lactationNumber ?: 0)
            val nextAgeGroup = if (outcome.heiferToAdult && current.ageGroup == AgeGroup.HEIFER.name) {
                AgeGroup.ADULT.name
            } else {
                current.ageGroup
            }

            animalDao.update(
                current.copy(
                    ageGroup = nextAgeGroup,
                    lactationNumber = nextLactation,
                    totalCalvings = current.totalCalvings + 1,
                    lastCalvingDateEpochDay = request.calvingDateEpochDay,
                    reproStatus = ReproStatus.MILKING.name,
                    conceptionDateEpochDay = null,
                    expectedCalvingDateEpochDay = null,
                    dryDateEpochDay = null,
                    consecutiveAiFailures = 0,
                    repeatBreederFlag = false,
                    barrenReason = null,
                    barrenMarkedEpochDay = null,
                    updatedAt = nowMs
                )
            )

            setProductionStage(current.farmerId, current.animalId, ProductionDimension.LACTATION, ProductionStage.MILKING, nowMs)
            setProductionStage(current.farmerId, current.animalId, ProductionDimension.REPRODUCTION, ProductionStage.OPEN, nowMs)
            setProductionStage(current.farmerId, current.animalId, ProductionDimension.POST_PARTUM, ProductionStage.RECENTLY_CALVED, nowMs)

            // Create newborn calf animal(s) + calf_details
            val defaultCalfName = CalvingDomainValidator.buildNewbornCalfName(current.name, nextLactation)
            val calfSpecs = if (request.calfCountType == CalfCountType.TWIN) {
                listOf(
                    Triple(
                        request.calf1Name ?: defaultCalfName,
                        request.calf1Sex,
                        Pair(request.calf1Tag, request.calf1BirthStatus)
                    ),
                    Triple(
                        request.calf2Name ?: "$defaultCalfName-2",
                        request.calf2Sex ?: Sex.FEMALE,
                        Pair(request.calf2Tag, request.calf2BirthStatus ?: request.calfBirthStatus)
                    )
                )
            } else {
                listOf(
                    Triple(
                        request.calf1Name ?: defaultCalfName,
                        request.calf1Sex,
                        Pair(request.calf1Tag, request.calf1BirthStatus)
                    )
                )
            }

            calfSpecs.forEach { (calfName, calfSex, tagAndStatus) ->
                val (calfTag, birthStatus) = tagAndStatus
                val calfAnimalId = UUID.randomUUID().toString()
                val isDeceasedAtBirth = birthStatus == CalfBirthStatus.STILLBORN || birthStatus == CalfBirthStatus.DIED_SHORTLY_AFTER
                animalDao.insert(
                    AnimalEntity(
                        animalId = calfAnimalId,
                        farmerId = current.farmerId,
                        tagNumber = calfTag,
                        name = calfName,
                        species = current.species,
                        breed = current.breed,
                        sex = calfSex.name,
                        ageEstimatorMode = AgeEstimatorMode.ACTUAL.name,
                        dobEpochDay = request.calvingDateEpochDay,
                        ageGroup = AgeGroup.CALF.name,
                        lactationNumber = 0,
                        motherId = current.animalId,
                        fatherId = linkedAi?.sireId,
                        shedId = current.shedId,
                        reproStatus = null,
                        withdrawalEndEpochDay = null,
                        acquisitionType = AcquisitionType.BORN.name,
                        purchaseDateEpochDay = null,
                        photoPath = null,
                        status = if (isDeceasedAtBirth) AnimalStatus.ARCHIVED.name else AnimalStatus.ACTIVE.name,
                        dateOfEntryEpochDay = request.calvingDateEpochDay,
                        exitReason = if (isDeceasedAtBirth) ExitReason.DECEASED.name else null,
                        exitDateEpochDay = if (isDeceasedAtBirth) request.calvingDateEpochDay else null,
                        createdAt = nowMs,
                        updatedAt = nowMs
                    )
                )
                calfDetailDao.upsert(
                    CalfDetailEntity(
                        calfDetailId = UUID.randomUUID().toString(),
                        farmerId = current.farmerId,
                        animalId = current.animalId,
                        calvingId = calvingId.value,
                        calfAnimalId = calfAnimalId,
                        calfName = calfName,
                        calfBirthStatus = birthStatus.name,
                        createdAt = nowMs,
                        updatedAt = nowMs,
                        userRecordedAt = nowMs,
                        deviceLastModified = nowMs
                    )
                )
            }

            if (request.costPaise != null && request.costPaise.value > 0L) {
                financialTransactionDao.insert(
                    FinancialTransactionEntity(
                        transactionId = UUID.randomUUID().toString(),
                        farmerId = current.farmerId,
                        animalId = current.animalId,
                        transactionType = "EXPENSE",
                        amountPaise = request.costPaise.value,
                        isAutoGenerated = true,
                        transactionDateEpochDay = request.calvingDateEpochDay,
                        referenceJson = """{"type":"CALVING","id":"${calvingId.value}"}""",
                        notes = "Calving expense",
                        createdAt = nowMs,
                        updatedAt = nowMs,
                        userRecordedAt = nowMs,
                        deviceLastModified = nowMs
                    )
                )
            }
        }
        calvingId
    }

    override suspend fun recordPregnancyLoss(
        farmerId: FarmerId,
        animalId: AnimalId,
        lossDateEpochDay: Long,
        phase: String,
        todayEpochDay: Long
    ): Result<Unit> = runCatching {
        val nowMs = System.currentTimeMillis()
        db.withTransaction {
            val current = animalDao.getById(farmerId.value, animalId.value) ?: error("Animal not found: ${animalId.value}")
            requireActiveFemale(current)
            applyPregnancyLossInternal(current, lossDateEpochDay, phase, nowMs)
        }
    }

    private suspend fun applyPregnancyLossInternal(
        current: AnimalEntity,
        lossDateEpochDay: Long,
        phase: String,
        nowMs: Long
    ) {
        val species = Species.valueOf(current.species)
        val rebreedDays = if (species == Species.COW) 45L else 60L
        val activeLactation = productionStatusDao.getByAnimalDimension(current.animalId, ProductionDimension.LACTATION.name)
        val wasDry = activeLactation?.stage == ProductionStage.DRY.name || current.reproStatus == ReproStatus.DRY.name

        animalDao.update(
            current.copy(
                reproStatus = ReproStatus.OPEN.name,
                lifetimePregnancyLossCount = current.lifetimePregnancyLossCount + 1,
                lastPregnancyLossDateEpochDay = lossDateEpochDay,
                lastPregnancyLossPhase = phase,
                earliestRebreedDateEpochDay = lossDateEpochDay + rebreedDays,
                conceptionDateEpochDay = null,
                expectedCalvingDateEpochDay = null,
                dryDateEpochDay = null,
                dryEndedEarly = if (wasDry) true else current.dryEndedEarly,
                dryEndedEarlyReason = if (wasDry) "PREGNANCY_LOSS" else current.dryEndedEarlyReason,
                updatedAt = nowMs
            )
        )
        setProductionStage(current.farmerId, current.animalId, ProductionDimension.REPRODUCTION, ProductionStage.OPEN, nowMs)
    }

    override suspend fun markAsBarren(farmerId: FarmerId, animalId: AnimalId, reason: String, todayEpochDay: Long): Result<Unit> = runCatching {
        require(reason.isNotBlank()) { "Barren reason is required" }
        val nowMs = System.currentTimeMillis()
        db.withTransaction {
            val current = animalDao.getById(farmerId.value, animalId.value) ?: error("Animal not found: ${animalId.value}")
            requireActiveFemale(current)
            animalDao.update(
                current.copy(
                    reproStatus = ReproStatus.BARREN.name,
                    barrenReason = reason.trim(),
                    barrenMarkedEpochDay = todayEpochDay,
                    updatedAt = nowMs
                )
            )
            setProductionStage(current.farmerId, current.animalId, ProductionDimension.REPRODUCTION, ProductionStage.BARREN, nowMs)
        }
    }

    override suspend fun exitAnimal(
        farmerId: FarmerId,
        animalId: AnimalId,
        reason: String,
        exitEpochDay: Long,
        saleAmountPaise: Paise?
    ): Result<Unit> = runCatching {
        val nowMs = System.currentTimeMillis()
        db.withTransaction {
            val current = animalDao.getById(farmerId.value, animalId.value) ?: error("Animal not found: ${animalId.value}")
            animalDao.update(
                current.copy(
                    status = AnimalStatus.ARCHIVED.name,
                    exitReason = reason,
                    exitDateEpochDay = exitEpochDay,
                    updatedAt = nowMs
                )
            )
            if (reason == ExitReason.SOLD.name && saleAmountPaise != null && saleAmountPaise.value > 0L) {
                financialTransactionDao.insert(
                    FinancialTransactionEntity(
                        transactionId = UUID.randomUUID().toString(),
                        farmerId = current.farmerId,
                        animalId = current.animalId,
                        transactionType = "INCOME",
                        amountPaise = saleAmountPaise.value,
                        isAutoGenerated = true,
                        transactionDateEpochDay = exitEpochDay,
                        referenceJson = """{"type":"EXIT_SALE","id":"${current.animalId}"}""",
                        notes = "Animal sale",
                        createdAt = nowMs,
                        updatedAt = nowMs,
                        userRecordedAt = nowMs,
                        deviceLastModified = nowMs
                    )
                )
            }
        }
    }

    override suspend fun restoreExitedAnimal(
        farmerId: FarmerId,
        animalId: AnimalId,
        todayEpochDay: Long,
        keepSaleIncome: Boolean
    ): Result<Unit> = runCatching {
        val nowMs = System.currentTimeMillis()
        db.withTransaction {
            val current = animalDao.getById(farmerId.value, animalId.value) ?: error("Animal not found: ${animalId.value}")
            require(current.status == AnimalStatus.ARCHIVED.name) { "Animal is not archived" }
            animalDao.update(
                current.copy(
                    status = AnimalStatus.ACTIVE.name,
                    exitReason = null,
                    exitDateEpochDay = null,
                    updatedAt = nowMs
                )
            )
            if (!keepSaleIncome) {
                val linkedSaleIds = financialTransactionDao.getAutoGeneratedForAnimal(current.animalId)
                    .filter { it.referenceJson.contains("EXIT_SALE") }
                    .map { it.transactionId }
                if (linkedSaleIds.isNotEmpty()) {
                    financialTransactionDao.softDeleteByIds(linkedSaleIds, nowMs)
                }
            }
        }
    }

    override suspend fun updateAiRecord(
        aiId: AiId,
        newAiDateEpochDay: Long,
        newCostPaise: Paise?,
        todayEpochDay: Long
    ): Result<Unit> = runCatching {
        val nowMs = System.currentTimeMillis()
        db.withTransaction {
            val existing = aiRecordDao.getById(aiId.value) ?: error("AI record not found: ${aiId.value}")
            val linkedCalving = calvingRecordDao.getByLinkedAi(aiId.value)
            require(linkedCalving == null || existing.aiDateEpochDay == newAiDateEpochDay) {
                "Hard-blocked: calved AI date cannot be altered"
            }

            editHistoryDao.insert(
                EditHistoryEntity(
                    historyId = UUID.randomUUID().toString(),
                    farmerId = existing.farmerId,
                    entityType = "AI_RECORD",
                    entityId = existing.aiId,
                    fieldName = "aiDateEpochDay,costPaise",
                    oldValueJson = """{"aiDateEpochDay":${existing.aiDateEpochDay},"costPaise":${existing.costPaise ?: 0L}}""",
                    newValueJson = """{"aiDateEpochDay":$newAiDateEpochDay,"costPaise":${newCostPaise?.value ?: 0L}}""",
                    editedAtEpochDay = todayEpochDay,
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )

            aiRecordDao.update(
                existing.copy(
                    aiDateEpochDay = newAiDateEpochDay,
                    costPaise = newCostPaise?.value,
                    updatedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )

            // Cascade to linked financial_transactions
            val linkedTxs = financialTransactionDao.getAutoGeneratedForAnimal(existing.animalId)
                .filter { it.referenceJson.contains(existing.aiId) }
            if (linkedTxs.isNotEmpty()) {
                if (newCostPaise == null || newCostPaise.value <= 0L) {
                    financialTransactionDao.softDeleteByIds(linkedTxs.map { it.transactionId }, nowMs)
                } else {
                    linkedTxs.forEach { tx ->
                        financialTransactionDao.update(
                            tx.copy(
                                amountPaise = newCostPaise.value,
                                transactionDateEpochDay = newAiDateEpochDay,
                                updatedAt = nowMs,
                                deviceLastModified = nowMs
                            )
                        )
                    }
                }
            }
        }
    }

    override suspend fun deleteAiRecord(aiId: AiId): Result<Unit> = runCatching {
        val nowMs = System.currentTimeMillis()
        db.withTransaction {
            val existing = aiRecordDao.getById(aiId.value) ?: error("AI record not found: ${aiId.value}")
            require(calvingRecordDao.getByLinkedAi(aiId.value) == null) {
                "Hard-blocked: calved AI record cannot be deleted"
            }
            aiRecordDao.softDeleteByIds(listOf(aiId.value))
            val linkedTxIds = financialTransactionDao.getAutoGeneratedForAnimal(existing.animalId)
                .filter { it.referenceJson.contains(existing.aiId) }
                .map { it.transactionId }
            if (linkedTxIds.isNotEmpty()) {
                financialTransactionDao.softDeleteByIds(linkedTxIds, nowMs)
            }
        }
    }

    override suspend fun undoRecentEdit(historyId: HistoryId): Result<Unit> = runCatching {
        val nowMs = System.currentTimeMillis()
        db.withTransaction {
            val history = editHistoryDao.getById(historyId.value) ?: error("Edit history not found: ${historyId.value}")
            require(nowMs - history.createdAt <= 24L * 60L * 60L * 1000L) { "Edit older than 24h" }

            if (history.entityType == "AI_RECORD") {
                val ai = aiRecordDao.getById(history.entityId) ?: error("AI missing for undo")
                val oldDate = extractJsonLong(history.oldValueJson, "aiDateEpochDay") ?: ai.aiDateEpochDay
                val oldCost = extractJsonLong(history.oldValueJson, "costPaise")
                aiRecordDao.update(
                    ai.copy(
                        aiDateEpochDay = oldDate,
                        costPaise = oldCost?.takeIf { it > 0L },
                        updatedAt = nowMs,
                        deviceLastModified = nowMs
                    )
                )
                val linkedTxs = financialTransactionDao.getAutoGeneratedForAnimal(ai.animalId)
                    .filter { it.referenceJson.contains(ai.aiId) }
                linkedTxs.forEach { tx ->
                    if (oldCost != null && oldCost > 0L) {
                        financialTransactionDao.update(
                            tx.copy(
                                amountPaise = oldCost,
                                transactionDateEpochDay = oldDate,
                                updatedAt = nowMs,
                                deviceLastModified = nowMs
                            )
                        )
                    }
                }
            }
            editHistoryDao.deleteByIds(listOf(historyId.value))
        }
    }

    override suspend fun deleteCalvingRecord(farmerId: FarmerId, calvingId: CalvingId): Result<Unit> = runCatching {
        db.withTransaction {
            val calving = calvingRecordDao.getById(calvingId.value)
                ?: error("Calving not found: ${calvingId.value}")
            require(calving.farmerId == farmerId.value) {
                "Calving does not belong to farmer"
            }
            val linkedCalves = calfDetailDao.getByCalving(calvingId.value)
            require(linkedCalves.none { it.calfAnimalId != null && animalDao.getById(farmerId.value, it.calfAnimalId) != null }) {
                "Hard-blocked: calf_animal_id exists in animals"
            }
            calvingRecordDao.deleteByIds(listOf(calvingId.value))
            calfDetailDao.deleteByCalvingIds(listOf(calvingId.value))
        }
    }

    // ---------- Helpers ----------

    private fun requireActiveFemale(animal: AnimalEntity) {
        require(animal.status == AnimalStatus.ACTIVE.name) {
            "Hard-blocked: animal ${animal.animalId} is ${animal.status} (${animal.exitReason})"
        }
        require(animal.sex == Sex.FEMALE.name) {
            "Hard-blocked: male animal cannot receive female breeding event"
        }
    }

    private suspend fun setProductionStage(
        farmerId: String,
        animalId: String,
        dimension: ProductionDimension,
        stage: ProductionStage,
        nowMs: Long
    ) {
        productionStatusDao.deactivateDimension(animalId, dimension.name)
        productionStatusDao.upsert(
            ProductionStatusEntity(
                productionId = UUID.randomUUID().toString(),
                farmerId = farmerId,
                animalId = animalId,
                dimension = dimension.name,
                stage = stage.name,
                isActive = true,
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
    }

    private suspend fun autoFailPendingAiIfEligible(
        animal: AnimalEntity,
        newEventMs: Long,
        newEventEpochDay: Long,
        nowMs: Long,
        force: Boolean
    ): Int {
        val ais = aiRecordDao.getForAnimal(animal.animalId)
        val pds = pregnancyTestDao.getForAnimal(animal.animalId)
        val pendingAi = ais.firstOrNull { ai -> pds.none { it.linkedAiId == ai.aiId } } ?: return 0
        val pendingAiMs = pendingAi.aiDateEpochDay * MS_PER_DAY + 10L * MS_PER_HOUR
        val resolution = EstrusAndAiCalculator.evaluatePendingAiConflict(
            species = Species.valueOf(animal.species),
            pendingAiUtcMs = pendingAiMs,
            newEventUtcMs = newEventMs,
            isNewHeat = true
        )
        val shouldFail = resolution.action == PendingAiAction.AUTO_FAIL_CASCADE ||
            (force && resolution.action == PendingAiAction.PROMPT_AUTO_FAIL)
        if (!shouldFail) return 0

        pregnancyTestDao.upsert(
            PregnancyTestEntity(
                testId = UUID.randomUUID().toString(),
                farmerId = animal.farmerId,
                animalId = animal.animalId,
                linkedAiId = pendingAi.aiId,
                pdDateEpochDay = newEventEpochDay,
                daysPostAi = (newEventEpochDay - pendingAi.aiDateEpochDay).toInt().coerceAtLeast(0),
                outcome = PdTestOutcome.NOT_PREGNANT.name,
                result = PdResult.NEGATIVE.name,
                notes = "Auto-failed by subsequent heat/AI",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        return 1
    }

    private suspend fun resolveOrCreateBackwardProxyHeat(
        current: AnimalEntity,
        aiEpochDay: Long,
        aiMs: Long,
        nowMs: Long
    ): String {
        val existingHeats = heatRecordDao.getForAnimal(current.animalId)
        val sameDay = existingHeats.firstOrNull { it.heatDateEpochDay == aiEpochDay }
        if (sameDay != null) return sameDay.heatId

        val proxy = EstrusAndAiCalculator.computeBackwardProxyHeat(aiMs)
        val proxyDay = proxy.proxyUtcMs / MS_PER_DAY
        val existingOnProxyDay = existingHeats.firstOrNull { it.heatDateEpochDay == proxyDay }
        if (existingOnProxyDay != null) return existingOnProxyDay.heatId

        val proxyHeatId = UUID.randomUUID().toString()
        heatRecordDao.upsert(
            HeatRecordEntity(
                heatId = proxyHeatId,
                farmerId = current.farmerId,
                animalId = current.animalId,
                heatDateEpochDay = proxyDay,
                intensity = HeatIntensity.NOT_SPECIFIED.name,
                entryMethod = HeatEntryMethod.AUTO_FROM_AI.name,
                notes = "48h backward proxy heat",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        return proxyHeatId
    }

    private fun extractJsonLong(json: String, key: String): Long? =
        Regex(""""$key"\s*:\s*(\d+)""").find(json)?.groupValues?.getOrNull(1)?.toLongOrNull()

    private companion object {
        const val MS_PER_DAY = 86_400_000L
        const val MS_PER_HOUR = 3_600_000L
    }
}
