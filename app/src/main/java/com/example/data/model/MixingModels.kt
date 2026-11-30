package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class DraftFlavor(
    val localId: Long,
    val name: String,
    val percentageText: String
)

data class CalculatorDraft(
    val targetVolumeMl: String = "60",
    val nicotineBaseMg: String = "48",
    val targetNicotineMg: String = "3",
    val pgShare: String = "50",
    val vgShare: String = "50",
    val waterPct: String = "0",
    val manualFlavorPct: String = "8",
    val flavors: List<DraftFlavor> = emptyList(),
    val linkedRecipeId: Long? = null,
    val linkedRecipeName: String? = null
)

data class FlavorVolume(
    val localId: Long,
    val name: String,
    val percentage: Double,
    val volumeMl: Double
)

data class MixingResult(
    val totalVolumeMl: Double = 0.0,
    val nicotineBaseMl: Double = 0.0,
    val nicotineBasePct: Double = 0.0,
    val waterMl: Double = 0.0,
    val waterPct: Double = 0.0,
    val totalFlavorMl: Double = 0.0,
    val totalFlavorPct: Double = 0.0,
    val flavorBreakdown: List<FlavorVolume> = emptyList(),
    val cleanBaseMl: Double = 0.0,
    val cleanBasePct: Double = 0.0,
    val cleanPgMl: Double = 0.0,
    val cleanVgMl: Double = 0.0,
    val totalBaseMl: Double = 0.0,
    val totalBasePct: Double = 0.0,
    val pgVgSum: Double = 100.0,
    val isExceedingVolume: Boolean = false
)
