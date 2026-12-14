package com.vghost.dairysathiapp.domain.repository

import com.vghost.dairysathiapp.domain.health.CMTScore
import com.vghost.dairysathiapp.domain.health.ChemicalClass
import com.vghost.dairysathiapp.domain.health.ClinicalSeverity
import com.vghost.dairysathiapp.domain.health.DehorningMethod
import com.vghost.dairysathiapp.domain.health.EvpRedFlagInput
import com.vghost.dairysathiapp.domain.health.IssueType
import com.vghost.dairysathiapp.domain.health.MastitisSeverity
import com.vghost.dairysathiapp.domain.health.QuarterClinicalState
import com.vghost.dairysathiapp.domain.health.TreatmentOutcome

data class BatchVaccinationItem(
    val id: String,
    val animalId: String,
    val vaccineType: String,
    val vaccineName: String,
    val doseNumber: Int,
    val administeredEpochDay: Long,
    val expiryEpochDay: Long? = null,
    val batchNumber: String? = null,
    val overrideReason: String? = null
)

data class BatchDewormingItem(
    val id: String,
    val animalId: String,
    val anthelminticName: String,
    val chemicalClass: ChemicalClass,
    val doseMl: Float? = null,
    val administeredEpochDay: Long,
    val expiryEpochDay: Long? = null,
    val batchId: String? = null,
    val milkWithdrawalDays: Int = 0,
    val meatWithdrawalDays: Int = 0,
    val overrideReason: String? = null
)

data class DehorningRequest(
    val id: String,
    val animalId: String,
    val method: DehorningMethod,
    val performedEpochDay: Long,
    val anesthesiaUsed: Boolean = false,
    val costPaise: Long = 0L
)

data class TreatmentRequest(
    val id: String,
    val animalId: String,
    val issueType: IssueType,
    val diagnosis: String,
    val onsetEpochDay: Long,
    val treatmentEpochDay: Long,
    val severity: ClinicalSeverity,
    val symptomsJson: String = "[]",
    val bodyTemperatureF: Float? = null,
    val treatmentType: String,
    val drugName: String? = null,
    val dosage: String? = null,
    val route: String? = null,
    val vetName: String? = null,
    val vetContactType: String? = null,
    val vetPhone: String? = null,
    val milkWithdrawalDays: Int = 0,
    val meatWithdrawalDays: Int = 0,
    val treatmentEndEpochDay: Long? = null,
    val outcome: TreatmentOutcome = TreatmentOutcome.UNDER_TREATMENT,
    val followUpRequired: Boolean = false,
    val followUpEpochDay: Long? = null,
    val photosJson: String = "[]",
    val costPaise: Long = 0L,
    val isQuarantineInfectious: Boolean = false,
    val governmentReportingDone: Boolean = false
)

data class MastitisRequest(
    val id: String,
    val animalId: String,
    val detectedEpochDay: Long,
    val quarterLf: CMTScore = CMTScore.NEGATIVE,
    val quarterRf: CMTScore = CMTScore.NEGATIVE,
    val quarterLh: CMTScore = CMTScore.NEGATIVE,
    val quarterRh: CMTScore = CMTScore.NEGATIVE,
    val quarterLfState: QuarterClinicalState = QuarterClinicalState.NORMAL,
    val quarterRfState: QuarterClinicalState = QuarterClinicalState.NORMAL,
    val quarterLhState: QuarterClinicalState = QuarterClinicalState.NORMAL,
    val quarterRhState: QuarterClinicalState = QuarterClinicalState.NORMAL,
    val mastitisSeverity: MastitisSeverity,
    val linkedTreatmentId: String? = null,
    val linkedEvpLogId: String? = null,
    val triggerMilkDropId: String? = null,
    val resolvedEpochDay: Long? = null
)

data class EvpLogRequest(
    val id: String,
    val animalId: String,
    val protocolCode: String,
    val conditionKey: String,
    val severity: ClinicalSeverity,
    val disclaimerAcknowledged: Boolean,
    val ingredientsSummary: String,
    val appliedEpochDay: Long,
    val outcomeStatus: String = "MONITORING",
    val escalatedToVet: Boolean = false,
    val escalationHours: Int = 24,
    val redFlagInput: EvpRedFlagInput? = null
)

interface HealthRepository {
    suspend fun logVaccinationBatch(
        farmerId: String,
        batchId: String,
        items: List<BatchVaccinationItem>,
        totalCostPaise: Long,
        nowEpochMs: Long
    ): Result<Unit>

    suspend fun logDewormingBatch(
        farmerId: String,
        batchId: String,
        items: List<BatchDewormingItem>,
        totalCostPaise: Long,
        nowEpochMs: Long
    ): Result<Unit>

    suspend fun logDehorning(
        farmerId: String,
        request: DehorningRequest,
        nowEpochMs: Long
    ): Result<Unit>

    suspend fun deleteDehorning(
        farmerId: String,
        id: String,
        todayEpochDay: Long,
        nowEpochMs: Long
    ): Result<Unit>

    suspend fun saveTreatment(
        farmerId: String,
        request: TreatmentRequest,
        nowEpochMs: Long
    ): Result<Unit>

    suspend fun deleteTreatment(
        farmerId: String,
        id: String,
        todayEpochDay: Long,
        nowEpochMs: Long
    ): Result<Unit>

    suspend fun setQuarantine(
        farmerId: String,
        animalId: String,
        reason: String,
        todayEpochDay: Long,
        nowEpochMs: Long
    ): Result<Unit>

    suspend fun clearQuarantine(
        farmerId: String,
        animalId: String,
        todayEpochDay: Long,
        clearanceNote: String,
        nowEpochMs: Long
    ): Result<Unit>

    suspend fun saveMastitisEpisode(
        farmerId: String,
        request: MastitisRequest,
        nowEpochMs: Long
    ): Result<Unit>

    suspend fun saveEvpLog(
        farmerId: String,
        request: EvpLogRequest,
        nowEpochMs: Long
    ): Result<Unit>
}
