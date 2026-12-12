package com.fathan.ironpulse.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

@Immutable
data class AppUpdateReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val publishedAtIso: String,
    val htmlUrl: String,
    val assetName: String,
    val downloadUrl: String,
    val assetSizeBytes: Long,
    val isPrerelease: Boolean = false
)

enum class UpdateErrorKind {
    REPO_NOT_CONFIGURED,
    REPO_OR_RELEASE_NOT_FOUND,
    NO_APK_ASSET,
    RATE_LIMITED,
    NETWORK_ERROR,
    HTTP_ERROR,
    DOWNLOAD_FAILED,
    INSTALL_FAILED
}

sealed interface ReleaseFetchOutcome {
    data class Success(val release: AppUpdateReleaseInfo) : ReleaseFetchOutcome
    data class Failure(val kind: UpdateErrorKind, val detail: String? = null) : ReleaseFetchOutcome
}

internal data class ApkAssetChoice(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long
)

internal data class SemanticVersion(
    val numbers: List<Int>,
    val prereleaseTokens: List<String>
) : Comparable<SemanticVersion> {

    override fun compareTo(other: SemanticVersion): Int {
        val maxLen = maxOf(numbers.size, other.numbers.size)
        for (i in 0 until maxLen) {
            val a = numbers.getOrElse(i) { 0 }
            val b = other.numbers.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        if (prereleaseTokens.isEmpty() && other.prereleaseTokens.isEmpty()) return 0
        if (prereleaseTokens.isEmpty()) return 1
        if (other.prereleaseTokens.isEmpty()) return -1

        val preLen = maxOf(prereleaseTokens.size, other.prereleaseTokens.size)
        for (i in 0 until preLen) {
            val a = prereleaseTokens.getOrNull(i) ?: return -1
            val b = other.prereleaseTokens.getOrNull(i) ?: return 1
            val aInt = a.toIntOrNull()
            val bInt = b.toIntOrNull()
            val cmp = when {
                aInt != null && bInt != null -> aInt.compareTo(bInt)
                aInt != null -> -1
                bInt != null -> 1
                else -> a.lowercase(Locale.ROOT).compareTo(b.lowercase(Locale.ROOT))
            }
            if (cmp != 0) return cmp
        }
        return 0
    }
}

object GitHubAppUpdater {

    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 20_000
    private const val MAX_REDIRECTS = 6
    private const val BUFFER_SIZE = 16 * 1024
    private const val UPDATES_DIR_NAME = "updates"

    private val repoSegmentRegex = Regex("^[A-Za-z0-9_.-]+$")

    fun normalizeGitHubRepoSlug(rawInput: String): String? {
        var cleaned = rawInput.trim()
        if (cleaned.isEmpty()) return null
        cleaned = cleaned
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
        if (cleaned.startsWith("github.com/", ignoreCase = true)) {
            cleaned = cleaned.substring("github.com/".length)
        }
        cleaned = cleaned
            .substringBefore('?')
            .substringBefore('#')
            .trim('/')
            .removeSuffix(".git")
        val parts = cleaned.split('/').filter { it.isNotBlank() }
        if (parts.size < 2) return null
        val owner = parts[0].trim()
        val repo = parts[1].trim()
        if (!repoSegmentRegex.matches(owner) || !repoSegmentRegex.matches(repo)) return null
        if (owner == "." || owner == ".." || repo == "." || repo == "..") return null
        return "$owner/$repo"
    }

    fun normalizeVersionLabel(rawVersion: String): String {
        return rawVersion.trim().trimStart('v', 'V').trim()
    }

    internal fun parseSemanticVersion(rawVersion: String): SemanticVersion? {
        val withoutPrefix = normalizeVersionLabel(rawVersion)
            .substringBefore('+')
            .trim()
        if (withoutPrefix.isEmpty()) return null
        val dashIdx = withoutPrefix.indexOf('-')
        val corePart = if (dashIdx >= 0) withoutPrefix.substring(0, dashIdx) else withoutPrefix
        val prePart = if (dashIdx >= 0) withoutPrefix.substring(dashIdx + 1) else ""
        val numberTokens = corePart.split('.')
        if (numberTokens.isEmpty()) return null
        val parsedNumbers = mutableListOf<Int>()
        for (token in numberTokens) {
            val digitsOnly = token.takeWhile { it.isDigit() }
            if (digitsOnly.isEmpty()) return null
            parsedNumbers.add(digitsOnly.toIntOrNull() ?: return null)
        }
        val prerelease = if (prePart.isBlank()) {
            emptyList()
        } else {
            prePart.split('.', '-').map { it.trim() }.filter { it.isNotEmpty() }
        }
        return SemanticVersion(parsedNumbers, prerelease)
    }

    fun isNewerVersion(remoteTagOrVersion: String, currentVersion: String): Boolean {
        val remoteSemver = parseSemanticVersion(remoteTagOrVersion)
        val localSemver = parseSemanticVersion(currentVersion)
        if (remoteSemver != null && localSemver != null) {
            return remoteSemver > localSemver
        }
        val remoteNorm = normalizeVersionLabel(remoteTagOrVersion)
        val localNorm = normalizeVersionLabel(currentVersion)
        return remoteNorm.isNotEmpty() && !remoteNorm.equals(localNorm, ignoreCase = true)
    }

    internal fun pickBestApkAsset(assets: JSONArray?): ApkAssetChoice? {
        if (assets == null || assets.length() == 0) return null
        val candidates = mutableListOf<ApkAssetChoice>()
        for (i in 0 until assets.length()) {
            val obj = assets.optJSONObject(i) ?: continue
            val name = obj.optString("name").trim()
            val url = obj.optString("browser_download_url").trim()
            val size = obj.optLong("size", 0L).coerceAtLeast(0L)
            if (name.endsWith(".apk", ignoreCase = true) && url.startsWith("https://", ignoreCase = true)) {
                candidates.add(ApkAssetChoice(name = name, downloadUrl = url, sizeBytes = size))
            }
        }
        if (candidates.isEmpty()) return null
        return candidates.firstOrNull { it.name.endsWith("-release.apk", ignoreCase = true) }
            ?: candidates.firstOrNull {
                it.name.contains("release", ignoreCase = true) &&
                    !it.name.contains("debug", ignoreCase = true)
            }
            ?: candidates.firstOrNull { !it.name.contains("debug", ignoreCase = true) }
            ?: candidates.first()
    }

    internal fun parseLatestReleaseJson(rawJson: String): ReleaseFetchOutcome {
        return try {
            val root = JSONObject(rawJson)
            if (root.optBoolean("draft", false)) {
                return ReleaseFetchOutcome.Failure(UpdateErrorKind.REPO_OR_RELEASE_NOT_FOUND)
            }
            val tagName = root.optString("tag_name").trim()
            if (tagName.isEmpty()) {
                return ReleaseFetchOutcome.Failure(UpdateErrorKind.REPO_OR_RELEASE_NOT_FOUND)
            }
            val asset = pickBestApkAsset(root.optJSONArray("assets"))
                ?: return ReleaseFetchOutcome.Failure(UpdateErrorKind.NO_APK_ASSET)
            val title = root.optString("name").trim().ifEmpty { tagName }
            val body = root.optString("body").trim()
            val publishedAt = root.optString("published_at").trim()
            val htmlUrl = root.optString("html_url").trim()
            val prerelease = root.optBoolean("prerelease", false)
            ReleaseFetchOutcome.Success(
                AppUpdateReleaseInfo(
                    tagName = tagName,
                    versionName = normalizeVersionLabel(tagName).ifEmpty { tagName },
                    releaseTitle = title,
                    releaseNotes = body,
                    publishedAtIso = publishedAt,
                    htmlUrl = htmlUrl,
                    assetName = asset.name,
                    downloadUrl = asset.downloadUrl,
                    assetSizeBytes = asset.sizeBytes,
                    isPrerelease = prerelease
                )
            )
        } catch (t: Throwable) {
            ReleaseFetchOutcome.Failure(UpdateErrorKind.HTTP_ERROR, t.localizedMessage)
        }
    }

    suspend fun fetchLatestRelease(
        repoSlug: String,
        currentVersion: String
    ): ReleaseFetchOutcome = withContext(Dispatchers.IO) {
        val normalizedSlug = normalizeGitHubRepoSlug(repoSlug)
            ?: return@withContext ReleaseFetchOutcome.Failure(UpdateErrorKind.REPO_NOT_CONFIGURED)

        val apiUrl = "https://api.github.com/repos/$normalizedSlug/releases/latest"
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "Velolift-Android/$currentVersion")
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext ReleaseFetchOutcome.Failure(UpdateErrorKind.REPO_OR_RELEASE_NOT_FOUND)
            }
            if (code == HttpURLConnection.HTTP_FORBIDDEN || code == 429) {
                return@withContext ReleaseFetchOutcome.Failure(UpdateErrorKind.RATE_LIMITED)
            }
            if (code !in 200..299) {
                return@withContext ReleaseFetchOutcome.Failure(
                    UpdateErrorKind.HTTP_ERROR,
                    "HTTP $code"
                )
            }
            val payload = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseLatestReleaseJson(payload)
        } catch (ce: CancellationException) {
            throw ce
        } catch (ioe: IOException) {
            ReleaseFetchOutcome.Failure(UpdateErrorKind.NETWORK_ERROR, ioe.localizedMessage)
        } catch (t: Throwable) {
            ReleaseFetchOutcome.Failure(UpdateErrorKind.HTTP_ERROR, t.localizedMessage)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadReleaseApk(
        context: Context,
        release: AppUpdateReleaseInfo,
        currentVersion: String,
        onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, UPDATES_DIR_NAME).apply { mkdirs() }
        val safeName = sanitizeApkFileName(release.assetName, release.versionName)
        val finalFile = File(updatesDir, safeName)
        val partFile = File(updatesDir, "$safeName.part")

        if (partFile.exists()) {
            partFile.delete()
        }

        var conn: HttpURLConnection? = null
        var completed = false
        try {
            conn = openRedirectedHttpsConnection(release.downloadUrl, currentVersion)
            val contentLength = conn.contentLengthLong.let { len ->
                if (len > 0L) len else release.assetSizeBytes.coerceAtLeast(0L)
            }
            onProgress(0L, contentLength)

            BufferedInputStream(conn.inputStream, BUFFER_SIZE).use { input ->
                FileOutputStream(partFile).use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    var downloaded = 0L
                    var lastReportAt = 0L
                    var lastReportedBytes = 0L

                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read

                        val now = System.currentTimeMillis()
                        if (downloaded - lastReportedBytes >= 64 * 1024 || now - lastReportAt >= 80L) {
                            lastReportedBytes = downloaded
                            lastReportAt = now
                            onProgress(downloaded, contentLength)
                        }
                    }
                    output.flush()
                    if (downloaded <= 0L) {
                        throw IOException("Empty APK payload received")
                    }
                    if (contentLength > 0L && downloaded < contentLength) {
                        throw IOException("Incomplete APK download ($downloaded / $contentLength bytes)")
                    }
                    onProgress(downloaded, contentLength)
                }
            }

            if (finalFile.exists()) {
                finalFile.delete()
            }
            if (!partFile.renameTo(finalFile)) {
                partFile.copyTo(finalFile, overwrite = true)
                partFile.delete()
            }
            completed = true
            cleanupOldUpdateFiles(context, keepFileName = finalFile.name)
            finalFile
        } finally {
            conn?.disconnect()
            if (!completed && partFile.exists()) {
                partFile.delete()
            }
        }
    }

    fun cleanupOldUpdateFiles(context: Context, keepFileName: String? = null) {
        val updatesDir = File(context.cacheDir, UPDATES_DIR_NAME)
        if (!updatesDir.exists() || !updatesDir.isDirectory) return
        updatesDir.listFiles()?.forEach { file ->
            if (keepFileName == null || file.name != keepFileName) {
                runCatching { file.delete() }
            }
        }
    }

    internal fun sanitizeApkFileName(assetName: String, versionName: String): String {
        val base = assetName.substringAfterLast('/').substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .takeIf { it.isNotBlank() && it.endsWith(".apk", ignoreCase = true) }
            ?: "Velolift-${versionName.replace(Regex("[^A-Za-z0-9._-]"), "_")}.apk"
        return base
    }

    private fun openRedirectedHttpsConnection(
        initialUrl: String,
        currentVersion: String
    ): HttpURLConnection {
        var currentUrl = initialUrl
        for (hop in 0..MAX_REDIRECTS) {
            if (!currentUrl.startsWith("https://", ignoreCase = true)) {
                throw IOException("Refusing non-HTTPS APK download redirect")
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/octet-stream")
                setRequestProperty("User-Agent", "Velolift-Android/$currentVersion")
            }
            val code = conn.responseCode
            if (code in 300..308 && code != 304) {
                val location = conn.getHeaderField("Location")?.trim()
                conn.disconnect()
                if (location.isNullOrEmpty()) {
                    throw IOException("Missing redirect location ($code)")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
                continue
            }
            if (code !in 200..299) {
                conn.disconnect()
                throw IOException("HTTP $code while downloading APK")
            }
            return conn
        }
        throw IOException("Too many redirects while downloading APK")
    }

    fun formatSizeMb(bytes: Long): String {
        if (bytes <= 0L) return "—"
        val mb = bytes / (1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f MB", mb)
    }
}

object AppUpdateInstaller {

    fun canRequestPackageInstalls(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()
    }

    fun createManageUnknownSourcesIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }

    fun createInstallApkIntent(context: Context, apkFile: File): Intent {
        val authority = "${context.packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(context, authority, apkFile)
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
