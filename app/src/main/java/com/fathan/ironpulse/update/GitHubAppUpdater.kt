package com.fathan.ironpulse.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.VisibleForTesting
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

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
    val isPrerelease: Boolean = false,
    val versionCode: Long = 0L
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

internal data class AtomReleaseMetadata(
    val title: String,
    val notes: String,
    val publishedAtIso: String
)

internal data class CachedApiRelease(
    val etag: String?,
    val release: AppUpdateReleaseInfo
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
    const val UPDATE_MANIFEST_FILE = "velolift-update.json"

    private val repoSegmentRegex = Regex("^[A-Za-z0-9_.-]+$")
    private val apkHrefRegex = Regex("""href\s*=\s*["']([^"']+/releases/download/[^"']+\.apk(?:\?[^"']*)?)["']""", RegexOption.IGNORE_CASE)
    private val assetSizeRegex = Regex("""(\d+(?:[.,]\d+)?)\s*(Bytes|KB|MB|GB)\b""", RegexOption.IGNORE_CASE)
    private val htmlTagRegex = Regex("<[^>]+>")
    private val multiBlankLinesRegex = Regex("\n{3,}")

    private val apiEtagCache = ConcurrentHashMap<String, CachedApiRelease>()

    @VisibleForTesting
    internal fun clearReleaseCacheForTesting() {
        apiEtagCache.clear()
    }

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

    fun isUpdateAvailable(
        release: AppUpdateReleaseInfo,
        currentVersionName: String,
        currentVersionCode: Long = 0L
    ): Boolean {
        val remoteVersion = release.versionName.trim().ifEmpty { release.tagName }
        if (isNewerVersion(remoteVersion, currentVersionName)) return true
        val remoteSemver = parseSemanticVersion(remoteVersion)
        val localSemver = parseSemanticVersion(currentVersionName)
        val sameVersion = if (remoteSemver != null && localSemver != null) {
            remoteSemver.compareTo(localSemver) == 0
        } else {
            normalizeVersionLabel(remoteVersion).equals(
                normalizeVersionLabel(currentVersionName),
                ignoreCase = true
            )
        }
        return sameVersion &&
            release.versionCode > 0L &&
            currentVersionCode > 0L &&
            release.versionCode > currentVersionCode
    }

    internal fun chooseBestApkAsset(candidates: List<ApkAssetChoice>): ApkAssetChoice? {
        if (candidates.isEmpty()) return null
        return candidates.firstOrNull { it.name.endsWith("-release.apk", ignoreCase = true) }
            ?: candidates.firstOrNull {
                it.name.contains("release", ignoreCase = true) &&
                    !it.name.contains("debug", ignoreCase = true)
            }
            ?: candidates.firstOrNull { !it.name.contains("debug", ignoreCase = true) }
            ?: candidates.first()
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
        return chooseBestApkAsset(candidates)
    }

    internal fun parseDirectManifestJson(rawJson: String): ReleaseFetchOutcome {
        return try {
            val root = JSONObject(rawJson)
            val tagName = root.optString("tag_name").trim()
            if (tagName.isEmpty()) {
                return ReleaseFetchOutcome.Failure(UpdateErrorKind.REPO_OR_RELEASE_NOT_FOUND)
            }
            val downloadUrl = root.optString("download_url").trim()
            val assetName = root.optString("asset_name").trim()
            if (!downloadUrl.startsWith("https://", ignoreCase = true) ||
                !assetName.endsWith(".apk", ignoreCase = true)
            ) {
                return ReleaseFetchOutcome.Failure(UpdateErrorKind.NO_APK_ASSET)
            }
            val versionName = root.optString("version_name").trim()
                .ifEmpty { normalizeVersionLabel(tagName).ifEmpty { tagName } }
            val title = root.optString("release_title").trim().ifEmpty { tagName }
            val notes = root.optString("release_notes").trim()
            val publishedAt = root.optString("published_at").trim()
            val htmlUrl = root.optString("html_url").trim()
            val assetSize = root.optLong("asset_size_bytes", 0L).coerceAtLeast(0L)
            val prerelease = root.optBoolean("prerelease", false)
            val versionCode = root.optLong("version_code", 0L).coerceAtLeast(0L)
            ReleaseFetchOutcome.Success(
                AppUpdateReleaseInfo(
                    tagName = tagName,
                    versionName = versionName,
                    releaseTitle = title,
                    releaseNotes = notes,
                    publishedAtIso = publishedAt,
                    htmlUrl = htmlUrl,
                    assetName = assetName,
                    downloadUrl = downloadUrl,
                    assetSizeBytes = assetSize,
                    isPrerelease = prerelease,
                    versionCode = versionCode
                )
            )
        } catch (t: Throwable) {
            ReleaseFetchOutcome.Failure(UpdateErrorKind.HTTP_ERROR, t.localizedMessage)
        }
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

    internal fun parseLatestReleaseTagFromLocation(locationHeader: String?, repoSlug: String): String? {
        val raw = locationHeader?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val pathOnly = raw.substringBefore('?').substringBefore('#')
        val marker = "/releases/tag/"
        val idx = pathOnly.indexOf(marker, ignoreCase = true)
        if (idx < 0) return null
        val encodedTag = pathOnly.substring(idx + marker.length).trim('/')
        if (encodedTag.isEmpty()) return null
        return runCatching { URLDecoder.decode(encodedTag, "UTF-8") }
            .getOrDefault(encodedTag)
            .takeIf { it.isNotBlank() }
    }

    internal fun parseExpandedAssetsHtml(rawHtml: String, repoSlug: String): ApkAssetChoice? {
        if (rawHtml.isBlank()) return null
        val candidates = mutableListOf<ApkAssetChoice>()
        val seenUrls = HashSet<String>()
        val matches = apkHrefRegex.findAll(rawHtml).toList()
        for ((index, match) in matches.withIndex()) {
            val rawHref = match.groupValues[1].trim()
            val fullUrl = when {
                rawHref.startsWith("https://", ignoreCase = true) -> rawHref
                rawHref.startsWith("/") -> "https://github.com$rawHref"
                else -> "https://github.com/$rawHref"
            }
            if (!seenUrls.add(fullUrl)) continue
            val cleanPath = rawHref.substringBefore('?').substringBefore('#')
            val rawName = cleanPath.substringAfterLast('/')
            val assetName = runCatching { URLDecoder.decode(rawName, "UTF-8") }.getOrDefault(rawName)
            if (!assetName.endsWith(".apk", ignoreCase = true)) continue

            val nextStart = matches.getOrNull(index + 1)?.range?.first ?: rawHtml.length
            val rowEnd = rawHtml.indexOf("</li>", startIndex = match.range.last)
                .takeIf { it in (match.range.last + 1)..nextStart }
                ?: minOf(rawHtml.length, minOf(nextStart, match.range.last + 700))
            val snippet = rawHtml.substring(match.range.last, rowEnd)
            val parsedSize = parseHumanByteSize(snippet)

            candidates.add(
                ApkAssetChoice(
                    name = assetName,
                    downloadUrl = fullUrl,
                    sizeBytes = parsedSize
                )
            )
        }
        return chooseBestApkAsset(candidates)
    }

    private fun parseHumanByteSize(snippet: String): Long {
        val match = assetSizeRegex.find(snippet) ?: return 0L
        val num = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return 0L
        val unit = match.groupValues[2].uppercase(Locale.ROOT)
        val multiplier = when (unit) {
            "GB" -> 1024.0 * 1024.0 * 1024.0
            "MB" -> 1024.0 * 1024.0
            "KB" -> 1024.0
            else -> 1.0
        }
        return (num * multiplier).toLong().coerceAtLeast(0L)
    }

    internal fun parseReleasesAtomMetadata(rawXml: String, targetTag: String): AtomReleaseMetadata? {
        if (rawXml.isBlank()) return null
        return try {
            val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
            val parser = factory.newPullParser()
            parser.setInput(StringReader(rawXml))

            var inEntry = false
            var currentTag = ""
            var entryTitle = ""
            var entryUpdated = ""
            var entryContent = ""
            var entryId = ""
            var entryLinkHref = ""

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        val name = parser.name.orEmpty().lowercase(Locale.ROOT)
                        if (name == "entry") {
                            inEntry = true
                            entryTitle = ""
                            entryUpdated = ""
                            entryContent = ""
                            entryId = ""
                            entryLinkHref = ""
                        } else if (inEntry) {
                            currentTag = name
                            if (name == "link") {
                                val href = parser.getAttributeValue(null, "href").orEmpty().trim()
                                if (href.isNotEmpty()) entryLinkHref = href
                            }
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (inEntry) {
                            when (currentTag) {
                                "title" -> entryTitle += parser.text.orEmpty()
                                "updated" -> entryUpdated += parser.text.orEmpty()
                                "content" -> entryContent += parser.text.orEmpty()
                                "id" -> entryId += parser.text.orEmpty()
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        val name = parser.name.orEmpty().lowercase(Locale.ROOT)
                        if (name == currentTag) currentTag = ""
                        if (name == "entry" && inEntry) {
                            val linkTag = parseLatestReleaseTagFromLocation(entryLinkHref, "")
                            val idTag = entryId.trim().substringAfterLast('/')
                            if (linkTag.equals(targetTag, ignoreCase = true) ||
                                idTag.equals(targetTag, ignoreCase = true)
                            ) {
                                return AtomReleaseMetadata(
                                    title = entryTitle.trim().ifEmpty { targetTag },
                                    notes = cleanAtomHtmlToPlainText(entryContent),
                                    publishedAtIso = entryUpdated.trim()
                                )
                            }
                            inEntry = false
                        }
                    }
                }
                eventType = parser.next()
            }
            null
        } catch (_: Throwable) {
            null
        }
    }

    private fun cleanAtomHtmlToPlainText(rawHtml: String): String {
        if (rawHtml.isBlank()) return ""
        val withBreaks = rawHtml
            .replace(Regex("(?i)<br\\s*/?>"), "\n")
            .replace(Regex("(?i)<li[^>]*>"), "\n- ")
            .replace(Regex("(?i)</(p|div|li|h[1-6]|ul|ol)>"), "\n")
        val stripped = htmlTagRegex.replace(withBreaks, "")
        val decoded = stripped
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")
        return multiBlankLinesRegex.replace(decoded.trim(), "\n\n")
    }

    private fun encodePathSegment(segment: String): String {
        return URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
    }

    /**
     * Checks for the latest release using rate-limit-free GitHub CDN & Web channels first,
     * keeping GitHub REST API (with ETag `If-None-Match` caching) strictly as a final fallback.
     */
    suspend fun fetchLatestRelease(
        repoSlug: String,
        currentVersion: String
    ): ReleaseFetchOutcome = withContext(Dispatchers.IO) {
        val normalizedSlug = normalizeGitHubRepoSlug(repoSlug)
            ?: return@withContext ReleaseFetchOutcome.Failure(UpdateErrorKind.REPO_NOT_CONFIGURED)

        try {
            // Tier 1: Direct release manifest attached by CI on GitHub Release CDN (0 API rate-limit)
            when (val manifestOutcome = fetchDirectReleaseManifest(normalizedSlug, currentVersion)) {
                is ReleaseFetchOutcome.Success -> return@withContext manifestOutcome
                is ReleaseFetchOutcome.Failure -> {
                    if (manifestOutcome.kind == UpdateErrorKind.NETWORK_ERROR) {
                        return@withContext manifestOutcome
                    }
                }
                null -> Unit // 404 or not present on this release -> seamlessly fall through to Tier 2
            }

            // Tier 2: Direct GitHub Web release redirect + expanded_assets + Atom feed (0 API rate-limit)
            when (val webOutcome = fetchViaGitHubWebRelease(normalizedSlug, currentVersion)) {
                is ReleaseFetchOutcome.Success -> return@withContext webOutcome
                is ReleaseFetchOutcome.Failure -> {
                    if (webOutcome.kind == UpdateErrorKind.NETWORK_ERROR ||
                        webOutcome.kind == UpdateErrorKind.REPO_OR_RELEASE_NOT_FOUND
                    ) {
                        return@withContext webOutcome
                    }
                }
                null -> Unit // Fallback to Tier 3 if expanded_assets markup yielded nothing
            }

            // Tier 3: GitHub REST API with If-None-Match ETag caching as final fallback
            fetchViaGitHubApiWithEtag(normalizedSlug, currentVersion)
        } catch (ce: CancellationException) {
            throw ce
        } catch (ioe: IOException) {
            ReleaseFetchOutcome.Failure(UpdateErrorKind.NETWORK_ERROR, ioe.localizedMessage)
        } catch (t: Throwable) {
            ReleaseFetchOutcome.Failure(UpdateErrorKind.HTTP_ERROR, t.localizedMessage)
        }
    }

    private fun fetchDirectReleaseManifest(
        normalizedSlug: String,
        currentVersion: String
    ): ReleaseFetchOutcome? {
        val manifestUrl = "https://github.com/$normalizedSlug/releases/latest/download/$UPDATE_MANIFEST_FILE"
        var conn: HttpURLConnection? = null
        return try {
            conn = openRedirectedHttpsConnection(
                initialUrl = manifestUrl,
                currentVersion = currentVersion,
                acceptHeader = "application/json",
                allowNotFoundAsNull = true
            ) ?: return null
            val payload = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = parseDirectManifestJson(payload)
            if (parsed is ReleaseFetchOutcome.Success) parsed else null
        } catch (ce: CancellationException) {
            throw ce
        } catch (ioe: IOException) {
            ReleaseFetchOutcome.Failure(UpdateErrorKind.NETWORK_ERROR, ioe.localizedMessage)
        } catch (_: Throwable) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun fetchViaGitHubWebRelease(
        normalizedSlug: String,
        currentVersion: String
    ): ReleaseFetchOutcome? {
        val latestUrl = "https://github.com/$normalizedSlug/releases/latest"
        var conn: HttpURLConnection? = null
        val tagName: String
        try {
            conn = (URL(latestUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                useCaches = false
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "text/html,application/xhtml+xml")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("Pragma", "no-cache")
                setRequestProperty("User-Agent", "Velolift-Android/$currentVersion")
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return ReleaseFetchOutcome.Failure(UpdateErrorKind.REPO_OR_RELEASE_NOT_FOUND)
            }
            if (code in 300..308 && code != 304) {
                val location = conn.getHeaderField("Location")
                val parsedTag = parseLatestReleaseTagFromLocation(location, normalizedSlug)
                if (parsedTag.isNullOrBlank()) {
                    return ReleaseFetchOutcome.Failure(UpdateErrorKind.REPO_OR_RELEASE_NOT_FOUND)
                }
                tagName = parsedTag
            } else {
                return null
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (ioe: IOException) {
            return ReleaseFetchOutcome.Failure(UpdateErrorKind.NETWORK_ERROR, ioe.localizedMessage)
        } catch (_: Throwable) {
            return null
        } finally {
            conn?.disconnect()
        }

        val encodedTag = encodePathSegment(tagName)
        val versionLabel = normalizeVersionLabel(tagName).ifEmpty { tagName }
        val releaseHtmlUrl = "https://github.com/$normalizedSlug/releases/tag/$encodedTag"

        // Fast short-circuit: when installed version is already up-to-date, avoid extra network hops
        if (currentVersion.isNotBlank() && !isNewerVersion(tagName, currentVersion)) {
            return ReleaseFetchOutcome.Success(
                AppUpdateReleaseInfo(
                    tagName = tagName,
                    versionName = versionLabel,
                    releaseTitle = "Velolift $tagName",
                    releaseNotes = "",
                    publishedAtIso = "",
                    htmlUrl = releaseHtmlUrl,
                    assetName = "IronPulse-$versionLabel-release.apk",
                    downloadUrl = releaseHtmlUrl,
                    assetSizeBytes = 0L,
                    isPrerelease = false
                )
            )
        }

        val expandedAssetsUrl = "https://github.com/$normalizedSlug/releases/expanded_assets/$encodedTag"
        val assetsHtml = fetchTextBestEffort(expandedAssetsUrl, currentVersion, "text/html") ?: return null
        val apkChoice = parseExpandedAssetsHtml(assetsHtml, normalizedSlug) ?: return null

        val atomXml = fetchTextBestEffort(
            url = "https://github.com/$normalizedSlug/releases.atom",
            currentVersion = currentVersion,
            acceptHeader = "application/atom+xml,application/xml,text/xml"
        )
        val atomMeta = atomXml?.let { parseReleasesAtomMetadata(it, tagName) }

        return ReleaseFetchOutcome.Success(
            AppUpdateReleaseInfo(
                tagName = tagName,
                versionName = versionLabel,
                releaseTitle = atomMeta?.title?.ifBlank { tagName } ?: "Velolift $tagName",
                releaseNotes = atomMeta?.notes.orEmpty(),
                publishedAtIso = atomMeta?.publishedAtIso.orEmpty(),
                htmlUrl = releaseHtmlUrl,
                assetName = apkChoice.name,
                downloadUrl = apkChoice.downloadUrl,
                assetSizeBytes = apkChoice.sizeBytes,
                isPrerelease = tagName.contains("-", ignoreCase = true)
            )
        )
    }

    private fun fetchTextBestEffort(
        url: String,
        currentVersion: String,
        acceptHeader: String
    ): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = openRedirectedHttpsConnection(
                initialUrl = url,
                currentVersion = currentVersion,
                acceptHeader = acceptHeader,
                allowNotFoundAsNull = true
            ) ?: return null
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: Throwable) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun fetchViaGitHubApiWithEtag(
        normalizedSlug: String,
        currentVersion: String
    ): ReleaseFetchOutcome {
        val apiUrl = "https://api.github.com/repos/$normalizedSlug/releases/latest"
        val cached = apiEtagCache[normalizedSlug]
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                useCaches = false
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", "Velolift-Android/$currentVersion")
                if (!cached?.etag.isNullOrBlank()) {
                    setRequestProperty("If-None-Match", cached!!.etag)
                }
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_MODIFIED && cached != null) {
                return ReleaseFetchOutcome.Success(cached.release)
            }
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return ReleaseFetchOutcome.Failure(UpdateErrorKind.REPO_OR_RELEASE_NOT_FOUND)
            }
            if (code == HttpURLConnection.HTTP_FORBIDDEN || code == 429) {
                return if (cached != null) {
                    ReleaseFetchOutcome.Success(cached.release)
                } else {
                    ReleaseFetchOutcome.Failure(UpdateErrorKind.RATE_LIMITED)
                }
            }
            if (code !in 200..299) {
                return ReleaseFetchOutcome.Failure(
                    UpdateErrorKind.HTTP_ERROR,
                    "HTTP $code"
                )
            }
            val etag = conn.getHeaderField("ETag")?.trim()
            val payload = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val outcome = parseLatestReleaseJson(payload)
            if (outcome is ReleaseFetchOutcome.Success) {
                apiEtagCache[normalizedSlug] = CachedApiRelease(etag = etag, release = outcome.release)
            }
            outcome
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
                ?: throw IOException("Release APK not found")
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
        currentVersion: String,
        acceptHeader: String = "application/octet-stream",
        allowNotFoundAsNull: Boolean = false
    ): HttpURLConnection? {
        var currentUrl = initialUrl
        for (hop in 0..MAX_REDIRECTS) {
            if (!currentUrl.startsWith("https://", ignoreCase = true)) {
                throw IOException("Refusing non-HTTPS redirect")
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                useCaches = false
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", acceptHeader)
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("Pragma", "no-cache")
                setRequestProperty("User-Agent", "Velolift-Android/$currentVersion")
            }
            val code = conn.responseCode
            if (allowNotFoundAsNull && code == HttpURLConnection.HTTP_NOT_FOUND) {
                conn.disconnect()
                return null
            }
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
                throw IOException("HTTP $code while fetching $currentUrl")
            }
            return conn
        }
        throw IOException("Too many redirects while fetching update")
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
