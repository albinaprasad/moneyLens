
package com.moneyManager.moneylens.ui.Settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneyManager.moneylens.Ai_Handling.AiDownloadManager
import com.moneyManager.moneylens.DataClass.SettingsCardOptionItem
import com.moneyManager.moneylens.ui.Settings.repo.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OfflineAiUiState(
    val isModelDownloaded: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Int = 0,
    val errorMessage: String? = null
)

@HiltViewModel
class SettingsViewmodal @Inject constructor(
    private val repo: SettingsRepository,
    private val modelDownloader: AiDownloadManager
) : ViewModel() {

    // Existing settings menu state
    private val _settingsMenuCards =
        MutableStateFlow<List<SettingsCardOptionItem>>(emptyList())

    val settingsMenuCards: StateFlow<List<SettingsCardOptionItem>> =
        _settingsMenuCards.asStateFlow()

    // Offline AI state
    private val _offlineAiState =
        MutableStateFlow(OfflineAiUiState())

    val offlineAiState: StateFlow<OfflineAiUiState> =
        _offlineAiState.asStateFlow()

    init {
        loadOptions()
        checkModelStatus()
    }

    // Existing functionality
    private fun loadOptions() {
        _settingsMenuCards.value = repo.getSettingsCardOptions()
    }

    // Check whether the model is already downloaded
    private fun checkModelStatus() {
        _offlineAiState.value = _offlineAiState.value.copy(
            isModelDownloaded = modelDownloader.isModelDownloaded()
        )
    }

    // Download the offline AI model
    fun downloadModel() {

        if (_offlineAiState.value.isDownloading ||
            _offlineAiState.value.isModelDownloaded
        ) return

        viewModelScope.launch {

            _offlineAiState.value = _offlineAiState.value.copy(
                isDownloading = true,
                downloadProgress = 0,
                errorMessage = null
            )

            val result = modelDownloader.downloadModel { progress ->

                _offlineAiState.value =
                    _offlineAiState.value.copy(
                        downloadProgress = progress
                    )
            }

            result.onSuccess {

                _offlineAiState.value =
                    _offlineAiState.value.copy(
                        isModelDownloaded = true,
                        isDownloading = false,
                        downloadProgress = 100,
                        errorMessage = null
                    )
            }

            result.onFailure { error ->

                _offlineAiState.value =
                    _offlineAiState.value.copy(
                        isDownloading = false,
                        errorMessage = error.message
                            ?: "Model download failed"
                    )
            }
        }
    }
}
