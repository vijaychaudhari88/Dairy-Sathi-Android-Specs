package com.vghost.dairysathiapp.services

import android.content.Context
import androidx.room.withTransaction
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.DataIntegrityLogEntity
import com.vghost.dairysathiapp.data.local.entity.FarmActivityEntity
import com.vghost.dairysathiapp.domain.health.ClinicalSeverity
import com.vghost.dairysathiapp.domain.health.HealthScoreCalculator
import com.vghost.dairysathiapp.domain.health.HealthScoreInput
import com.vghost.dairysathiapp.domain.health.TreatmentOutcome
import kotlinx.coroutines.yield
import java.time.LocalDate
import java.util.UUID

class HealthAndWithdrawalAuditWorker(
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
            val animals = db.animalDao().getAllForFarmer(farmerId).filter { it.status != "TRASHED" }
            val chunks = animals.chunked(50)
            for (chunk in chunks) {
                chunkCounter++
                db.withTransaction {
                    for (animal in chunk) {
                        val milkExpired = animal.withdrawalEndEpochDay != null && todayEpochDay > animal.withdrawalEndEpochDay
                        val meatExpired = animal.meatWithdrawalUntilEpochDay != null && todayEpochDay > animal.meatWithdrawalUntilEpochDay
                        if (milkExpired || meatExpired) {
                            db.animalDao().update(
                                animal.copy(
                                    withdrawalEndEpochDay = if (milkExpired) null else animal.withdrawalEndEpochDay,
                                    meatWithdrawalUntilEpochDay = if (meatExpired) null else animal.meatWithdrawalUntilEpochDay,
                                    updatedAt = nowMs
                                )
                            )
                            if (milkExpired) {
                                db.farmActivityDao().insert(
                                    FarmActivityEntity(
                                        activityId = "act-${UUID.randomUUID()}",
                                        farmerId = farmerId,
                                        animalId = animal.animalId,
                                        activityType = "WITHDRAWAL_RELEASED",
                                        summaryKey = "health_withdrawal_cleared",
                                        summaryArgsJson = "{}",
                                        occurredAt = nowMs
                                    )
                                )
                            }
                        }

                        // Refresh stale health_score
                        val treatments = db.treatmentDao().getByAnimal(farmerId, animal.animalId)
                        val activeIllnesses = treatments.count { it.outcome == TreatmentOutcome.UNDER_TREATMENT.name }
                        val chronicCount = treatments.count { it.outcome == TreatmentOutcome.CHRONIC.name }
                        val completed = treatments.count { it.outcome == TreatmentOutcome.RESOLVED.name || it.outcome == TreatmentOutcome.RECOVERING.name }
                        val severeActive = treatments.any {
                            it.outcome == TreatmentOutcome.UNDER_TREATMENT.name &&
                                (it.severity == ClinicalSeverity.SEVERE.name || it.severity == ClinicalSeverity.CRITICAL.name)
                        }
                        val score = HealthScoreCalculator.compute(
                            HealthScoreInput(
                                onTimeVaccinationsWithin7Days = 0,
                                totalDueVaccinations = 0,
                                onTimeDewormingsWithin7Days = 0,
                                totalDueDewormings = 0,
                                diseaseEpisodesLast12Months = treatments.count { todayEpochDay - it.onsetEpochDay <= 365 },
                                recoveredCases = completed,
                                completedCases = completed,
                                fastRecoveredUnder3Days = 0,
                                chronicOrDiedCases = chronicCount + treatments.count { it.outcome == TreatmentOutcome.DIED.name || it.outcome == TreatmentOutcome.EUTHANIZED.name },
                                hasActiveTreatmentOrSevereIssue = activeIllnesses > 0 || severeActive,
                                activeIllnessCount = activeIllnesses,
                                chronicConditionCount = chronicCount,
                                overdueMandatoryVaccineCount = 0,
                                overdueDewormingCount = 0
                            )
                        )
                        if (score != animal.healthScore) {
                            db.animalDao().update(animal.copy(healthScore = score, updatedAt = nowMs))
                        }
                        // Escalate overdue EVP logs for this animal
                        val evpLogs = db.evpProtocolLogDao().getByAnimal(farmerId, animal.animalId)
                        for (log in evpLogs) {
                            if (log.outcomeStatus == "PENDING" && log.vetEscalationDueEpochMs <= nowMs && !log.escalatedToVet) {
                                db.evpProtocolLogDao().update(log.copy(escalatedToVet = true, updatedAt = nowMs, deviceLastModified = nowMs))
                            }
                        }
                    }
                }
                yield()
            }

            // Check broken auto-generated health expenses
            db.withTransaction {
                val txns = db.financialTransactionDao().getAutoGeneratedForFarmer(farmerId)
                for (txn in txns) {
                    if (!txn.referenceJson.contains("linked_record_id")) {
                        db.dataIntegrityLogDao().insert(
                            DataIntegrityLogEntity(
                                logId = "int-${UUID.randomUUID()}",
                                farmerId = farmerId,
                                entityType = "FINANCIAL_TRANSACTION",
                                entityId = txn.transactionId,
                                checkCategory = "HEALTH_LEDGER_ORPHAN",
                                severity = "HIGH",
                                descriptionJson = """{"messageKey":"integrity_health_ledger_missing_link"}""",
                                detectedAtEpochDay = todayEpochDay,
                                createdAt = nowMs,
                                updatedAt = nowMs,
                                userRecordedAt = nowMs,
                                deviceLastModified = nowMs
                            )
                        )
                    }
                }
            }
        }

        lastProcessedChunkCount = chunkCounter
        return Result.success()
    }

    companion object {
        var overrideDb: DairySathiDatabase? = null
        var overrideClockMs: () -> Long = { System.currentTimeMillis() }
        var overrideEpochDayClock: () -> Long = { LocalDate.now().toEpochDay() }
        var lastProcessedChunkCount: Int = 0
    }
}
