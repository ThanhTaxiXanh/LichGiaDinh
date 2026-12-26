package vn.lichgiadinh.calendar.updates

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import java.io.File
import java.security.MessageDigest

/** Verifies that a downloaded update APK is the same app, the expected build and signed by the installed key. */
fun interface ApkVerifier {
    /** Returns a user-readable reason when the APK must be rejected, or null when it is acceptable. */
    fun verify(apk: File, release: UpdateRelease): String?

    companion object {
        val NONE = ApkVerifier { _, _ -> null }
    }
}

@Suppress("DEPRECATION")
class AndroidApkVerifier(context: Context) : ApkVerifier {
    private val appContext = context.applicationContext

    override fun verify(apk: File, release: UpdateRelease): String? {
        if (!apk.isFile || apk.length() <= 0L) return "Tệp cập nhật không tồn tại."
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
        val archive = appContext.packageManager.getPackageArchiveInfo(apk.absolutePath, flags)
            ?: return "Tệp cập nhật không phải APK hợp lệ."
        if (archive.packageName != appContext.packageName) {
            return "Gói cập nhật không đúng ứng dụng."
        }
        val archiveVersion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            archive.longVersionCode
        } else {
            archive.versionCode.toLong()
        }
        if (archiveVersion != release.versionCode.toLong()) {
            return "Phiên bản trong APK không khớp thông tin cập nhật."
        }
        val installed = try {
            appContext.packageManager.getPackageInfo(appContext.packageName, flags)
        } catch (_: PackageManager.NameNotFoundException) {
            null
        } ?: return "Không đọc được chữ ký ứng dụng đang cài."
        val expected = currentSignerDigests(installed)
        val accepted = archiveSignerDigests(archive)
        if (expected.isEmpty() || accepted.isEmpty()) {
            return "Không đọc được chữ ký APK cập nhật."
        }
        return if (accepted.containsAll(expected)) {
            null
        } else {
            "Chữ ký APK cập nhật không khớp với ứng dụng đang cài."
        }
    }

    private fun currentSignerDigests(info: PackageInfo): Set<String> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signing = info.signingInfo ?: return emptySet()
            return signing.apkContentsSigners.orEmpty().map { it.sha256() }.toSet()
        }
        return info.signatures.orEmpty().map { it.sha256() }.toSet()
    }

    // Includes the rotation lineage so a release signed with a rotated key can still
    // update an install signed with the previous key on Android 9+.
    private fun archiveSignerDigests(info: PackageInfo): Set<String> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signing = info.signingInfo ?: return emptySet()
            val digests = mutableSetOf<String>()
            signing.apkContentsSigners.orEmpty().forEach { digests.add(it.sha256()) }
            signing.signingCertificateHistory.orEmpty().forEach { digests.add(it.sha256()) }
            return digests
        }
        return info.signatures.orEmpty().map { it.sha256() }.toSet()
    }

    private fun Signature.sha256(): String =
        MessageDigest.getInstance("SHA-256")
            .digest(toByteArray())
            .joinToString("") { "%02x".format(it) }
}
