package vn.lichgiadinh.calendar

import java.time.LocalDate
import java.time.YearMonth
import vn.lichgiadinh.calendar.events.Event
import vn.lichgiadinh.calendar.events.EventEngine
import vn.lichgiadinh.calendar.events.EventOccurrence
import vn.lichgiadinh.calendar.settings.LunarMonthStyle
import vn.lichgiadinh.calendar.settings.WeekStart
import vn.lichgiadinh.calendar.settings.lunarMonthName
import vn.lichgiadinh.engine.CanChi
import vn.lichgiadinh.engine.VietnameseCalendar

internal val firstDay = LocalDate.of(1900, 1, 1)
internal val lastDay = LocalDate.of(2100, 12, 31)
internal fun LocalDate.inRange() = coerceIn(firstDay, lastDay)
internal fun LocalDate.shiftMonth(delta: Long) = plusMonths(delta).inRange()

internal fun Holiday.matches(solar: LocalDate, moon: vn.lichgiadinh.engine.LunarDate) =
    if (lunar) !moon.leap && moon.month == month && moon.day == day
    else solar.monthValue == month && solar.dayOfMonth == day

internal class DayDetails(
    val solar: LocalDate,
    holidays: List<Holiday>,
    events: List<Event> = emptyList(),
    lunarMonthStyle: LunarMonthStyle = LunarMonthStyle.NUMBER
) {
    val lunar = VietnameseCalendar.solarToLunar(solar)
    val lunarMonth = VietnameseCalendar.lunarMonth(lunar.year, lunar.month, lunar.leap)
    val weekday = listOf("Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ nhật")[solar.dayOfWeek.value - 1]
    val monthTitle = "Tháng ${solar.monthValue} năm ${solar.year}"
    val solarTitle = "$weekday, ${solar.dayOfMonth}/${solar.monthValue}/${solar.year}"
    val lunarTitle = "Ngày ${lunar.day} tháng ${lunarMonthName(lunar.month, lunarMonthStyle)}" +
        "${if (lunar.leap) " nhuận" else ""} năm ${lunar.year}"
    val canChi = listOf("Ngày" to CanChi.day(solar), "Tháng" to CanChi.month(lunar), "Năm" to CanChi.year(lunar.year))
    val moon = when (lunar.day) {
        1 -> "Mùng 1"
        15 -> "Ngày rằm"
        else -> null
    }
    val occasions = holidays.filter { it.matches(solar, lunar) }.map { it.title }
    val eventOccurrences = events.mapNotNull { EventEngine.occurrenceOn(it, solar) }
    val eventTitles = eventOccurrences.map { it.event.title }
    val labels = listOfNotNull(moon) + occasions + eventTitles
    val description = (listOf(solarTitle, "Âm lịch: $lunarTitle") + labels).joinToString(", ")
}

internal class CalendarPage(
    val today: LocalDate,
    val selected: LocalDate,
    holidays: List<Holiday>,
    clockTime: java.time.LocalTime = java.time.LocalTime.NOON,
    events: List<Event> = emptyList(),
    val weekStart: WeekStart = WeekStart.MONDAY,
    lunarMonthStyle: LunarMonthStyle = LunarMonthStyle.NUMBER
) {
    val almanac = Almanac(selected, today.atTime(clockTime), holidays)
    val month = YearMonth.from(selected)
    private val offset = if (weekStart == WeekStart.MONDAY) {
        month.atDay(1).dayOfWeek.value - 1
    } else {
        month.atDay(1).dayOfWeek.value % 7
    }
    val weekdayLabels = if (weekStart == WeekStart.MONDAY) {
        listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    } else {
        listOf("CN", "T2", "T3", "T4", "T5", "T6", "T7")
    }
    val sundayIndex = if (weekStart == WeekStart.MONDAY) 6 else 0
    private val days = List(month.lengthOfMonth()) {
        DayDetails(month.atDay(it + 1), holidays, events, lunarMonthStyle)
    }
    val details = days[selected.dayOfMonth - 1]
    val upcomingEvents: List<EventOccurrence> = EventEngine.upcomingEvents(events, selected, 3)
    val weeks = List((offset + days.size + 6) / 7) { row ->
        List(7) { column -> days.getOrNull(7 * row + column - offset) }
    }
    val previousMonth = selected.shiftMonth(-1).takeIf { YearMonth.from(it) != month }
    val nextMonth = selected.shiftMonth(1).takeIf { YearMonth.from(it) != month }
}
