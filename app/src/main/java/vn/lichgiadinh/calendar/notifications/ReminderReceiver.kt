package vn.lichgiadinh.calendar.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import vn.lichgiadinh.calendar.CalendarApplication
import vn.lichgiadinh.calendar.MainActivity
import vn.lichgiadinh.calendar.R

internal const val REMINDER_ACTION = "vn.lichgiadinh.calendar.action.REMINDER"
internal const val EXTRA_TITLE = "extra_title"
internal const val EXTRA_TEXT = "extra_text"
internal const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
internal const val EXTRA_TOKEN = "extra_token"

private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

fun hasNotificationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        return false
    }
    return NotificationManagerCompat.from(context).areNotificationsEnabled()
}

fun canScheduleExactAlarms(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val manager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
    return manager.canScheduleExactAlarms()
}

object ReminderNotifications {
    const val CHANNEL_ID = "calendar_reminders"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Nhắc lịch",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Nhắc sự kiện, mùng 1, ngày rằm và giao thừa"
        }
        manager.createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission")
    fun notify(context: Context, notificationId: Int, title: String, text: String): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val text = intent.getStringExtra(EXTRA_TEXT).orEmpty()
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)
        ReminderNotifications.notify(context, notificationId, title, text)
        val app = context.applicationContext as? CalendarApplication ?: return
        val pendingResult = goAsync()
        receiverScope.launch {
            try {
                app.reminderScheduler.rescheduleAll()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Notification was already posted; next boot or app open will retry scheduling.
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? CalendarApplication ?: return
        val pendingResult = goAsync()
        receiverScope.launch {
            try {
                app.reminderScheduler.rescheduleAll()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Next app open will retry restoring reminders from Room.
            } finally {
                try {
                    val settings = app.appSettingsStore.current()
                    vn.lichgiadinh.calendar.updates.UpdateScheduler.ensure(context, settings.autoUpdate)
                } catch (_: Exception) {
                    // Next app open will re-apply update scheduling.
                }
                pendingResult.finish()
            }
        }
    }
}
