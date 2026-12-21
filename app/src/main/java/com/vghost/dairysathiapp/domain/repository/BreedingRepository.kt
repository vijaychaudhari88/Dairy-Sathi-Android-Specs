package com.vghost.dairysathiapp.domain.repository

import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AiId
import com.vghost.dairysathiapp.domain.model.BreedingHubSummary
import com.vghost.dairysathiapp.domain.model.BreedingTimelineEvent
import com.vghost.dairysathiapp.domain.model.CalvingId
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.HeatId
import com.vghost.dairysathiapp.domain.model.HistoryId
import com.vghost.dairysathiapp.domain.model.Paise
import com.vghost.dairysathiapp.domain.model.PdId
import com.vghost.dairysathiapp.domain.model.RecordAiRequest
import com.vghost.dairysathiapp.domain.model.RecordCalvingRequest
import com.vghost.dairysathiapp.domain.model.RecordHeatRequest
import com.vghost.dairysathiapp.domain.model.RecordPdRequest
import kotlinx.coroutines.flow.Flow
import kotlin.Result

interface BreedingRepository {
    fun observeTab3Hub(farmerId: FarmerId, todayEpochDay: Long): Flow<BreedingHubSummary>
    fun observeAnimalTimeline(animalId: AnimalId): Flow<List<BreedingTimelineEvent>>
    suspend fun recordHeat(request: RecordHeatRequest): Result<HeatId>
    suspend fun recordAi(request: RecordAiRequest): Result<AiId>
    suspend fun verifyProxyHeat(heatId: HeatId, farmerId: FarmerId): Result<Unit>
    suspend fun recordPd(request: RecordPdRequest): Result<PdId>
    suspend fun recordCalving(request: RecordCalvingRequest): Result<CalvingId>
    suspend fun recordPregnancyLoss(
        farmerId: FarmerId,
        animalId: AnimalId,
        lossDateEpochDay: Long,
        phase: String,
        todayEpochDay: Long = lossDateEpochDay
    ): Result<Unit>
    suspend fun markAsBarren(farmerId: FarmerId, animalId: AnimalId, reason: String, todayEpochDay: Long): Result<Unit>
    suspend fun exitAnimal(
        farmerId: FarmerId,
        animalId: AnimalId,
        reason: String,
        exitEpochDay: Long,
        saleAmountPaise: Paise? = null
    ): Result<Unit>
    suspend fun restoreExitedAnimal(
        farmerId: FarmerId,
        animalId: AnimalId,
        todayEpochDay: Long,
        keepSaleIncome: Boolean = false
    ): Result<Unit>
    suspend fun updateAiRecord(
        aiId: AiId,
        newAiDateEpochDay: Long,
        newCostPaise: Paise?,
        todayEpochDay: Long
    ): Result<Unit>
    suspend fun deleteAiRecord(aiId: AiId): Result<Unit>
    suspend fun undoRecentEdit(historyId: HistoryId): Result<Unit>
    suspend fun deleteCalvingRecord(farmerId: FarmerId, calvingId: CalvingId): Result<Unit>
}
