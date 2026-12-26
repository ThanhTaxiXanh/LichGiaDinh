package vn.lichgiadinh.calendar.updates

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull

data class UpdateManifest(
    val versionCode: Int,
    val versionName: String,
    val apkAsset: String = "LichViet-release.apk",
    val sha256: String,
    val sizeBytes: Long = 0,
    val notes: String = "",
    val publishedAt: String = ""
)

internal data class ReleaseAssetJson(
    val name: String = "",
    val browser_download_url: String = "",
    val size: Long = 0
)

internal data class LatestReleaseJson(
    val tag_name: String = "",
    val body: String = "",
    val assets: List<ReleaseAssetJson> = emptyList()
)

data class UpdateRelease(
    val tag: String,
    val versionCode: Int,
    val versionName: String,
    val apkAsset: String,
    val apkUrl: String,
    val manifestUrl: String,
    val sha256: String,
    val sizeBytes: Long,
    val notes: String
)

sealed interface UpdateCheckResult {
    data class UpToDate(val currentVersionName: String) : UpdateCheckResult
    data class Available(val release: UpdateRelease) : UpdateCheckResult
    data class Failed(val message: String) : UpdateCheckResult
}

object UpdateEngine {
    const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/ThanhTaxiXanh/LichGiaDinh/releases/latest"
    const val MANIFEST_ASSET = "update.json"
    const val DEFAULT_APK_ASSET = "LichViet-release.apk"
    const val MAX_APK_BYTES = 100L * 1024L * 1024L

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val shaRegex = Regex("[0-9a-fA-F]{64}")

    fun isNewer(candidateVersionCode: Int, currentVersionCode: Long): Boolean =
        candidateVersionCode.toLong() > currentVersionCode

    private fun stringField(obj: JsonObject, key: String): String? =
        (obj[key] as? JsonPrimitive)?.contentOrNull

    private fun longField(obj: JsonObject, key: String): Long? =
        (obj[key] as? JsonPrimitive)?.longOrNull

    private fun intField(obj: JsonObject, key: String): Int? =
        (obj[key] as? JsonPrimitive)?.intOrNull

    private fun parseLatest(text: String): LatestReleaseJson? {
        val root = runCatching { json.parseToJsonElement(text) }.getOrNull() as? JsonObject
            ?: return null
        val assets = (root["assets"] as? JsonArray)?.mapNotNull { element ->
            val obj = element as? JsonObject ?: return@mapNotNull null
            val name = stringField(obj, "name") ?: return@mapNotNull null
            val url = stringField(obj, "browser_download_url") ?: return@mapNotNull null
            ReleaseAssetJson(name, url, longField(obj, "size") ?: 0L)
        }.orEmpty()
        return LatestReleaseJson(
            tag_name = stringField(root, "tag_name").orEmpty(),
            body = stringField(root, "body").orEmpty(),
            assets = assets
        )
    }

    private fun manifestFrom(text: String): UpdateManifest? {
        val root = runCatching { json.parseToJsonElement(text) }.getOrNull() as? JsonObject
            ?: return null
        val versionCode = intField(root, "versionCode") ?: return null
        val versionName = stringField(root, "versionName")?.takeIf { it.isNotBlank() } ?: return null
        val apkAsset = stringField(root, "apkAsset")?.takeIf { it.isNotBlank() } ?: DEFAULT_APK_ASSET
        val sha = stringField(root, "sha256") ?: return null
        val size = longField(root, "sizeBytes") ?: 0L
        val notes = stringField(root, "notes").orEmpty()
        val publishedAt = stringField(root, "publishedAt").orEmpty()
        val manifest = UpdateManifest(
            versionCode = versionCode,
            versionName = versionName,
            apkAsset = apkAsset,
            sha256 = sha,
            sizeBytes = size,
            notes = notes,
            publishedAt = publishedAt
        )
        return manifest.takeIf {
            it.versionCode > 0 &&
                shaRegex.matches(it.sha256) &&
                it.sizeBytes in 0..MAX_APK_BYTES
        }
    }

    fun parseManifest(text: String): UpdateManifest? = manifestFrom(text)

    fun manifestAssetUrl(latestJsonText: String): Pair<String, String>? {
        val latest = parseLatest(latestJsonText) ?: return null
        val asset = latest.assets.firstOrNull { it.name == MANIFEST_ASSET } ?: return null
        if (asset.browser_download_url.isBlank()) return null
        return asset.browser_download_url to latest.tag_name
    }

    fun buildRelease(latestJsonText: String, manifestText: String): UpdateRelease? {
        val latest = parseLatest(latestJsonText) ?: return null
        val manifest = manifestFrom(manifestText) ?: return null
        val manifestAsset = latest.assets.firstOrNull { it.name == MANIFEST_ASSET } ?: return null
        val apkAsset = latest.assets.firstOrNull { it.name == manifest.apkAsset } ?: return null
        if (apkAsset.browser_download_url.isBlank()) return null
        if (!manifest.apkAsset.endsWith(".apk", ignoreCase = true)) return null
        if (!sameOrigin(apkAsset.browser_download_url, manifestAsset.browser_download_url)) return null
        if (manifest.sizeBytes > 0 && apkAsset.size > 0 && manifest.sizeBytes != apkAsset.size) return null
        val size = if (manifest.sizeBytes > 0) manifest.sizeBytes else apkAsset.size
        if (size > MAX_APK_BYTES) return null
        return UpdateRelease(
            tag = latest.tag_name.ifBlank { "v${manifest.versionName}" },
            versionCode = manifest.versionCode,
            versionName = manifest.versionName,
            apkAsset = manifest.apkAsset,
            apkUrl = apkAsset.browser_download_url,
            manifestUrl = manifestAsset.browser_download_url,
            sha256 = manifest.sha256.lowercase(),
            sizeBytes = size,
            notes = manifest.notes.ifBlank { latest.body }.trim()
        )
    }

    private fun sameOrigin(first: String, second: String): Boolean = runCatching {
        val a = java.net.URI(first)
        val b = java.net.URI(second)
        val scheme = a.scheme?.lowercase()
        (scheme == "https" || scheme == "http") &&
            scheme == b.scheme?.lowercase() &&
            !a.host.isNullOrBlank() &&
            a.host.equals(b.host, ignoreCase = true)
    }.getOrDefault(false)

    fun sha256Hex(file: File): String? = runCatching {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    }.getOrNull()

    fun copyWithSha256(input: java.io.InputStream, destination: File, maxBytes: Long): String {
        val digest = MessageDigest.getInstance("SHA-256")
        var total = 0L
        FileOutputStream(destination).use { output ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                total += read
                if (total > maxBytes) throw java.io.IOException("Tệp cập nhật quá lớn.")
                digest.update(buffer, 0, read)
                output.write(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
