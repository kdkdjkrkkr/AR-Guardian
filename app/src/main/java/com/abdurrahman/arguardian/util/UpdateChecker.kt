package com.abdurrahman.arguardian.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class UpdateCheckResult(
    val hasUpdate: Boolean,
    val latestTag: String,
    val downloadUrl: String,
    val releaseNotes: String = "",
    val error: String? = null
)

object UpdateChecker {
    private const val RELEASES_API = "https://api.github.com/repos/kdkdjkrkkr/AR-Guardian/releases/latest"
    const val RELEASES_PAGE = "https://github.com/kdkdjkrkkr/AR-Guardian/releases"

    suspend fun checkLatest(currentVersion: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(RELEASES_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "SAKINAH-Android-App")
            }
            val code = conn.responseCode
            if (code == 404) {
                return@withContext UpdateCheckResult(
                    hasUpdate = false,
                    latestTag = currentVersion,
                    downloadUrl = RELEASES_PAGE,
                    releaseNotes = "No GitHub Release published yet."
                )
            }
            if (code !in 200..299) {
                return@withContext UpdateCheckResult(
                    hasUpdate = false,
                    latestTag = currentVersion,
                    downloadUrl = RELEASES_PAGE,
                    error = "HTTP $code"
                )
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(text)
            val tag = json.optString("tag_name", "").trim()
            val htmlUrl = json.optString("html_url", RELEASES_PAGE)
            val body = json.optString("body", "").take(300)
            val assets = json.optJSONArray("assets")
            var apkUrl = htmlUrl
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.optJSONObject(i) ?: continue
                    val name = a.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = a.optString("browser_download_url", htmlUrl)
                        break
                    }
                }
            }
            val isNewer = compareVersions(tag, currentVersion) > 0
            UpdateCheckResult(isNewer, tag.ifBlank { currentVersion }, apkUrl, body)
        } catch (e: Exception) {
            UpdateCheckResult(false, currentVersion, RELEASES_PAGE, error = e.message ?: "Network error")
        }
    }

    private fun normalize(v: String): List<Int> =
        v.removePrefix("v").removePrefix("V").substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }

    private fun compareVersions(a: String, b: String): Int {
        val la = normalize(a); val lb = normalize(b)
        val n = maxOf(la.size, lb.size)
        for (i in 0 until n) {
            val va = la.getOrElse(i) { 0 }
            val vb = lb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
