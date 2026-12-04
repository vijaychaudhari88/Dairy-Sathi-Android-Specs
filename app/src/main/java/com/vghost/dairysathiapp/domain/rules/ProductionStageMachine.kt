package com.vghost.dairysathiapp.domain.rules

import com.vghost.dairysathiapp.domain.model.MilkingOverride
import com.vghost.dairysathiapp.domain.model.ProductionDimension
import com.vghost.dairysathiapp.domain.model.ProductionStage

/**
 * Multi-stage `production_status` state machine.
 *
 * Enforces the lactation (`MILKING` ⊕ `DRY`) and reproduction
 * (`PREGNANT` ⊕ `OPEN` ⊕ `BARREN`) mutual exclusions, `milking_override`
 * (`AUTO` | `YES` | `NO`), and Day `0..7` `RECENTLY_CALVED` overlay.
 * Zero Android imports.
 */
object ProductionStageMachine {

    private val lactationStages = setOf(ProductionStage.MILKING, ProductionStage.DRY, ProductionStage.NA)
    private val reproductionStages = setOf(ProductionStage.PREGNANT, ProductionStage.OPEN, ProductionStage.BARREN, ProductionStage.NA)
    private val postPartumStages = setOf(ProductionStage.RECENTLY_CALVED, ProductionStage.NA)

    /**
     * Returns true iff every (dimension → stage) pairing is dimension-valid.
     * Because each dimension holds exactly one active stage, same-dimension
     * exclusions (`MILKING`⊕`DRY`, `PREGNANT`⊕`OPEN`⊕`BARREN`) are structural.
     */
    fun validateActiveStages(stages: Map<ProductionDimension, ProductionStage>): Boolean =
        stages.all { entry ->
            val dimension = entry.key
            val stage = entry.value
            when (dimension) {
                ProductionDimension.LACTATION -> stage in lactationStages
                ProductionDimension.REPRODUCTION -> stage in reproductionStages
                ProductionDimension.POST_PARTUM -> stage in postPartumStages
            }
        }

    fun applyQualifyingCalving(
        currentStages: Map<ProductionDimension, ProductionStage>,
        milkingOverride: MilkingOverride
    ): Map<ProductionDimension, ProductionStage> = currentStages.toMutableMap().apply {
        if (milkingOverride != MilkingOverride.NO) {
            this[ProductionDimension.LACTATION] = ProductionStage.MILKING
        }
        this[ProductionDimension.REPRODUCTION] = ProductionStage.OPEN
    }.toMap()

    fun applyPositivePd(
        currentStages: Map<ProductionDimension, ProductionStage>
    ): Map<ProductionDimension, ProductionStage> =
        currentStages.toMutableMap().apply {
            this[ProductionDimension.REPRODUCTION] = ProductionStage.PREGNANT
        }.toMap()

    fun applyNegativePdOrAutoFail(
        currentStages: Map<ProductionDimension, ProductionStage>
    ): Map<ProductionDimension, ProductionStage> =
        currentStages.toMutableMap().apply {
            this[ProductionDimension.REPRODUCTION] = ProductionStage.OPEN
        }.toMap()

    fun applyPregnancyLoss(
        currentStages: Map<ProductionDimension, ProductionStage>
    ): Map<ProductionDimension, ProductionStage> =
        currentStages.toMutableMap().apply {
            this[ProductionDimension.REPRODUCTION] = ProductionStage.OPEN
        }.toMap()

    fun applyDryOff(
        currentStages: Map<ProductionDimension, ProductionStage>,
        milkingOverride: MilkingOverride
    ): Map<ProductionDimension, ProductionStage> = currentStages.toMutableMap().apply {
        if (milkingOverride != MilkingOverride.YES) {
            this[ProductionDimension.LACTATION] = ProductionStage.DRY
        }
    }.toMap()
}
