
package com.moneyManager.moneylens.Ai_Handling

import android.content.Context
import android.util.Log
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import com.moneyManager.moneylens.ui.utils.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiService @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private var engine: Engine? = null

    private val engineMutex = Mutex()

    private val modelFile: File
        get() = File(
            File(context.filesDir, Constants.MODEL_DIRECTORY),
            Constants.MODEL_FILE_NAME
        )

    fun isModelDownloaded(): Boolean {
        return modelFile.exists() && modelFile.length() > 0L
    }

    fun getModelPath(): String? {
        return if (isModelDownloaded()) {
            modelFile.absolutePath
        } else {
            null
        }
    }

    private suspend fun initializeEngine() {
        if (engine != null) return

        check(isModelDownloaded()) {
            "Offline AI model is not downloaded."
        }

        val config = EngineConfig(
            modelPath = modelFile.absolutePath,
            backend = Backend.CPU(),
            cacheDir = context.cacheDir.absolutePath
        )

        val newEngine = Engine(config)

        try {
            newEngine.initialize()
            engine = newEngine
        } catch (exception: Exception) {
            newEngine.close()
            throw exception
        }
    }

    suspend fun generateTransactionResponse(
        spokenText: String
    ): String = withContext(Dispatchers.IO) {

        require(spokenText.isNotBlank()) {
            "Recognized speech is empty."
        }

        extractTransaction(spokenText) {
            try {
                engineMutex.withLock {
                    initializeEngine()
                    val config = ConversationConfig(
                        systemInstruction = Contents.of(Constants.AI_SYSTEM_INSTRUCTION),
                        samplerConfig = SamplerConfig(topK = 1, topP = 1.0, temperature = 0.0, seed = 0),
                        maxOutputToken = 160
                    )
                    checkNotNull(engine).createConversation(config).use { conversation ->
                        conversation.sendMessage("Sentence: $spokenText").toString().trim()
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                Log.w("VoiceInput", "Using transcript fallback: ${error.javaClass.simpleName}")
                ""
            }
        }
    }
}
