package vn.lichgiadinh.calendar.updates

import android.app.Application
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UpdateRepositoryTest {
    private val application: Application get() = RuntimeEnvironment.getApplication()
    private val server = MockWebServer()

    @Before
    fun setUp() {
        server.start()
        File(application.filesDir, "updates").deleteRecursively()
    }

    @After
    fun tearDown() {
        server.shutdown()
        File(application.filesDir, "updates").deleteRecursively()
    }

    private fun sha(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun latestJson(apkUrl: String, manifestUrl: String, apkSize: Long): String = """
        {"tag_name":"v0.12.0","body":"Bản mới","assets":[
          {"name":"update.json","browser_download_url":"$manifestUrl","size":100},
          {"name":"LichViet-release.apk","browser_download_url":"$apkUrl","size":$apkSize}
        ]}
    """.trimIndent()

    private fun manifestJson(sha: String, size: Long, versionCode: Int = 12): String = """
        {"versionCode":$versionCode,"versionName":"0.12.0","apkAsset":"LichViet-release.apk","sha256":"$sha","sizeBytes":$size,"notes":"Sửa lỗi"}
    """.trimIndent()

    @Test
    fun checkFindsUpdateDownloadsAndVerifiesSha256() = runBlocking {
        val apkBytes = "fake-apk-content".toByteArray()
        val apkUrl = server.url("/LichViet-release.apk").toString()
        val manifestUrl = server.url("/update.json").toString()
        server.enqueue(MockResponse().setBody(latestJson(apkUrl, manifestUrl, apkBytes.size.toLong())))
        server.enqueue(MockResponse().setBody(manifestJson(sha(apkBytes), apkBytes.size.toLong())))
        val repository = UpdateRepository(
            application,
            OkHttpUpdateRemote("LichGiaDinh/test (Android)"),
            latestUrl = server.url("/latest").toString()
        )
        val result = repository.check("0.11.0", 11)
        assertTrue(result is UpdateCheckResult.Available)
        val release = (result as UpdateCheckResult.Available).release
        assertEquals(12, release.versionCode)
        assertEquals("Sửa lỗi", release.notes)
        assertNull(repository.downloadedFile(release))

        server.enqueue(MockResponse().setBody(String(apkBytes)))
        val downloaded = repository.download(release)
        assertTrue(downloaded.isFile)
        assertEquals(String(apkBytes), downloaded.readText())
        assertNotNull(repository.downloadedFile(release))
        assertEquals("/latest", server.takeRequest().path)
        assertEquals("/update.json", server.takeRequest().path)
        assertEquals("/LichViet-release.apk", server.takeRequest().path)
    }

    @Test
    fun checkReportsUpToDateForSameOrOlderVersion() = runBlocking {
        val apkBytes = "apk".toByteArray()
        val apkUrl = server.url("/LichViet-release.apk").toString()
        val manifestUrl = server.url("/update.json").toString()
        server.enqueue(MockResponse().setBody(latestJson(apkUrl, manifestUrl, 3)))
        server.enqueue(MockResponse().setBody(manifestJson(sha(apkBytes), 3, versionCode = 11)))
        val repository = UpdateRepository(
            application,
            OkHttpUpdateRemote("LichGiaDinh/test (Android)"),
            latestUrl = server.url("/latest").toString()
        )
        val result = repository.check("0.11.0", 11)
        assertTrue(result is UpdateCheckResult.UpToDate)
        assertEquals("0.11.0", (result as UpdateCheckResult.UpToDate).currentVersionName)
    }

    @Test
    fun checkHandlesMissingManifestAndNetworkErrors() = runBlocking {
        val repository = UpdateRepository(
            application,
            OkHttpUpdateRemote("LichGiaDinh/test (Android)"),
            latestUrl = server.url("/latest").toString()
        )
        server.enqueue(MockResponse().setBody("""{"tag_name":"v1","assets":[]}"""))
        val missing = repository.check("0.11.0", 11)
        assertTrue(missing is UpdateCheckResult.Failed)

        server.enqueue(MockResponse().setResponseCode(404))
        val httpError = repository.check("0.11.0", 11)
        assertTrue(httpError is UpdateCheckResult.Failed)
        assertEquals("Không kiểm tra được cập nhật. Kiểm tra mạng và thử lại.", (httpError as UpdateCheckResult.Failed).message)
    }

    @Test
    fun downloadRejectsApkRejectedBySignatureVerifier() = runBlocking {
        val apkBytes = "fake-apk-content".toByteArray()
        val release = UpdateRelease(
            tag = "v0.12.0",
            versionCode = 12,
            versionName = "0.12.0",
            apkAsset = "LichViet-release.apk",
            apkUrl = server.url("/LichViet-release.apk").toString(),
            manifestUrl = server.url("/update.json").toString(),
            sha256 = sha(apkBytes),
            sizeBytes = apkBytes.size.toLong(),
            notes = ""
        )
        server.enqueue(MockResponse().setBody(String(apkBytes)))
        val repository = UpdateRepository(
            application,
            OkHttpUpdateRemote("LichGiaDinh/test (Android)"),
            latestUrl = server.url("/latest").toString(),
            apkVerifier = ApkVerifier { _, _ -> "Chữ ký APK cập nhật không khớp với ứng dụng đang cài." }
        )
        var rejected: String? = null
        try {
            repository.download(release)
        } catch (error: UpdateVerificationException) {
            rejected = error.message
        }
        assertEquals("Chữ ký APK cập nhật không khớp với ứng dụng đang cài.", rejected)
        assertFalse(File(repository.updatesDir, "LichViet-release.apk").exists())
        assertNull(repository.downloadedFile(release))
    }

    @Test
    fun downloadRejectsWrongHashAndLeavesNoFinalFile() = runBlocking {
        val apkBytes = "real-apk".toByteArray()
        val release = UpdateRelease(
            tag = "v0.12.0",
            versionCode = 12,
            versionName = "0.12.0",
            apkAsset = "LichViet-release.apk",
            apkUrl = server.url("/LichViet-release.apk").toString(),
            manifestUrl = server.url("/update.json").toString(),
            sha256 = sha("different".toByteArray()),
            sizeBytes = apkBytes.size.toLong(),
            notes = ""
        )
        server.enqueue(MockResponse().setBody(String(apkBytes)))
        val repository = UpdateRepository(
            application,
            OkHttpUpdateRemote("LichGiaDinh/test (Android)"),
            latestUrl = server.url("/latest").toString()
        )
        var failed = false
        try {
            repository.download(release)
        } catch (_: java.io.IOException) {
            failed = true
        }
        assertTrue(failed)
        assertFalse(File(repository.updatesDir, "LichViet-release.apk").exists())
        assertNull(repository.downloadedFile(release))
    }
}
