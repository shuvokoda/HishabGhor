package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class SavedMemoAttachment(
    val fileName: String,
    val displayName: String
)

/**
 * Zero-permission manager for transaction proof/memo attachments (photos & PDFs).
 * Copies picked/captured files into internal storage (`filesDir/memo_attachments/`)
 * so they remain permanently accessible even if deleted from the phone's gallery.
 */
object MemoAttachmentManager {

    private const val ATTACHMENTS_DIR = "memo_attachments"
    private const val CAMERA_CACHE_DIR = "shared"
    private const val MAX_IMAGE_DIM = 1400
    private const val JPEG_QUALITY = 82

    private fun attachmentsDir(context: Context): File =
        File(context.filesDir, ATTACHMENTS_DIR).apply { mkdirs() }

    fun getFile(context: Context, fileName: String): File? {
        if (fileName.isBlank()) return null
        val safeName = File(fileName).name // prevents path traversal
        val file = File(attachmentsDir(context), safeName)
        return file.takeIf { it.exists() && it.length() > 0L }
    }

    fun isImage(fileName: String): Boolean {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return ext in setOf("jpg", "jpeg", "png", "webp", "bmp")
    }

    fun isPdf(fileName: String): Boolean =
        fileName.substringAfterLast('.', "").equals("pdf", ignoreCase = true)

    fun mimeTypeFor(fileName: String): String {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "pdf" -> "application/pdf"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "jpg", "jpeg" -> "image/jpeg"
            else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
        }
    }

    fun createTempCameraCapture(context: Context): Pair<File, Uri> {
        val cacheDir = File(context.cacheDir, CAMERA_CACHE_DIR).apply { mkdirs() }
        val file = File(cacheDir, "memo_cam_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return file to uri
    }

    suspend fun saveFromUri(context: Context, sourceUri: Uri): SavedMemoAttachment? =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val rawMime = resolver.getType(sourceUri).orEmpty()
                val originalName = queryDisplayName(context, sourceUri)
                val extFromName = originalName.substringAfterLast('.', "").lowercase()
                val extFromMime = MimeTypeMap.getSingleton().getExtensionFromMimeType(rawMime).orEmpty()
                val ext = when {
                    extFromName.isNotBlank() && extFromName.length <= 5 -> extFromName
                    extFromMime.isNotBlank() -> extFromMime
                    rawMime.startsWith("image/") -> "jpg"
                    rawMime == "application/pdf" -> "pdf"
                    else -> "bin"
                }

                val isImg = rawMime.startsWith("image/") || ext in setOf("jpg", "jpeg", "png", "webp")
                val targetName = "memo_${UUID.randomUUID().toString().take(12)}.${if (isImg) "jpg" else ext}"
                val targetFile = File(attachmentsDir(context), targetName)

                if (isImg) {
                    val savedCompressed = saveCompressedImage(context, sourceUri, targetFile)
                    if (!savedCompressed) {
                        resolver.openInputStream(sourceUri)?.use { input ->
                            FileOutputStream(targetFile).use { output -> input.copyTo(output) }
                        } ?: return@runCatching null
                    }
                } else {
                    resolver.openInputStream(sourceUri)?.use { input ->
                        FileOutputStream(targetFile).use { output -> input.copyTo(output) }
                    } ?: return@runCatching null
                }

                if (!targetFile.exists() || targetFile.length() == 0L) {
                    targetFile.delete()
                    return@runCatching null
                }

                val cleanDisplayName = originalName.ifBlank {
                    if (isImg) "মেমো ছবি.jpg" else "মেমো ফাইল.$ext"
                }
                SavedMemoAttachment(fileName = targetName, displayName = cleanDisplayName)
            }.getOrNull()
        }

    suspend fun saveFromCameraFile(context: Context, tempFile: File): SavedMemoAttachment? =
        withContext(Dispatchers.IO) {
            if (!tempFile.exists() || tempFile.length() == 0L) return@withContext null
            val saved = saveFromUri(context, Uri.fromFile(tempFile))?.copy(
                displayName = "মেমো ছবি.jpg"
            )
            runCatching { tempFile.delete() }
            saved
        }

    fun deleteFile(context: Context, fileName: String) {
        if (fileName.isBlank()) return
        runCatching {
            val safeName = File(fileName).name
            File(attachmentsDir(context), safeName).takeIf { it.exists() }?.delete()
        }
    }

    suspend fun loadThumbnailBitmap(
        context: Context,
        fileName: String,
        maxPx: Int = 520
    ): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val file = getFile(context, fileName) ?: return@runCatching null
            if (!isImage(fileName)) return@runCatching null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sample = 1
            while (bounds.outWidth / sample > maxPx || bounds.outHeight / sample > maxPx) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }.getOrNull()
    }

    fun openAttachmentExternally(context: Context, fileName: String): Boolean {
        return runCatching {
            val file = getFile(context, fileName) ?: return false
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeTypeFor(fileName))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "মেমো ফাইল খুলুন"))
            true
        }.getOrDefault(false)
    }

    fun shareAttachment(
        context: Context,
        fileName: String,
        caption: String,
        chooserTitle: String
    ): Boolean {
        return runCatching {
            val file = getFile(context, fileName) ?: return false
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeTypeFor(fileName)
                putExtra(Intent.EXTRA_STREAM, uri)
                if (caption.isNotBlank()) putExtra(Intent.EXTRA_TEXT, caption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, chooserTitle))
            true
        }.getOrDefault(false)
    }

    private fun saveCompressedImage(context: Context, uri: Uri, targetFile: File): Boolean {
        return runCatching {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                ?: return false
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false

            var sample = 1
            while (bounds.outWidth / sample > MAX_IMAGE_DIM || bounds.outHeight / sample > MAX_IMAGE_DIM) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bitmap = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return false

            FileOutputStream(targetFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                out.flush()
            }
            bitmap.recycle()
            true
        }.getOrDefault(false)
    }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        if (uri.scheme == "file") return uri.lastPathSegment.orEmpty()
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx).orEmpty() else ""
                } else ""
            }.orEmpty()
        }.getOrDefault("")
    }
}
