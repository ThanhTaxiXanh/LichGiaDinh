package vn.lichgiadinh.calendar.notifications

import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import vn.lichgiadinh.calendar.events.EVENT_FIRST_DAY
import vn.lichgiadinh.calendar.events.EVENT_LAST_DAY
import vn.lichgiadinh.calendar.events.Event
import vn.lichgiadinh.calendar.events.EventEngine
import vn.lichgiadinh.calendar.events.EventRepeat
import vn.lichgiadinh.calendar.events.formatEventDate
import vn.lichgiadinh.engine.LunarDate
import vn.lichgiadinh.engine.VietnameseCalendar

val VIETNAM_ZONE: ZoneId = ZoneId.of("Asia/Ho_Chi_Minh")

data class ReminderSettings(
    val timeMinutes: Int = 8 * 60,
    val remindFirstDay: Boolean = false,
    val remindFullMoon: Boolean = false,
    val remindNewYearEve: Boolean = false,
    val scheduledTokens: Set<String> = emptySet()
) {
    val hour: Int get() = timeMinutes / 60
    val minute: Int get() = timeMinutes % 60
}

fun formatReminderTime(timeMinutes: Int): String =
    String.format(Locale.ROOT, "%02d:%02d", timeMinutes / 60, timeMinutes % 60)

data class PlannedReminder(
    val token: String,
    val triggerAtMillis: Long,
    val title: String,
    val text: String,
    val requestCode: Int,
    val notificationId: Int
)

interface ReminderScheduler {
    suspend fun rescheduleAll()

    companion object {
        val NoOp: ReminderScheduler = object : ReminderScheduler {
            override suspend fun rescheduleAll() = Unit
        }
    }
}

object ReminderPlanner {
    const val TOKEN_FIRST_DAY = "occasion:first_day"
    const val TOKEN_FULL_MOON = "occasion:full_moon"
    const val TOKEN_NEW_YEAR_EVE = "occasion:new_year_eve"
    private const val REQUEST_FIRST_DAY = -1
    private const val REQUEST_FULL_MOON = -2
    private const val REQUEST_NEW_YEAR_EVE = -3
    private const val NOTIFICATION_FIRST_DAY = 2001
    private const val NOTIFICATION_FULL_MOON = 2002
    private const val NOTIFICATION_NEW_YEAR_EVE = 2003

    enum class Occasion { FIRST_DAY, FULL_MOON, NEW_YEAR_EVE }

    fun eventRequestCode(id: Long): Int = 1000 + (id % 1_000_000_000L).toInt()

    fun eventNotificationId(id: Long): Int = 1000 + (id % 1_000_000_000L).toInt()

    fun requestCodeForToken(token: String): Int = when {
        token == TOKEN_FIRST_DAY -> REQUEST_FIRST_DAY
        token == TOKEN_FULL_MOON -> REQUEST_FULL_MOON
        token == TOKEN_NEW_YEAR_EVE -> REQUEST_NEW_YEAR_EVE
        token.startsWith("event:") ->
            token.removePrefix("event:").toLongOrNull()?.let(::eventRequestCode) ?: token.hashCode()
        else -> token.hashCode()
    }

    fun plan(
        events: List<Event>,
        settings: ReminderSettings,
        now: ZonedDateTime,
        zone: ZoneId = VIETNAM_ZONE
    ): List<PlannedReminder> {
        val current = now.withZoneSameInstant(zone)
        val planned = mutableListOf<PlannedReminder>()
        events.forEach { event ->
            nextEventReminder(event, settings, current, zone)?.let(planned::add)
        }
        if (settings.remindFirstDay) {
            nextOccasionReminder(Occasion.FIRST_DAY, settings, current, zone)?.let(planned::add)
        }
        if (settings.remindFullMoon) {
            nextOccasionReminder(Occasion.FULL_MOON, settings, current, zone)?.let(planned::add)
        }
        if (settings.remindNewYearEve) {
            nextOccasionReminder(Occasion.NEW_YEAR_EVE, settings, current, zone)?.let(planned::add)
        }
        return planned.sortedWith(compareBy({ it.triggerAtMillis }, { it.token }))
            .distinctBy { it.token }
    }

    private fun nextEventReminder(
        event: Event,
        settings: ReminderSettings,
        now: ZonedDateTime,
        zone: ZoneId
    ): PlannedReminder? {
        val daysBefore = event.reminderDaysBefore ?: return null
        var from = now.toLocalDate()
        repeat(64) {
            val occurrence = EventEngine.nextOccurrence(event, from) ?: return null
            val triggerDate = occurrence.date.minusDays(daysBefore.toLong())
            val trigger = triggerDate.atTime(settings.hour, settings.minute).atZone(zone)
            if (trigger.isAfter(now)) {
                val whenText = when (daysBefore) {
                    0 -> "Hôm nay"
                    1 -> "Ngày mai"
                    else -> "Còn $daysBefore ngày"
                }
                val text = buildString {
                    append(whenText)
                    append(" (")
                    append(formatEventDate(occurrence.date))
                    append(")")
                    if (event.note.isNotBlank()) {
                        append(" · ")
                        append(event.note)
                    }
                }
                return PlannedReminder(
                    token = "event:${event.id}",
                    triggerAtMillis = trigger.toInstant().toEpochMilli(),
                    title = "Nhắc sự kiện: ${event.title}",
                    text = text,
                    requestCode = eventRequestCode(event.id),
                    notificationId = eventNotificationId(event.id)
                )
            }
            if (event.repeat == EventRepeat.NONE) return null
            val nextFrom = maxOf(from.plusDays(1), occurrence.date.plusDays(1))
            if (nextFrom > EVENT_LAST_DAY) return null
            from = nextFrom
        }
        return null
    }

    private fun nextOccasionReminder(
        occasion: Occasion,
        settings: ReminderSettings,
        now: ZonedDateTime,
        zone: ZoneId
    ): PlannedReminder? {
        val start = maxOf(now.toLocalDate(), EVENT_FIRST_DAY)
        val end = minOf(EVENT_LAST_DAY, start.plusDays(400))
        var date = start
        while (date <= end) {
            val lunar = runCatching { VietnameseCalendar.solarToLunar(date) }.getOrNull()
            if (lunar != null && matches(occasion, date, lunar)) {
                val trigger = date.atTime(settings.hour, settings.minute).atZone(zone)
                if (trigger.isAfter(now)) {
                    return occasionReminder(occasion, date, lunar, trigger.toInstant().toEpochMilli())
                }
            }
            date = date.plusDays(1)
        }
        return null
    }

    private fun matches(occasion: Occasion, date: java.time.LocalDate, lunar: LunarDate): Boolean =
        when (occasion) {
            Occasion.FIRST_DAY -> lunar.day == 1
            Occasion.FULL_MOON -> lunar.day == 15
            Occasion.NEW_YEAR_EVE -> isLastDayOfLunarYear(date, lunar)
        }

    private fun isLastDayOfLunarYear(date: java.time.LocalDate, lunar: LunarDate): Boolean {
        val lastMonth = runCatching { VietnameseCalendar.lunarYear(lunar.year).maxByOrNull { it.start } }
            .getOrNull() ?: return false
        return lastMonth.month == lunar.month &&
            lastMonth.leap == lunar.leap &&
            lastMonth.start.plusDays(lastMonth.length - 1L) == date
    }

    private fun occasionReminder(
        occasion: Occasion,
        date: java.time.LocalDate,
        lunar: LunarDate,
        triggerAtMillis: Long
    ): PlannedReminder {
        val dateLabel = formatEventDate(date)
        val monthLabel = "${lunar.month}${if (lunar.leap) " nhuận" else ""}"
        return when (occasion) {
            Occasion.FIRST_DAY -> PlannedReminder(
                token = TOKEN_FIRST_DAY,
                triggerAtMillis = triggerAtMillis,
                title = "Hôm nay là mùng 1",
                text = "Mùng 1 tháng $monthLabel âm lịch · $dateLabel",
                requestCode = REQUEST_FIRST_DAY,
                notificationId = NOTIFICATION_FIRST_DAY
            )
            Occasion.FULL_MOON -> PlannedReminder(
                token = TOKEN_FULL_MOON,
                triggerAtMillis = triggerAtMillis,
                title = "Hôm nay là ngày rằm",
                text = "Ngày rằm tháng $monthLabel âm lịch · $dateLabel",
                requestCode = REQUEST_FULL_MOON,
                notificationId = NOTIFICATION_FULL_MOON
            )
            Occasion.NEW_YEAR_EVE -> PlannedReminder(
                token = TOKEN_NEW_YEAR_EVE,
                triggerAtMillis = triggerAtMillis,
                title = "Hôm nay là giao thừa",
                text = "Ngày cuối cùng của năm âm lịch · $dateLabel",
                requestCode = REQUEST_NEW_YEAR_EVE,
                notificationId = NOTIFICATION_NEW_YEAR_EVE
            )
        }
    }
}
