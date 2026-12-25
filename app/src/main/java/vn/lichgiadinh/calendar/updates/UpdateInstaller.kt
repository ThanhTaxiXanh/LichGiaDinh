package vn.lichgiadinh.calendar.updates

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import vn.lichgiadinh.calendar.CalendarApplication
import vn.lichgiadinh.calendar.MainActivity
import vn.lichgiadinh.calendar.R
import vn.lichgiadinh.calendar.notifications.hasNotificationPermission

interface UpdateInstaller {
    fun canInstall(): Boolean
    fun openPermissionSettings()
    fun install(apk: File): Boolean
}

class AndroidUpdateInstaller(context: Context) : UpdateInstaller {
    private val appContext = context.applicationContext

    override fun canInstall(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appContext.packageManager.canRequestPackageInstalls()
        } else {
            true
        }

    override fun openPermissionSettings() {
        runCatching {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${appContext.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(intent)
        }
    }

    override fun install(apk: File): Boolean {
        if (!canInstall()) {
            openPermissionSettings()
            return false
        }
        return runCatching {
            val uri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.updates",
                apk
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}

object UpdateNotifications {
    const val CHANNEL_ID = "app_updates"
    private const val NOTIFICATION_ID = 3001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Cập nhật ứng dụng",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Thông báo khi có bản cập nhật mới"
        }
        manager.createNotificationChannel(channel)
    }

    fun notifyReady(context: Context, release: UpdateRelease): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_INSTALL_UPDATE
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            3001,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Bản cập nhật ${release.versionName} đã sẵn sàng")
            .setContentText("Chạm để cài đặt bản cập nhật Lịch Gia Đình.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Bản cập nhật ${release.versionName} (build ${release.versionCode}) đã được tải và kiểm tra. Chạm để cài đặt."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }
}

object UpdateScheduler {
    const val ACTION_CHECK = "vn.lichgiadinh.calendar.action.UPDATE_CHECK"
    private const val REQUEST_CHECK = 4300
    private const val INTERVAL_MILLIS = 24L * 60L * 60L * 1000L

    fun ensure(context: Context, enabled: Boolean) {
        if (enabled) schedule(context) else cancel(context)
    }

    fun schedule(context: Context) {
        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CHECK,
            Intent(context, UpdateCheckReceiver::class.java).setAction(ACTION_CHECK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            manager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + INTERVAL_MILLIS,
                pending
            )
        }
    }

    fun cancel(context: Context) {
        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CHECK,
            Intent(context, UpdateCheckReceiver::class.java).setAction(ACTION_CHECK),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        manager.cancel(pending)
        pending.cancel()
    }
}

private val updateScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

class UpdateCheckReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? CalendarApplication ?: return
        val pending = goAsync()
        updateScope.launch {
            try {
                val settings = app.appSettingsStore.current()
                if (!settings.autoUpdate) return@launch
                val current = app.updateRepository.currentVersion()
                val result = app.updateRepository.check(current.first, current.second)
                if (result is UpdateCheckResult.Available) {
                    val file = app.updateRepository.downloadedFile(result.release)
                        ?: app.updateRepository.download(result.release)
                    if (file.exists()) UpdateNotifications.notifyReady(context, result.release)
                }
                UpdateScheduler.schedule(context)
            } catch (_: Exception) {
                UpdateScheduler.schedule(context)
            } finally {
                pending.finish()
            }
        }
    }
}
