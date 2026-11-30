package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h915dp-xxhdpi")
class SmokefitRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appName_matchesSmokefit_andCalculatorReadoutIsDisplayed() {
        val context = ApplicationProvider.getApplicationContext<SmokefitApp>()
        assertEquals("smokefit", context.getString(R.string.app_name))

        composeTestRule.onNodeWithTag("calculator_readout_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("readout_total_volume").assertIsDisplayed()
        composeTestRule.onNodeWithTag("result_clean_pg").assertIsDisplayed()
        composeTestRule.onNodeWithTag("result_clean_vg").assertIsDisplayed()
    }

    @Test
    fun calculatorPreset_andSaveRecipe_persistsAndAppearsInRecipesTab() {
        composeTestRule.onNodeWithTag("preset_vol_100").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("readout_total_volume")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("100 ml")

        composeTestRule.onNodeWithTag("save_as_recipe_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("save_recipe_name_input")
            .performScrollTo()
            .performTextReplacement("Ice Mint Lab")
        composeTestRule.onNodeWithTag("confirm_save_recipe_button")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_tab_recipes").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithText("Ice Mint Lab")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Ice Mint Lab").assertIsDisplayed()
    }

    @Test
    fun recipesTab_createEmptyRecipe_andLoadToCalculator() {
        composeTestRule.onNodeWithTag("nav_tab_recipes").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("add_recipe_fab").performClick()
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithTag("load_to_calculator_button")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithTag("load_to_calculator_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("load_to_calculator_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("calculator_readout_card").assertIsDisplayed()
    }
}
