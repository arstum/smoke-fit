package com.example.util

import com.example.data.model.CalculatorDraft
import com.example.data.model.FlavorVolume
import com.example.data.model.MixingResult
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.roundToInt

object MixingFormulaEngine {

    fun parseDouble(input: String): Double {
        val normalized = input.trim().replace(',', '.')
        return normalized.toDoubleOrNull() ?: 0.0
    }

    fun formatNumber(value: Double, decimals: Int = 2): String {
        val pattern = if (decimals <= 0) "0" else "0." + "#".repeat(decimals)
        val symbols = DecimalFormatSymbols(Locale.US)
        return DecimalFormat(pattern, symbols).format(value)
    }

    fun formatFixed(value: Double, decimals: Int = 1): String {
        val factor = when (decimals) {
            0 -> 1.0
            1 -> 10.0
            else -> 100.0
        }
        val rounded = (value * factor).roundToInt() / factor
        return String.format(Locale.US, "%.${decimals}f", rounded)
    }

    fun calculate(draft: CalculatorDraft): MixingResult {
        val totalVolume = parseDouble(draft.targetVolumeMl).coerceAtLeast(0.0)
        val nicBase = parseDouble(draft.nicotineBaseMg).coerceAtLeast(0.0)
        val targetNic = parseDouble(draft.targetNicotineMg).coerceAtLeast(0.0)
        val pgShare = parseDouble(draft.pgShare).coerceAtLeast(0.0)
        val vgShare = parseDouble(draft.vgShare).coerceAtLeast(0.0)
        val waterPctInput = parseDouble(draft.waterPct).coerceAtLeast(0.0)

        val flavorBreakdown = if (draft.flavors.isNotEmpty()) {
            draft.flavors.map { f ->
                val pct = parseDouble(f.percentageText).coerceAtLeast(0.0)
                FlavorVolume(
                    localId = f.localId,
                    name = f.name,
                    percentage = pct,
                    volumeMl = (totalVolume / 100.0) * pct
                )
            }
        } else {
            emptyList()
        }

        val effectiveFlavorPct = if (draft.flavors.isNotEmpty()) {
            flavorBreakdown.sumOf { it.percentage }
        } else {
            parseDouble(draft.manualFlavorPct).coerceAtLeast(0.0)
        }

        val pgVgSum = pgShare + vgShare
        if (totalVolume <= 0.0) {
            return MixingResult(pgVgSum = pgVgSum, flavorBreakdown = flavorBreakdown)
        }

        val waterMl = (totalVolume / 100.0) * waterPctInput
        val totalFlavorMl = (totalVolume / 100.0) * effectiveFlavorPct
        val nicBaseMl = if (targetNic > 0.0 && nicBase > 0.0) {
            (targetNic / nicBase) * totalVolume
        } else {
            0.0
        }

        val rawCleanBaseMl = totalVolume - nicBaseMl - waterMl - totalFlavorMl
        val isExceeding = rawCleanBaseMl < -0.001
        val cleanBaseMl = rawCleanBaseMl.coerceAtLeast(0.0)
        val totalBaseMl = cleanBaseMl + nicBaseMl

        val cleanPgMl = if (pgVgSum > 0.0) cleanBaseMl * (pgShare / pgVgSum) else 0.0
        val cleanVgMl = if (pgVgSum > 0.0) cleanBaseMl * (vgShare / pgVgSum) else 0.0

        val onePct = totalVolume / 100.0
        return MixingResult(
            totalVolumeMl = totalVolume,
            nicotineBaseMl = nicBaseMl,
            nicotineBasePct = if (onePct > 0.0) nicBaseMl / onePct else 0.0,
            waterMl = waterMl,
            waterPct = if (onePct > 0.0) waterMl / onePct else 0.0,
            totalFlavorMl = totalFlavorMl,
            totalFlavorPct = if (onePct > 0.0) totalFlavorMl / onePct else 0.0,
            flavorBreakdown = flavorBreakdown,
            cleanBaseMl = cleanBaseMl,
            cleanBasePct = if (onePct > 0.0) cleanBaseMl / onePct else 0.0,
            cleanPgMl = cleanPgMl,
            cleanVgMl = cleanVgMl,
            totalBaseMl = totalBaseMl,
            totalBasePct = if (onePct > 0.0) totalBaseMl / onePct else 0.0,
            pgVgSum = pgVgSum,
            isExceedingVolume = isExceeding
        )
    }
}
