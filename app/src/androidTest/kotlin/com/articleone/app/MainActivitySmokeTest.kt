package com.articleone.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Real-device/emulator smoke test: launches the app end to end (Application
 * -> Activity -> Compose content) and checks that something real renders,
 * i.e. the app did not crash on startup and bundled content/resources load
 * correctly, whichever of onboarding or home the user lands on.
 */
@RunWith(AndroidJUnit4::class)
class MainActivitySmokeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunchesWithoutCrashing() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val onboardingTitle = context.getString(R.string.onboarding_title_1)
        val appName = context.getString(R.string.app_name)

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText(onboardingTitle, substring = true)
                .fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText(appName, substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
