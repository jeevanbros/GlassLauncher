package com.glasslauncher.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tagName: String,
    val htmlUrl: String,
    val body: String,
    val apkDownloadUrl: String?
)

class UpdateRepository(
    private val githubRepo: String = "jeevanbros/GlassLauncher"
) {
    suspend fun checkLatestRelease(currentVersion: String): Result<ReleaseInfo?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = URL("https://api.github.com/repos/$githubRepo/releases/latest")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6_000
                    readTimeout = 6_000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "GlassLauncher/$currentVersion")
                }
                try {
                    if (conn.responseCode == 404) {
                        return@runCatching null
                    }
                    if (conn.responseCode !in 200..299) {
                        error("HTTP ${conn.responseCode}")
                    }
                    val text = conn.inputStream.bufferedReader().use { it.readText() }
                    val obj = JSONObject(text)
                    val tag = obj.optString("tag_name").trim()
                    val htmlUrl = obj.optString("html_url").trim()
                    val allowedPrefix = "https://github.com/$githubRepo/releases/"
                    val safeHtmlUrl = if (htmlUrl.startsWith(allowedPrefix)) htmlUrl else "https://github.com/$githubRepo/releases/latest"
                    val body = obj.optString("body").trim()
                    val assets = obj.optJSONArray("assets")
                    var apkUrl: String? = null
                    if (assets != null) {
                        for (i in 0 until assets.length()) {
                            val a = assets.getJSONObject(i)
                            val name = a.optString("name")
                            val dl = a.optString("browser_download_url")
                            if (name.endsWith(".apk") && dl.startsWith("https://github.com/$githubRepo/releases/download/")) {
                                apkUrl = dl
                                if (name.startsWith("GlassLauncher-")) break
                            }
                        }
                    }
                    ReleaseInfo(
                        tagName = tag,
                        htmlUrl = safeHtmlUrl,
                        body = body,
                        apkDownloadUrl = apkUrl
                    )
                } finally {
                    conn.disconnect()
                }
            }
        }

    fun isNewerVersion(latestTag: String, currentVersion: String): Boolean {
        val latest = latestTag.removePrefix("v").split(".").mapNotNull { it.toIntOrNull() }
        val current = currentVersion.removePrefix("v").split(".").mapNotNull { it.toIntOrNull() }
        val maxLen = maxOf(latest.size, current.size)
        for (i in 0 until maxLen) {
            val l = latest.getOrElse(i) { 0 }
            val c = current.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }
}
