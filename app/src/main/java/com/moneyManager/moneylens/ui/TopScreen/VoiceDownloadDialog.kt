package com.moneyManager.moneylens.ui.TopScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moneyManager.moneylens.Ai_Handling.OfflineAiUiState
import com.moneyManager.moneylens.ui.utils.Constants

@Composable
internal fun VoiceDownloadDialog(
    state: OfflineAiUiState,
    onDownload: () -> Unit,
    onUseBasic: () -> Unit,
    onDismiss: () -> Unit
) {
    val sizeMb = Constants.MODEL_SIZE_BYTES / 1_000_000
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.CloudDownload, contentDescription = null) },
        title = { Text(if (state.isDownloading) "Downloading offline AI" else "Download offline AI?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.isDownloading) {
                    Text("Gemma 3 1B · ${state.downloadProgress}% of $sizeMb MB")
                    LinearProgressIndicator(
                        progress = { state.downloadProgress / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("You can close this dialog and keep using MoneyLens while it downloads.")
                } else {
                    Text("Gemma 3 1B isn’t installed. Download it to help recognize amounts, categories and income from your voice, even offline.")
                    Text("One-time download · $sizeMb MB", style = MaterialTheme.typography.labelLarge)
                    state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            if (state.isDownloading) {
                TextButton(onClick = onDismiss) { Text("Hide") }
            } else {
                Button(onClick = onDownload) {
                    Text(if (state.errorMessage == null) "Download" else "Retry")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onUseBasic) { Text("Use basic mode") }
        }
    )
}
