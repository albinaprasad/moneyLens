package com.moneyManager.moneylens.Ai_Handling


import android.content.Context
import com.moneyManager.moneylens.ui.utils.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

data class OfflineAiUiState(
    val isModelDownloaded: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Int = 0,
    val errorMessage: String? = null
)

@Singleton
class AiDownloadManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Both entry points observe the same job, even after a screen is dismissed.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val modelFile = File(context.filesDir, "${Constants.MODEL_DIRECTORY}/${Constants.MODEL_FILE_NAME}")
    private val _state = MutableStateFlow(OfflineAiUiState(isModelDownloaded = isModelDownloaded()))
    val state = _state.asStateFlow()

    @Synchronized
    fun refresh() {
        val installed = isModelDownloaded()
        if (!_state.value.isDownloading && _state.value.isModelDownloaded != installed) {
            _state.value = OfflineAiUiState(isModelDownloaded = installed)
        }
    }

    @Synchronized
    fun startDownload() {
        refresh()
        if (_state.value.isDownloading || _state.value.isModelDownloaded) return
        _state.value = OfflineAiUiState(isDownloading = true)
        scope.launch {
            val result = downloadModel { progress ->
                _state.value = _state.value.copy(downloadProgress = progress)
            }
            _state.value = result.fold(
                onSuccess = { OfflineAiUiState(isModelDownloaded = true, downloadProgress = 100) },
                onFailure = {
                    OfflineAiUiState(errorMessage = "Download failed. Check your connection and free storage, then try again.")
                }
            )
        }
    }

    private fun downloadModel(onProgress: (Int) -> Unit): Result<File> {
        val modelDirectory = requireNotNull(modelFile.parentFile)
        val temporaryFile = File(modelDirectory, "${Constants.MODEL_FILE_NAME}.download")
        return try {

            if (!modelDirectory.exists()) {
                modelDirectory.mkdirs()
            }

            if (temporaryFile.exists()) {
                temporaryFile.delete()
            }

            // Follow HTTP redirects manually (e.g. GitHub Releases 302/307 redirects to objects.githubusercontent.com)
            var currentUrl = Constants.MODEL_DOWNLOAD_URL
            var connection: HttpURLConnection? = null
            var redirectCount = 0
            val maxRedirects = 10

            while (redirectCount < maxRedirects) {
                val url = URL(currentUrl)
                connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 30_000
                connection.readTimeout = 60_000
                connection.requestMethod = "GET"
                connection.instanceFollowRedirects = true
                connection.setRequestProperty("User-Agent", "MoneyLens-AndroidApp")

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_MOVED_PERM ||
                    responseCode == HttpURLConnection.HTTP_MOVED_TEMP ||
                    responseCode == HttpURLConnection.HTTP_SEE_OTHER ||
                    responseCode == 307 ||
                    responseCode == 308
                ) {
                    val location = connection.getHeaderField("Location")
                    connection.disconnect()
                    if (location.isNullOrEmpty()) {
                        throw Exception("HTTP $responseCode redirect missing Location header")
                    }
                    currentUrl = location
                    redirectCount++
                } else {
                    break
                }
            }

            val finalConnection = connection ?: throw Exception("Failed to open HTTP connection")

            try {
                if (finalConnection.responseCode != HttpURLConnection.HTTP_OK) {
                    throw Exception(
                        "Download failed. HTTP ${finalConnection.responseCode}"
                    )
                }

                val totalBytes = Constants.MODEL_SIZE_BYTES

                finalConnection.inputStream.use { input ->
                    temporaryFile.outputStream().buffered().use { output ->

                        val buffer = ByteArray(
                            Constants.MODEL_DOWNLOAD_BUFFER_SIZE
                        )

                        var downloadedBytes = 0L
                        var lastProgress = 0
                        var bytesRead: Int

                        while (input.read(buffer).also {
                                bytesRead = it
                            } != -1
                        ) {
                            output.write(buffer, 0, bytesRead)
                            downloadedBytes += bytesRead

                            check(downloadedBytes <= totalBytes)
                            val progress = (downloadedBytes * 100 / totalBytes).toInt().coerceAtMost(99)
                            if (progress != lastProgress) {
                                onProgress(progress)
                                lastProgress = progress
                            }
                        }
                    }
                }

                if (temporaryFile.length() != totalBytes) {
                    throw Exception("Incomplete model download")
                }

                if (!temporaryFile.renameTo(modelFile) || !isModelDownloaded()) {
                    throw Exception("Could not save the downloaded model")
                }

                onProgress(100)

                Result.success(modelFile)

            } finally {
                finalConnection.disconnect()
            }

        } catch (exception: Exception) {
            temporaryFile.delete()
            Result.failure(exception)
        }
    }

    fun isModelDownloaded(): Boolean = modelFile.isFile && modelFile.length() == Constants.MODEL_SIZE_BYTES
}
