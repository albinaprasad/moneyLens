package com.moneyManager.moneylens.Ai_Handling


import android.content.Context
import com.moneyManager.moneylens.ui.utils.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class  AiDownloadManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun downloadModel(
        onProgress: (Int) -> Unit = {}
    ): Result<File> = withContext(Dispatchers.IO) {

        val modelDirectory = File(
            context.filesDir,
            Constants.MODEL_DIRECTORY
        )

        val modelFile = File(
            modelDirectory,
            Constants.MODEL_FILE_NAME
        )

        val temporaryFile = File(
            modelDirectory,
            "${Constants.MODEL_FILE_NAME}.download"
        )

        try {
            // Clean up 0-byte model file if previous download failed
            if (modelFile.exists() && modelFile.length() == 0L) {
                modelFile.delete()
            }

            // Reuse the model if it is already downloaded and non-empty.
            if (modelFile.exists() && modelFile.length() > 0L) {
                onProgress(100)
                return@withContext Result.success(modelFile)
            }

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

                val totalBytes = finalConnection.contentLengthLong

                finalConnection.inputStream.use { input ->
                    temporaryFile.outputStream().buffered().use { output ->

                        val buffer = ByteArray(
                            Constants.MODEL_DOWNLOAD_BUFFER_SIZE
                        )

                        var downloadedBytes = 0L
                        var bytesRead: Int

                        while (input.read(buffer).also {
                                bytesRead = it
                            } != -1
                        ) {
                            output.write(buffer, 0, bytesRead)
                            downloadedBytes += bytesRead

                            if (totalBytes > 0L) {
                                val progress =
                                    (downloadedBytes * 100 / totalBytes)
                                        .toInt()

                                onProgress(progress.coerceIn(0, 100))
                            }
                        }
                    }
                }

                if (!temporaryFile.exists() || temporaryFile.length() == 0L) {
                    throw Exception("Downloaded model file is empty")
                }

                if (modelFile.exists()) {
                    modelFile.delete()
                }

                val moveSuccess = temporaryFile.renameTo(modelFile) || try {
                    temporaryFile.copyTo(modelFile, overwrite = true)
                    temporaryFile.delete()
                    true
                } catch (e: Exception) {
                    false
                }

                if (!moveSuccess || !modelFile.exists() || modelFile.length() == 0L) {
                    throw Exception("Could not save the downloaded model")
                }

                onProgress(100)

                Result.success(modelFile)

            } finally {
                finalConnection.disconnect()
            }

        } catch (exception: Exception) {
            temporaryFile.delete()
            if (modelFile.exists() && modelFile.length() == 0L) {
                modelFile.delete()
            }
            Result.failure(exception)
        }
    }

    fun isModelDownloaded(): Boolean {
        val modelFile = File(
            context.filesDir,
            "${Constants.MODEL_DIRECTORY}/${Constants.MODEL_FILE_NAME}"
        )

        return modelFile.exists() && modelFile.length() > 0L
    }
}
