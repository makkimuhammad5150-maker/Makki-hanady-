package com.example.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

object MediaStorageHelper {
    private const val MEDIA_DIR_NAME = "atelier_media"

    suspend fun copyPickerUriToInternalMedia(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val appContext = context.applicationContext
                val mediaDir = File(appContext.filesDir, MEDIA_DIR_NAME).apply {
                    if (!exists()) mkdirs()
                }
                val destFile = File(mediaDir, "media_${UUID.randomUUID()}.jpg")
                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                "file:${destFile.absolutePath}"
            } catch (_: Exception) {
                null
            }
        }
}
