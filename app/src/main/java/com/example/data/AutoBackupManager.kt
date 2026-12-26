package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AutoBackupResult(
    val internalSaved: Boolean,
    val externalFolderSaved: Boolean,
    val timestamp: Long
)

/**
 * Zero-permission, crash-safe Automatic Local Backup manager.
 *
 * 1. Always writes an atomic snapshot inside app storage (`filesDir/auto_backups/latest_auto_backup.json`)
 *    plus up to 5 rotating daily/session copies so a mid-write crash never corrupts existing backups.
 * 2. If the user selects a folder via SAF (`OpenDocumentTree` — e.g. Documents/AmarHisab or Google Drive),
 *    it also automatically updates `AmarHisab_AutoBackup.json` inside that folder so backups survive
 *    even app uninstall or device switches.
 */
object AutoBackupManager {

    private const val BACKUP_DIR = "auto_backups"
    private const val HISTORY_DIR = "history"
    private const val LATEST_FILE_NAME = "latest_auto_backup.json"
    private const val EXTERNAL_FILE_NAME = "AmarHisab_AutoBackup.json"
    private const val MAX_HISTORY_FILES = 5

    private val writeMutex = Mutex()

    suspend fun saveBackup(
        context: Context,
        jsonContent: String,
        externalFolderUriString: String
    ): AutoBackupResult = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            val now = System.currentTimeMillis()
            val bytes = jsonContent.toByteArray(Charsets.UTF_8)

            // 1. Atomic internal snapshot
            val internalOk = runCatching {
                val baseDir = File(context.filesDir, BACKUP_DIR).apply { mkdirs() }
                val tmpFile = File(baseDir, "$LATEST_FILE_NAME.tmp")
                val targetFile = File(baseDir, LATEST_FILE_NAME)
                tmpFile.writeBytes(bytes)
                if (targetFile.exists()) targetFile.delete()
                tmpFile.renameTo(targetFile) || run {
                    targetFile.writeBytes(bytes)
                    tmpFile.delete()
                    true
                }

                // Rolling history snapshot (1 per day/hour bucket to keep storage tiny)
                val historyDir = File(baseDir, HISTORY_DIR).apply { mkdirs() }
                val stamp = SimpleDateFormat("yyyyMMdd_HH", Locale.US).format(Date(now))
                val histFile = File(historyDir, "backup_$stamp.json")
                histFile.writeBytes(bytes)

                val allHistory = historyDir.listFiles { f -> f.extension == "json" }
                    ?.sortedByDescending { it.lastModified() }
                    .orEmpty()
                if (allHistory.size > MAX_HISTORY_FILES) {
                    allHistory.drop(MAX_HISTORY_FILES).forEach { runCatching { it.delete() } }
                }
                true
            }.getOrDefault(false)

            // 2. Optional user-selected SAF folder (survives uninstall!)
            val externalOk = if (externalFolderUriString.isNotBlank()) {
                writeToSafFolder(context, externalFolderUriString, EXTERNAL_FILE_NAME, bytes)
            } else {
                false
            }

            AutoBackupResult(
                internalSaved = internalOk,
                externalFolderSaved = externalOk,
                timestamp = now
            )
        }
    }

    suspend fun readLatestInternalBackup(context: Context): String? = withContext(Dispatchers.IO) {
        runCatching {
            val targetFile = File(File(context.filesDir, BACKUP_DIR), LATEST_FILE_NAME)
            if (targetFile.exists() && targetFile.length() > 0L) {
                targetFile.readText(Charsets.UTF_8)
            } else {
                val historyDir = File(File(context.filesDir, BACKUP_DIR), HISTORY_DIR)
                historyDir.listFiles { f -> f.extension == "json" }
                    ?.maxByOrNull { it.lastModified() }
                    ?.readText(Charsets.UTF_8)
            }
        }.getOrNull()
    }

    fun getReadableFolderName(uriString: String): String {
        if (uriString.isBlank()) return ""
        return runCatching {
            val uri = Uri.parse(uriString)
            val docId = DocumentsContract.getTreeDocumentId(uri)
            val pathPart = docId.substringAfter(":", docId)
            pathPart.substringAfterLast("/").ifBlank { pathPart }
        }.getOrDefault("নির্বাচিত ফোল্ডার")
    }

    private fun writeToSafFolder(
        context: Context,
        treeUriString: String,
        fileName: String,
        contentBytes: ByteArray
    ): Boolean {
        return runCatching {
            val treeUri = Uri.parse(treeUriString)
            val resolver = context.contentResolver
            val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)

            var existingFileUri: Uri? = null
            resolver.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME
                ),
                null,
                null,
                null
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                while (cursor.moveToNext()) {
                    if (nameIdx >= 0 && idIdx >= 0 && cursor.getString(nameIdx) == fileName) {
                        val docId = cursor.getString(idIdx)
                        existingFileUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        break
                    }
                }
            }

            val fileUri = existingFileUri ?: run {
                val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
                DocumentsContract.createDocument(resolver, parentUri, "application/json", fileName)
            } ?: return false

            resolver.openOutputStream(fileUri, "wt")?.use { out ->
                out.write(contentBytes)
                out.flush()
            } ?: return false

            true
        }.getOrDefault(false)
    }
}
