package vn.lichgiadinh.calendar.updates

import android.content.Context
import android.content.pm.PackageManager
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

interface UpdateRemote {
    suspend fun fetch(url: String): String
    suspend fun download(url: String, destination: File, maxBytes: Long): String
}

class OkHttpUpdateRemote(
    private val userAgent: String,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .callTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) : UpdateRemote {
    override suspend fun fetch(url: String): String = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json, application/json")
            .header("User-Agent", userAgent)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            response.body?.string() ?: throw IOException("Phản hồi rỗng")
        }
    }

    override suspend fun download(url: String, destination: File, maxBytes: Long): String =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/octet-stream")
                .header("User-Agent", userAgent)
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                val body = response.body ?: throw IOException("Phản hồi rỗng")
                val declared = body.contentLength()
                if (declared > maxBytes) throw IOException("Tệp cập nhật quá lớn.")
                destination.parentFile?.mkdirs()
                val temp = destination.parentFile!!.resolve("${destination.name}.part")
                try {
                    val digest = body.byteStream().use { input ->
                        UpdateEngine.copyWithSha256(input, temp, maxBytes)
                    }
                    if (destination.exists()) destination.delete()
                    if (!temp.renameTo(destination)) {
                        temp.copyTo(destination, overwrite = true)
                        temp.delete()
                    }
                    digest
                } catch (error: Throwable) {
                    temp.delete()
                    throw error
                }
            }
        }
}

class UpdateVerificationException(message: String) : IOException(message)

class UpdateRepository(
    private val context: Context,
    private val remote: UpdateRemote,
    private val latestUrl: String = UpdateEngine.LATEST_RELEASE_URL,
    private val apkVerifier: ApkVerifier = ApkVerifier.NONE
) {
    val updatesDir: File
        get() = File(context.filesDir, "updates").apply { mkdirs() }

    fun currentVersion(): Pair<String, Long> {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            val code = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            (info.versionName ?: "?").toString() to code
        } catch (_: PackageManager.NameNotFoundException) {
            "?" to 0L
        }
    }

    suspend fun check(currentVersionName: String, currentVersionCode: Long): UpdateCheckResult {
        return try {
            val latestText = remote.fetch(latestUrl)
            val manifest = UpdateEngine.manifestAssetUrl(latestText)
                ?: return UpdateCheckResult.Failed("Bản phát hành chưa có thông tin cập nhật.")
            val manifestText = remote.fetch(manifest.first)
            val release = UpdateEngine.buildRelease(latestText, manifestText)
                ?: return UpdateCheckResult.Failed("Thông tin bản cập nhật không hợp lệ.")
            if (UpdateEngine.isNewer(release.versionCode, currentVersionCode)) {
                UpdateCheckResult.Available(release)
            } else {
                UpdateCheckResult.UpToDate(currentVersionName)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            UpdateCheckResult.Failed("Không kiểm tra được cập nhật. Kiểm tra mạng và thử lại.")
        }
    }

    fun downloadedFile(release: UpdateRelease): File? {
        val file = File(updatesDir, release.apkAsset)
        if (!file.isFile || file.length() <= 0L) return null
        if (release.sizeBytes > 0 && file.length() != release.sizeBytes) return null
        val hash = UpdateEngine.sha256Hex(file) ?: return null
        if (!hash.equals(release.sha256, ignoreCase = true)) return null
        if (apkVerifier.verify(file, release) != null) return null
        return file
    }

    suspend fun download(release: UpdateRelease): File {
        val target = File(updatesDir, release.apkAsset)
        val hash = remote.download(
            release.apkUrl,
            target,
            if (release.sizeBytes > 0) release.sizeBytes else UpdateEngine.MAX_APK_BYTES
        )
        if (!hash.equals(release.sha256, ignoreCase = true)) {
            target.delete()
            throw IOException("Tệp cập nhật không khớp SHA-256.")
        }
        if (release.sizeBytes > 0 && target.length() != release.sizeBytes) {
            target.delete()
            throw IOException("Kích thước tệp cập nhật không khớp.")
        }
        val rejected = apkVerifier.verify(target, release)
        if (rejected != null) {
            target.delete()
            throw UpdateVerificationException(rejected)
        }
        return target
    }
}
