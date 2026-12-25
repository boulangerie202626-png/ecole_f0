package com.example

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.local.AppSettings
import com.example.data.local.SettingsStore
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class SpaceHubCrashTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun isTab(tag: String): SemanticsMatcher =
        hasTestTag(tag) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private fun navigateToHub(language: String = "FR") {
        val context = composeRule.activity.applicationContext
        runBlocking {
            SettingsStore(context).saveSettings(
                AppSettings(
                    schoolName = "CEM Test",
                    directorName = "Directeur Test",
                    schoolSetupCompleted = true,
                    language = language
                )
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("welcome_continue_button").performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("quick_access_button").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("hub_space_canteen_card").fetchSemanticsNodes().isNotEmpty()
        }

        if (composeRule.onAllNodesWithTag("quick_access_button").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("quick_access_button").performScrollTo().performClick()
            composeRule.waitForIdle()
        }

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("hub_space_canteen_card").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun spaceHubAndCanteenDoNotCrash() {
        navigateToHub("FR")

        composeRule.onNodeWithTag("hub_notifications_btn").performClick()
        composeRule.waitForIdle()

        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("hub_space_canteen_card").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun spaceHubOpenAbsencesAndAllTabsDoNotCrash() {
        navigateToHub("FR")

        composeRule.onNodeWithTag("hub_space_absences_card").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("abs_cta_rollcall").performClick()
        composeRule.waitForIdle()

        composeRule.onNode(isTab("abs_nav_dashboard")).performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("abs_kpi_late").performClick()
        composeRule.waitForIdle()

        listOf(
            "abs_nav_students",
            "abs_nav_sms",
            "abs_nav_dashboard"
        ).forEach { tag ->
            composeRule.onNode(isTab(tag)).performClick()
            composeRule.waitForIdle()
        }

        composeRule.onNodeWithTag("abs_topbar_back").performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("hub_space_canteen_card").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun spaceHubArabicOpenAbsencesDoesNotCrash() {
        navigateToHub("AR")

        composeRule.onNodeWithTag("hub_space_absences_card").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("abs_cta_rollcall").performClick()
        composeRule.waitForIdle()

        composeRule.onNode(isTab("abs_nav_sms")).performClick()
        composeRule.waitForIdle()
    }
}
