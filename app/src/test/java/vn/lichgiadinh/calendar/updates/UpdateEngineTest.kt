package vn.lichgiadinh.calendar.updates

import java.io.ByteArrayInputStream
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateEngineTest {
    private val sha = "a".repeat(64)

    private fun latest(
        updateUrl: String = "https://example.test/update.json",
        apkUrl: String = "https://example.test/LichViet-release.apk",
        apkSize: Long = 3L
    ) = """
        {"tag_name":"v0.12.0","body":"Ghi chú phát hành","assets":[
          {"name":"update.json","browser_download_url":"$updateUrl","size":120},
          {"name":"LichViet-release.apk","browser_download_url":"$apkUrl","size":$apkSize}
        ]}
    """.trimIndent()

    private fun manifest(
        versionCode: Int = 12,
        size: Long = 3L,
        sha256: String = sha
    ) = """
        {"versionCode":$versionCode,"versionName":"0.12.0","apkAsset":"LichViet-release.apk",
         "sha256":"$sha256","sizeBytes":$size,"notes":"Có tính năng mới","publishedAt":"2026-12-25T00:00:00Z"}
    """.trimIndent()

    @Test
    fun comparesVersionCodesAndParsesManifest() {
        assertTrue(UpdateEngine.isNewer(12, 11))
        assertFalse(UpdateEngine.isNewer(11, 11))
        assertFalse(UpdateEngine.isNewer(10, 11))
        val parsed = UpdateEngine.parseManifest(manifest())!!
        assertEquals(12, parsed.versionCode)
        assertEquals("0.12.0", parsed.versionName)
        assertEquals(sha, parsed.sha256)
        assertEquals(3L, parsed.sizeBytes)
        assertNull(UpdateEngine.parseManifest(manifest(sha256 = "abc")))
        assertNull(UpdateEngine.parseManifest(manifest(versionCode = 0)))
        assertNull(UpdateEngine.parseManifest("not json"))
    }

    @Test
    fun buildsReleaseFromLatestJsonAndManifest() {
        val release = UpdateEngine.buildRelease(latest(), manifest())!!
        assertEquals("v0.12.0", release.tag)
        assertEquals(12, release.versionCode)
        assertEquals("0.12.0", release.versionName)
        assertEquals("https://example.test/LichViet-release.apk", release.apkUrl)
        assertEquals("https://example.test/update.json", release.manifestUrl)
        assertEquals(sha, release.sha256)
        assertEquals(3L, release.sizeBytes)
        assertEquals("Có tính năng mới", release.notes)
        assertEquals(
            "https://example.test/update.json" to "v0.12.0",
            UpdateEngine.manifestAssetUrl(latest())
        )
    }

    @Test
    fun rejectsInvalidReleaseMetadata() {
        val noManifest = """{"tag_name":"v1","assets":[{"name":"LichViet-release.apk","browser_download_url":"https://example.test/a.apk","size":3}]}"""
        assertNull(UpdateEngine.buildRelease(noManifest, manifest()))
        assertNull(UpdateEngine.manifestAssetUrl(noManifest))
        val noApk = """{"tag_name":"v1","assets":[{"name":"update.json","browser_download_url":"https://example.test/u.json","size":1}]}"""
        assertNull(UpdateEngine.buildRelease(noApk, manifest()))
        val mismatchSize = UpdateEngine.buildRelease(latest(apkSize = 5L), manifest(size = 3L))
        assertNull(mismatchSize)
        val crossHost = UpdateEngine.buildRelease(
            latest(apkUrl = "https://other.example.test/LichViet-release.apk"),
            manifest()
        )
        assertNull(crossHost)
        val badAsset = UpdateEngine.buildRelease(
            latest(),
            manifest().replace("LichViet-release.apk", "manifest.json")
        )
        assertNull(badAsset)
        val badJson = UpdateEngine.buildRelease("{}", manifest())
        assertNull(badJson)
    }

    @Test
    fun computesSha256AndCopiesWithLimit() {
        val directory = File(System.getProperty("java.io.tmpdir"), "update-engine-test-${System.nanoTime()}")
        directory.mkdirs()
        try {
            val file = File(directory, "sample.bin")
            val bytes = "abc".toByteArray()
            val digest = UpdateEngine.copyWithSha256(ByteArrayInputStream(bytes), file, 100)
            assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", digest)
            assertEquals(digest, UpdateEngine.sha256Hex(file))
            assertEquals("abc", file.readText())
            val tooLarge = File(directory, "large.bin")
            var failed = false
            try {
                UpdateEngine.copyWithSha256(ByteArrayInputStream(ByteArray(20)), tooLarge, 10)
            } catch (_: java.io.IOException) {
                failed = true
            }
            assertTrue(failed)
            assertNotNull(UpdateEngine.sha256Hex(file))
        } finally {
            directory.deleteRecursively()
        }
    }
}
