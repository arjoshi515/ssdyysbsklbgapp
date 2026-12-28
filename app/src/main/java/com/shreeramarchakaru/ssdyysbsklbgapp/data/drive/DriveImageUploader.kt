package com.shreeramarchakaru.ssdyysbsklbgapp.data.drive

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.FileContent
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.model.File
import com.google.api.services.drive.model.Permission
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Uploads a user-selected image to Google Drive (REST v3), grants public read, returns a view URL.
 */
class DriveImageUploader(
    private val context: Context,
    private val credentialProvider: GoogleDriveCredentialProvider = GoogleDriveCredentialProvider(context),
    private val authRepository: AuthRepository = AuthRepository.getInstance(context)
) {

    suspend fun uploadPublicImage(imageUri: Uri): String = withContext(Dispatchers.IO) {
        if (!authRepository.isLoggedIn()) {
            throw DriveUploadException.UserNotSignedIn()
        }
        val credential = try {
            credentialProvider.credentialForDrive()
        } catch (e: DriveUploadException) {
            throw e
        } catch (e: Exception) {
            throw DriveUploadException.OAuthTokenFailed(e)
        }

        var cacheFile: java.io.File? = null
        try {
            val prepared = prepareImageFile(imageUri)
            cacheFile = prepared.file
            val drive = buildDriveService(credential)
            val fileId = uploadFile(drive, prepared)
            makePublic(drive, fileId)
            publicViewUrl(fileId)
        } finally {
            cacheFile?.takeIf { it.exists() }?.delete()
        }
    }

    private data class PreparedImage(
        val file: java.io.File,
        val mimeType: String,
        val displayName: String
    )

    private fun buildDriveService(credential: GoogleAccountCredential): Drive {
        return Drive.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName(context.packageName)
            .build()
    }

    private fun prepareImageFile(uri: Uri): PreparedImage {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri)?.takeIf { it.startsWith("image/") } ?: "image/jpeg"
        val ext = when {
            mime.contains("png") -> "png"
            mime.contains("webp") -> "webp"
            else -> "jpg"
        }
        val displayName = "feed_${System.currentTimeMillis()}_${UUID.randomUUID()}.${ext}"
        val cacheDir = java.io.File(context.cacheDir, "drive_upload").apply { mkdirs() }
        val outFile = java.io.File(cacheDir, displayName)

        try {
            resolver.openInputStream(uri)?.use { input ->
                val rawBytes = input.readBytes()
                if (rawBytes.isEmpty()) throw DriveUploadException.ImageOpenFailed()
                val bytes = if (rawBytes.size > MAX_BYTES_BEFORE_COMPRESS) {
                    compressImageBytes(rawBytes, mime)
                } else {
                    rawBytes
                }
                FileOutputStream(outFile).use { it.write(bytes) }
            } ?: throw DriveUploadException.ImageOpenFailed()
        } catch (e: DriveUploadException) {
            outFile.delete()
            throw e
        } catch (e: Exception) {
            outFile.delete()
            throw DriveUploadException.ImageOpenFailed(e)
        }

        val outputMime = if (ext == "png") "image/png" else if (ext == "webp") "image/webp" else "image/jpeg"
        return PreparedImage(outFile, outputMime, displayName)
    }

    private fun compressImageBytes(source: ByteArray, mime: String): ByteArray {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(source, 0, source.size, bounds)
        var sample = 1
        while (bounds.outWidth / sample > MAX_DIMENSION || bounds.outHeight / sample > MAX_DIMENSION) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = max(1, sample)
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        var bitmap = BitmapFactory.decodeByteArray(source, 0, source.size, decodeOpts)
            ?: return source

        var quality = 90
        var compressed = bitmap.toJpegBytes(quality)
        while (compressed.size > MAX_BYTES_BEFORE_COMPRESS && quality > 40) {
            quality -= 10
            compressed = bitmap.toJpegBytes(quality)
        }
        if (compressed.size > MAX_BYTES_BEFORE_COMPRESS) {
            val scaled = Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * 0.75f).roundToInt().coerceAtLeast(1),
                (bitmap.height * 0.75f).roundToInt().coerceAtLeast(1),
                true
            )
            if (scaled !== bitmap) {
                bitmap.recycle()
                bitmap = scaled
            }
            compressed = bitmap.toJpegBytes(75)
        }
        if (!bitmap.isRecycled) bitmap.recycle()
        return compressed
    }

    private fun Bitmap.toJpegBytes(quality: Int): ByteArray {
        val stream = java.io.ByteArrayOutputStream()
        compress(Bitmap.CompressFormat.JPEG, quality, stream)
        return stream.toByteArray()
    }

    private fun uploadFile(drive: Drive, prepared: PreparedImage): String {
        return try {
            val metadata = File().apply {
                name = prepared.displayName
            }
            val media = FileContent(prepared.mimeType, prepared.file)
            val created = drive.files().create(metadata, media)
                .setFields("id")
                .execute()
            created.id ?: throw IOException("Drive file id missing")
        } catch (e: Exception) {
            throw DriveUploadException.UploadFailed(e)
        }
    }

    private fun makePublic(drive: Drive, fileId: String) {
        try {
            val permission = Permission().apply {
                type = "anyone"
                role = "reader"
            }
            drive.permissions().create(fileId, permission).execute()
        } catch (e: Exception) {
            throw DriveUploadException.PermissionFailed(e)
        }
    }

    private fun publicViewUrl(fileId: String): String =
        "https://drive.google.com/uc?export=view&id=$fileId"

    companion object {
        private const val MAX_BYTES_BEFORE_COMPRESS = 2 * 1024 * 1024
        private const val MAX_DIMENSION = 2048
    }
}