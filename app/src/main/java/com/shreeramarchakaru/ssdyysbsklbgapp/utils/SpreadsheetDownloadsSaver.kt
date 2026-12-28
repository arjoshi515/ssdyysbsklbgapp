package com.shreeramarchakaru.ssdyysbsklbgapp.utils

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

/** Writes spreadsheet bytes to Downloads (or app storage) and returns a shareable [Uri]. */
class SpreadsheetDownloadsSaver(private val context: Context) {

    data class SaveResult(
        val uri: Uri,
        val displayPath: String
    )

    fun saveXlsx(fileName: String, bytes: ByteArray): SaveResult {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return saveViaMediaStore(fileName, bytes)
        }
        return saveToAppDownloads(fileName, bytes)
    }

    private fun saveViaMediaStore(fileName: String, bytes: ByteArray): SaveResult {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(
                MediaStore.MediaColumns.MIME_TYPE,
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            )
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val uri = resolver.insert(collection, values)
            ?: throw IOException("Could not create Downloads entry")
        try {
            resolver.openOutputStream(uri)?.use { stream ->
                stream.write(bytes)
            } ?: throw IOException("Could not open output stream")
            val complete = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }
            resolver.update(uri, complete, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
        return SaveResult(
            uri = uri,
            displayPath = "${Environment.DIRECTORY_DOWNLOADS}/$fileName"
        )
    }

    private fun saveToAppDownloads(fileName: String, bytes: ByteArray): SaveResult {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: context.cacheDir.resolve("xlsx_export").apply { mkdirs() }
        dir.mkdirs()
        val file = File(dir, fileName)
        file.writeBytes(bytes)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return SaveResult(uri = uri, displayPath = file.absolutePath)
    }
}