package vn.lichgiadinh.calendar.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.Clock
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import vn.lichgiadinh.calendar.events.EventRepository

interface AlarmBackend {
    fun canScheduleExact(): Boolean
    fun schedule(reminder: PlannedReminder, exact: Boolean)
    fun cancel(token: String)
}

class AndroidAlarmBackend(context: Context) : AlarmBackend {
    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun canScheduleExact(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

    override fun schedule(reminder: PlannedReminder, exact: Boolean) {
        val pending = pendingIntent(reminder, PendingIntent.FLAG_UPDATE_CURRENT)
        if (exact) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    reminder.triggerAtMillis,
                    pending
                )
                return
            } catch (_: SecurityException) {
                // Permission was revoked between check and schedule; fall back to an inexact alarm.
            }
        }
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.triggerAtMillis, pending)
    }

    override fun cancel(token: String) {
        val requestCode = ReminderPlanner.requestCodeForToken(token)
        val intent = Intent(appContext, ReminderReceiver::class.java).setAction(REMINDER_ACTION)
        val pending = PendingIntent.getBroadcast(
            appContext,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
            pending.cancel()
        }
    }

    private fun pendingIntent(reminder: PlannedReminder, flags: Int): PendingIntent {
        val intent = Intent(appContext, ReminderReceiver::class.java)
            .setAction(REMINDER_ACTION)
            .putExtra(EXTRA_TITLE, reminder.title)
            .putExtra(EXTRA_TEXT, reminder.text)
            .putExtra(EXTRA_NOTIFICATION_ID, reminder.notificationId)
            .putExtra(EXTRA_TOKEN, reminder.token)
        return PendingIntent.getBroadcast(
            appContext,
            reminder.requestCode,
            intent,
            flags or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class AndroidReminderScheduler(
    private val repository: EventRepository,
    private val store: ReminderSettingsStore,
    private val alarms: AlarmBackend,
    private val clock: Clock,
    private val zoneProvider: suspend () -> ZoneId = { VIETNAM_ZONE }
) : ReminderScheduler {
    private val mutex = Mutex()

    override suspend fun rescheduleAll() {
        mutex.withLock {
            val settings = store.current()
            val zone = zoneProvider()
            val now = clock.instant().atZone(zone)
            val events = repository.all()
            val planned = ReminderPlanner.plan(events, settings, now, zone)
            settings.scheduledTokens.forEach { token ->
                try {
                    alarms.cancel(token)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // Continue cancelling and scheduling the rest.
                }
            }
            val newTokens = mutableSetOf<String>()
            val exact = alarms.canScheduleExact()
            val nowMillis = now.toInstant().toEpochMilli()
            for (reminder in planned) {
                if (reminder.triggerAtMillis <= nowMillis) continue
                try {
                    alarms.schedule(reminder, exact)
                    newTokens.add(reminder.token)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // Keep other reminders scheduled even if one fails.
                }
            }
            store.saveScheduledTokens(newTokens)
        }
    }
}
