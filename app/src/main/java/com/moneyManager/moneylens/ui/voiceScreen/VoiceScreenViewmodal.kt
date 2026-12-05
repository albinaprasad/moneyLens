package com.moneyManager.moneylens.ui.voiceScreen

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneyManager.moneylens.Ai_Handling.GeminiService
import com.moneyManager.moneylens.ui.utils.AudioPermissionChecker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VoiceInputUiState(
    val isListening: Boolean = false,
    val isProcessing: Boolean = false,
    val recognizedText: String = "",
    val aiResponse: String = "",
    val errorMessage: String? = null,
    val voiceLevel: Float = 0f // used for the animations level
)
@HiltViewModel
class VoiceScreenViewmodel @Inject constructor(
    private val geminiService: GeminiService,
    private val audioPermissionChecker: AudioPermissionChecker
): ViewModel() {
    private val _uiState = MutableStateFlow(VoiceInputUiState())
    val uiState: StateFlow<VoiceInputUiState> = _uiState.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private val recognitionListener = object : RecognitionListener {

        override fun onReadyForSpeech(params: Bundle?) {
            _uiState.value = _uiState.value.copy(
                isListening = true,
                isProcessing = false,
                errorMessage = null
            )
        }

        override fun onBeginningOfSpeech() {
            // User has started speaking.
        }

        override fun onRmsChanged(rmsdB: Float) {
            val level = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)

            _uiState.value = _uiState.value.copy(
                voiceLevel = level
            )
        }

        override fun onEndOfSpeech() {
            _uiState.value = _uiState.value.copy(
                isListening = false,
                isProcessing = true,
                voiceLevel = 0f
            )
        }


        override fun onResults(results: Bundle?) {

            val spokenText = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                .orEmpty()

            Log.d("VoiceInput", "Recognized text: $spokenText")

            if (spokenText.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    isListening = false,
                    isProcessing = false,
                    voiceLevel = 0f,
                    errorMessage = "Couldn't recognize your speech. Please try again."
                )
                return
            }

            // Show recognized text and start AI processing.
            _uiState.value = _uiState.value.copy(
                isListening = false,
                isProcessing = true,
                recognizedText = spokenText,
                aiResponse = "",
                voiceLevel = 0f,
                errorMessage = null
            )

            // Send recognized text to the offline AI.
            viewModelScope.launch {

                try {

                    val response = geminiService.generateTransactionResponse(
                        spokenText
                    )

                    Log.d("VoiceInput", "Gemma response: $response")

                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        aiResponse = response,
                        errorMessage = null
                    )

                } catch (exception: Exception) {

                    Log.e(
                        "VoiceInput",
                        "Offline AI processing failed",
                        exception
                    )

                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        errorMessage = exception.message
                            ?: "Unable to process your transaction."
                    )
                }
            }
        }


        override fun onError(error: Int) {
            _uiState.value = _uiState.value.copy(
                isListening = false,
                isProcessing = false,
                voiceLevel = 0f,
                errorMessage = "Speech recognition failed. Please try again."
            )
        }

        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    fun initializeSpeechRecognizer(context: Context) {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "On-device speech recognition requires Android 12 or later."
            )
            return
        }

        if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "On-device speech recognition is unavailable."
            )
            return
        }

        speechRecognizer?.destroy()

        speechRecognizer =
            SpeechRecognizer.createOnDeviceSpeechRecognizer(context)

        speechRecognizer?.setRecognitionListener(recognitionListener)
    }

    fun startListening() {

        val recognizer = speechRecognizer ?: run {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Speech recognizer is not initialized."
            )
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "en-IN"
            )

            putExtra(
                RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                false
            )
        }

        _uiState.value = _uiState.value.copy(
            isListening = true,
            isProcessing = false,
            recognizedText = "",
            errorMessage = null
        )

        recognizer.startListening(intent)
    }

    fun hasMicrophonePermission(): Boolean {
        return audioPermissionChecker.hasRecordAudioPermission()
    }

    fun onMicrophonePermissionDenied() {
        _uiState.value = _uiState.value.copy(
            errorMessage = "Microphone permission is required for voice input."
        )
    }

    override fun onCleared() {
        speechRecognizer?.cancel()
        speechRecognizer?.destroy()
        speechRecognizer = null

        super.onCleared()
    }
}