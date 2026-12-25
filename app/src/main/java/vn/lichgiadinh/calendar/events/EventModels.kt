package vn.lichgiadinh.calendar.events

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import vn.lichgiadinh.engine.LunarDate
import vn.lichgiadinh.engine.VietnameseCalendar

val EVENT_FIRST_DAY: LocalDate = LocalDate.of(1900, 1, 1)
val EVENT_LAST_DAY: LocalDate = LocalDate.of(2100, 12, 31)

private val eventDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ROOT)

internal fun formatEventDate(date: LocalDate): String = date.format(eventDateFormatter)

internal fun formatLunarDate(lunar: LunarDate): String =
    "Ngày ${lunar.day} tháng ${lunar.month}${if (lunar.leap) " nhuận" else ""} năm ${lunar.year}"

enum class EventCalendar(val label: String) {
    SOLAR("Dương lịch"),
    LUNAR("Âm lịch")
}

enum class EventRepeat(val label: String) {
    NONE("Không lặp"),
    DAILY("Hằng ngày"),
    WEEKLY("Hằng tuần"),
    MONTHLY("Hằng tháng"),
    YEARLY("Hằng năm")
}

enum class EventAdjustment {
    SOLAR_SHORT_MONTH,
    LUNAR_SHORT_MONTH,
    LUNAR_NO_LEAP_MONTH
}

fun EventAdjustment.message(): String = when (this) {
    EventAdjustment.SOLAR_SHORT_MONTH -> "Tháng không đủ ngày: tính vào ngày cuối tháng."
    EventAdjustment.LUNAR_SHORT_MONTH -> "Tháng âm thiếu ngày: tính vào ngày cuối tháng."
    EventAdjustment.LUNAR_NO_LEAP_MONTH -> "Năm không có tháng nhuận này: tính vào tháng thường cùng số."
}

fun adjustmentMessage(adjustments: List<EventAdjustment>): String? =
    adjustments.distinct().joinToString(" ") { it.message() }.ifBlank { null }

data class Event(
    val id: Long = 0L,
    val title: String,
    val note: String = "",
    val calendar: EventCalendar = EventCalendar.SOLAR,
    val year: Int,
    val month: Int,
    val day: Int,
    val leap: Boolean = false,
    val repeat: EventRepeat = EventRepeat.NONE,
    val reminderDaysBefore: Int? = null
)

enum class ReminderChoice(val label: String) {
    NONE("Không nhắc"),
    ON_DAY("Đúng ngày"),
    ONE_DAY("Trước 1 ngày"),
    TWO_DAYS("Trước 2 ngày"),
    THREE_DAYS("Trước 3 ngày"),
    CUSTOM("Tùy chỉnh")
}

data class EventFormInput(
    val id: Long = 0L,
    val title: String,
    val note: String,
    val calendar: EventCalendar,
    val year: String,
    val month: String,
    val day: String,
    val leap: Boolean,
    val repeat: EventRepeat,
    val reminderChoice: ReminderChoice = ReminderChoice.NONE,
    val customReminderDays: String = "7"
)

data class EventValidation(
    val event: Event? = null,
    val titleError: String? = null,
    val dateError: String? = null,
    val reminderError: String? = null
) {
    val valid: Boolean get() = event != null
}

data class EventOccurrence(
    val event: Event,
    val date: LocalDate,
    val adjustments: List<EventAdjustment> = emptyList()
)

object EventEngine {
    fun baseSolarDate(event: Event): LocalDate? {
        val date = when (event.calendar) {
            EventCalendar.SOLAR -> runCatching { LocalDate.of(event.year, event.month, event.day) }.getOrNull()
            EventCalendar.LUNAR -> runCatching {
                VietnameseCalendar.lunarToSolar(LunarDate(event.year, event.month, event.day, event.leap))
            }.getOrNull()
        }
        return date?.takeIf { it in EVENT_FIRST_DAY..EVENT_LAST_DAY }
    }

    fun validateForm(input: EventFormInput): EventValidation {
        val title = input.title.trim()
        val titleError = if (title.isEmpty()) "Nhập tên sự kiện." else null
        val dateError = validateDate(
            input.calendar,
            input.year.trim().toIntOrNull(),
            input.month.trim().toIntOrNull(),
            input.day.trim().toIntOrNull(),
            input.leap
        )
        val reminder = validateReminder(input.reminderChoice, input.customReminderDays)
        val reminderError = reminder.second
        if (titleError != null || dateError != null || reminderError != null) {
            return EventValidation(
                titleError = titleError,
                dateError = dateError,
                reminderError = reminderError
            )
        }
        val event = Event(
            id = input.id,
            title = title,
            note = input.note.trim(),
            calendar = input.calendar,
            year = input.year.trim().toInt(),
            month = input.month.trim().toInt(),
            day = input.day.trim().toInt(),
            leap = input.calendar == EventCalendar.LUNAR && input.leap,
            repeat = input.repeat,
            reminderDaysBefore = reminder.first
        )
        return EventValidation(event = event)
    }

    private fun validateReminder(choice: ReminderChoice, custom: String): Pair<Int?, String?> =
        when (choice) {
            ReminderChoice.NONE -> null to null
            ReminderChoice.ON_DAY -> 0 to null
            ReminderChoice.ONE_DAY -> 1 to null
            ReminderChoice.TWO_DAYS -> 2 to null
            ReminderChoice.THREE_DAYS -> 3 to null
            ReminderChoice.CUSTOM -> {
                val days = custom.trim().toIntOrNull()
                if (days == null || days !in 1..30) null to "Nhập số ngày từ 1 đến 30."
                else days to null
            }
        }

    private fun validateDate(
        calendar: EventCalendar,
        year: Int?,
        month: Int?,
        day: Int?,
        leap: Boolean
    ): String? {
        if (year == null || month == null || day == null) return "Nhập ngày, tháng, năm bằng số."
        if (year !in 1900..2100) return "Năm phải trong khoảng 1900–2100."
        if (month !in 1..12 || day !in 1..31) return "Ngày hoặc tháng không hợp lệ."
        return when (calendar) {
            EventCalendar.SOLAR -> {
                val max = YearMonth.of(year, month).lengthOfMonth()
                if (day > max) {
                    "Ngày $day không tồn tại trong tháng $month/$year."
                } else if (LocalDate.of(year, month, day) !in EVENT_FIRST_DAY..EVENT_LAST_DAY) {
                    "Ngày nằm ngoài phạm vi lịch 1900–2100."
                } else {
                    null
                }
            }
            EventCalendar.LUNAR -> {
                val leapMonth = runCatching { VietnameseCalendar.leapMonth(year) }.getOrNull()
                if (leap && leapMonth != month) {
                    "Năm âm $year không có tháng $month nhuận."
                } else {
                    val info = runCatching { VietnameseCalendar.lunarMonth(year, month, leap) }.getOrNull()
                    if (info == null) {
                        "Tháng âm $month không tồn tại trong năm $year."
                    } else if (day > info.length) {
                        "Tháng ${if (leap) "$month nhuận" else "$month"} năm $year chỉ có ${info.length} ngày."
                    } else {
                        val solar = runCatching {
                            VietnameseCalendar.lunarToSolar(LunarDate(year, month, day, leap))
                        }.getOrNull()
                        if (solar == null || solar !in EVENT_FIRST_DAY..EVENT_LAST_DAY) {
                            "Ngày âm nằm ngoài phạm vi lịch 1900–2100."
                        } else {
                            null
                        }
                    }
                }
            }
        }
    }

    fun occurrenceOn(event: Event, date: LocalDate): EventOccurrence? {
        if (date !in EVENT_FIRST_DAY..EVENT_LAST_DAY) return null
        val base = baseSolarDate(event) ?: return null
        return when (event.calendar) {
            EventCalendar.SOLAR -> solarOccurrence(event, base, date)
            EventCalendar.LUNAR -> when (event.repeat) {
                EventRepeat.NONE -> if (date == base) EventOccurrence(event, date) else null
                EventRepeat.DAILY -> fixedOffsetOccurrence(event, base, date, 1L)
                EventRepeat.WEEKLY -> fixedOffsetOccurrence(event, base, date, 7L)
                EventRepeat.MONTHLY -> lunarMonthlyOccurrence(event, base, date)
                EventRepeat.YEARLY -> lunarYearlyOccurrence(event, base, date)
            }
        }
    }

    private fun solarOccurrence(event: Event, base: LocalDate, date: LocalDate): EventOccurrence? {
        return when (event.repeat) {
            EventRepeat.NONE -> if (date == base) EventOccurrence(event, date) else null
            EventRepeat.DAILY -> fixedOffsetOccurrence(event, base, date, 1L)
            EventRepeat.WEEKLY -> fixedOffsetOccurrence(event, base, date, 7L)
            EventRepeat.MONTHLY -> {
                if (date < base) return null
                val expectedDay = minOf(base.dayOfMonth, date.lengthOfMonth())
                if (date.dayOfMonth != expectedDay) return null
                val adjustments = if (expectedDay != base.dayOfMonth) {
                    listOf(EventAdjustment.SOLAR_SHORT_MONTH)
                } else {
                    emptyList()
                }
                EventOccurrence(event, date, adjustments)
            }
            EventRepeat.YEARLY -> {
                if (date < base || date.monthValue != base.monthValue) return null
                val expectedDay = minOf(base.dayOfMonth, date.lengthOfMonth())
                if (date.dayOfMonth != expectedDay) return null
                val adjustments = if (expectedDay != base.dayOfMonth) {
                    listOf(EventAdjustment.SOLAR_SHORT_MONTH)
                } else {
                    emptyList()
                }
                EventOccurrence(event, date, adjustments)
            }
        }
    }

    private fun fixedOffsetOccurrence(
        event: Event,
        base: LocalDate,
        date: LocalDate,
        stepDays: Long
    ): EventOccurrence? {
        if (date < base) return null
        if (ChronoUnit.DAYS.between(base, date) % stepDays != 0L) return null
        return EventOccurrence(event, date)
    }

    private fun lunarMonthlyOccurrence(event: Event, base: LocalDate, date: LocalDate): EventOccurrence? {
        val lunar = runCatching { VietnameseCalendar.solarToLunar(date) }.getOrNull() ?: return null
        if (lunar.year < event.year) return null
        if (lunar.year == event.year) {
            val targetOrder = lunar.month * 2 + if (lunar.leap) 1 else 0
            val baseOrder = event.month * 2 + if (event.leap) 1 else 0
            if (targetOrder < baseOrder) return null
            if (targetOrder == baseOrder && date < base) return null
        }
        val info = runCatching {
            VietnameseCalendar.lunarMonth(lunar.year, lunar.month, lunar.leap)
        }.getOrNull() ?: return null
        val adjustedDay = minOf(event.day, info.length)
        if (lunar.day != adjustedDay) return null
        val adjustments = if (adjustedDay != event.day) {
            listOf(EventAdjustment.LUNAR_SHORT_MONTH)
        } else {
            emptyList()
        }
        return EventOccurrence(event, date, adjustments)
    }

    private fun lunarYearlyOccurrence(event: Event, base: LocalDate, date: LocalDate): EventOccurrence? {
        val lunar = runCatching { VietnameseCalendar.solarToLunar(date) }.getOrNull() ?: return null
        if (lunar.year < event.year) return null
        if (lunar.year == event.year && date != base) return null
        val leapMonth = runCatching { VietnameseCalendar.leapMonth(lunar.year) }.getOrNull()
        val useLeap = event.leap && leapMonth == event.month
        val info = runCatching {
            VietnameseCalendar.lunarMonth(lunar.year, event.month, useLeap)
        }.getOrNull() ?: return null
        val adjustments = mutableListOf<EventAdjustment>()
        if (event.leap && !useLeap) adjustments.add(EventAdjustment.LUNAR_NO_LEAP_MONTH)
        val adjustedDay = minOf(event.day, info.length)
        if (adjustedDay != event.day) adjustments.add(EventAdjustment.LUNAR_SHORT_MONTH)
        if (lunar.month != event.month || lunar.leap != useLeap || lunar.day != adjustedDay) return null
        return EventOccurrence(event, date, adjustments)
    }

    fun nextOccurrence(event: Event, from: LocalDate): EventOccurrence? {
        val base = baseSolarDate(event) ?: return null
        val start = maxOf(from, EVENT_FIRST_DAY)
        if (start > EVENT_LAST_DAY) return null
        if (event.repeat == EventRepeat.NONE) {
            return if (base >= start) EventOccurrence(event, base) else null
        }
        if (base >= start) {
            occurrenceOn(event, base)?.let { return it }
        }
        var day = start
        val limit = minOf(EVENT_LAST_DAY, start.plusDays(400))
        while (day <= limit) {
            occurrenceOn(event, day)?.let { return it }
            day = day.plusDays(1)
        }
        return null
    }

    fun upcomingEvents(events: List<Event>, from: LocalDate, limit: Int): List<EventOccurrence> =
        events.mapNotNull { event -> nextOccurrence(event, from) }
            .sortedWith(compareBy<EventOccurrence>({ it.date }, { it.event.id }))
            .take(limit)
}
