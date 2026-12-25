package com.moneyManager.moneylens

import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.moneyManager.moneylens.Ai_Handling.AiDownloadManager
import com.moneyManager.moneylens.Ai_Handling.OfflineAiUiState
import com.moneyManager.moneylens.navigation.AppScreens
import com.moneyManager.moneylens.ui.TopScreen.TopScreen
import com.moneyManager.moneylens.ui.TopScreen.VoiceDownloadDialog
import com.moneyManager.moneylens.ui.theme.MoneyLensTheme
import com.moneyManager.moneylens.ui.utils.OrientationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class VoiceButtonTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun microphoneOpensVoiceWithOptionalDownload() {
        val installed = AiDownloadManager(compose.activity.applicationContext).isModelDownloaded()
        compose.runOnUiThread {
            compose.activity.setContent {
                MoneyLensTheme {
                    OrientationProvider {
                        val nav = rememberNavController()
                        NavHost(nav, startDestination = AppScreens.TopScreen) {
                            composable<AppScreens.TopScreen> { TopScreen(nav) }
                            composable<AppScreens.VoiceScreen> { Text("Voice destination") }
                        }
                    }
                }
            }
        }
        compose.onNodeWithContentDescription("Add transaction by voice").assertIsDisplayed().performClick()
        if (!installed) {
            compose.onNodeWithText("Download offline AI?").assertIsDisplayed()
            compose.onNodeWithText("Download").assertIsDisplayed()
            compose.onNodeWithText("Use basic mode").performClick()
        }
        compose.onNodeWithText("Voice destination").assertIsDisplayed()
    }

    @Test fun downloadShowsProgressAndAllowsRetry() {
        val state = mutableStateOf(OfflineAiUiState())
        var attempts = 0
        compose.runOnUiThread {
            compose.activity.setContent {
                MoneyLensTheme {
                    VoiceDownloadDialog(
                        state = state.value,
                        onDownload = {
                            attempts++
                            state.value = OfflineAiUiState(isDownloading = true, downloadProgress = 42)
                        },
                        onUseBasic = {},
                        onDismiss = {}
                    )
                }
            }
        }
        compose.onNodeWithText("Download").performClick()
        compose.onNodeWithText("42%", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Hide").assertIsDisplayed()
        compose.runOnIdle { state.value = OfflineAiUiState(errorMessage = "Download failed") }
        compose.onNodeWithText("Retry").performClick()
        compose.runOnIdle { assertEquals(2, attempts) }
    }
}
