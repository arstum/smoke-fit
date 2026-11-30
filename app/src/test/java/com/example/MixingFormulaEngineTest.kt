package com.example

import com.example.data.model.CalculatorDraft
import com.example.data.model.DraftFlavor
import com.example.util.MixingFormulaEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MixingFormulaEngineTest {

    @Test
    fun `default 60ml 3mg 50-50 with 8pct flavor calculates exact volumes`() {
        val draft = CalculatorDraft(
            targetVolumeMl = "60",
            nicotineBaseMg = "48",
            targetNicotineMg = "3",
            pgShare = "50",
            vgShare = "50",
            waterPct = "0",
            manualFlavorPct = "8"
        )
        val result = MixingFormulaEngine.calculate(draft)

        assertFalse(result.isExceedingVolume)
        assertEquals(60.0, result.totalVolumeMl, 0.001)
        assertEquals(3.75, result.nicotineBaseMl, 0.001) // (3/48)*60
        assertEquals(4.8, result.totalFlavorMl, 0.001)  // 8% of 60
        assertEquals(51.45, result.cleanBaseMl, 0.001)  // 60 - 3.75 - 4.8
        assertEquals(25.725, result.cleanPgMl, 0.001)   // 50% of 51.45
        assertEquals(25.725, result.cleanVgMl, 0.001)   // 50% of 51.45
    }

    @Test
    fun `multi-flavor matrix overrides manual flavor percentage`() {
        val draft = CalculatorDraft(
            targetVolumeMl = "100",
            nicotineBaseMg = "100",
            targetNicotineMg = "6",
            pgShare = "30",
            vgShare = "70",
            waterPct = "2",
            manualFlavorPct = "99",
            flavors = listOf(
                DraftFlavor(1L, "Mango", "6"),
                DraftFlavor(2L, "Mint", "4")
            )
        )
        val result = MixingFormulaEngine.calculate(draft)

        assertFalse(result.isExceedingVolume)
        assertEquals(10.0, result.totalFlavorPct, 0.001)
        assertEquals(10.0, result.totalFlavorMl, 0.001)
        assertEquals(6.0, result.nicotineBaseMl, 0.001)
        assertEquals(2.0, result.waterMl, 0.001)
        assertEquals(82.0, result.cleanBaseMl, 0.001)
        assertEquals(24.6, result.cleanPgMl, 0.001)
        assertEquals(57.4, result.cleanVgMl, 0.001)
        assertEquals(2, result.flavorBreakdown.size)
        assertEquals(6.0, result.flavorBreakdown[0].volumeMl, 0.001)
        assertEquals(4.0, result.flavorBreakdown[1].volumeMl, 0.001)
    }

    @Test
    fun `exceeding 100 percent flags overflow and clamps clean base to zero`() {
        val draft = CalculatorDraft(
            targetVolumeMl = "30",
            nicotineBaseMg = "20",
            targetNicotineMg = "18",
            pgShare = "50",
            vgShare = "50",
            waterPct = "5",
            manualFlavorPct = "15"
        )
        val result = MixingFormulaEngine.calculate(draft)

        assertTrue(result.isExceedingVolume)
        assertEquals(0.0, result.cleanBaseMl, 0.001)
        assertEquals(0.0, result.cleanPgMl, 0.001)
        assertEquals(0.0, result.cleanVgMl, 0.001)
    }
}
