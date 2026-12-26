package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val latestVersion: String,
    val releaseNotes: String,
    val apkDownloadUrl: String
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val info: UpdateInfo) : UpdateCheckResult()
    data object UpToDate : UpdateCheckResult()
    data object OfflineOrError : UpdateCheckResult()
}

object UpdateChecker {

    private const val CONNECT_TIMEOUT_MS = 8000
    private const val READ_TIMEOUT_MS = 8000
    private const val DEFAULT_RELEASE_NOTES_BN = "নতুন ফিচার ও উন্নতি যুক্ত করা হয়েছে।"

    /**
     * Checks GitHub Releases API safely on Dispatchers.IO.
     * Never throws — returns OfflineOrError cleanly if offline or if no release exists yet.
     */
    suspend fun checkLatestRelease(
        currentVersion: String = AppConfig.CURRENT_VERSION
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(AppConfig.latestReleaseApiUrl)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "AmarHisab-Android/$currentVersion")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext UpdateCheckResult.OfflineOrError
            }

            val body = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }
            val json = JSONObject(body)
            val rawTag = json.optString("tag_name", "").trim()
            val cleanLatest = normalizeVersion(rawTag)
            if (cleanLatest.isEmpty()) {
                return@withContext UpdateCheckResult.OfflineOrError
            }

            if (!isNewerVersion(latest = cleanLatest, current = normalizeVersion(currentVersion))) {
                return@withContext UpdateCheckResult.UpToDate
            }

            val notes = json.optString("body", "").trim()
                .ifEmpty { DEFAULT_RELEASE_NOTES_BN }

            val assets = json.optJSONArray("assets") ?: JSONArray()
            var apkUrl = ""
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val assetName = asset.optString("name", "")
                val downloadUrl = asset.optString("browser_download_url", "")
                if (assetName.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
                    apkUrl = downloadUrl
                    break
                }
            }
            // Safe fallback to the release webpage if no .apk asset was attached
            val finalUrl = apkUrl
                .ifBlank { json.optString("html_url", "") }
                .ifBlank { AppConfig.releasesPageUrl }

            UpdateCheckResult.UpdateAvailable(
                UpdateInfo(
                    latestVersion = cleanLatest,
                    releaseNotes = notes,
                    apkDownloadUrl = finalUrl
                )
            )
        } catch (_: Exception) {
            UpdateCheckResult.OfflineOrError
        } finally {
            runCatching { connection?.disconnect() }
        }
    }

    internal fun normalizeVersion(raw: String): String {
        return raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
            .trim()
    }

    /**
     * Compares numeric dot-separated version strings safely (e.g., "1.10" > "1.2").
     */
    internal fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").map { part -> part.filter { it.isDigit() }.toIntOrNull() ?: 0 }
        val currentParts = current.split(".").map { part -> part.filter { it.isDigit() }.toIntOrNull() ?: 0 }
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    fun openDownloadInBrowser(context: Context, url: String) {
        val safeUrl = url.trim().ifEmpty { AppConfig.releasesPageUrl }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
