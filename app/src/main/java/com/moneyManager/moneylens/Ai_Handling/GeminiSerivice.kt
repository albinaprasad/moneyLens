
package com.moneyManager.moneylens.Ai_Handling

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.moneyManager.moneylens.ui.utils.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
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

        engineMutex.withLock {

            initializeEngine()

            val conversationConfig = ConversationConfig(
                systemInstruction = Contents.of(
                    Constants.AI_SYSTEM_INSTRUCTION
                )
            )

            engine!!.createConversation(conversationConfig).use { conversation ->

                val response = conversation.sendMessage(
                    """
                    Extract the transaction details from this sentence:

                    "$spokenText"
                    """.trimIndent()
                )

                response.toString().trim()            }
        }
    }
}
