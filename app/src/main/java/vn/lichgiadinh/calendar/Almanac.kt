package vn.lichgiadinh.calendar

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import vn.lichgiadinh.engine.AuspiciousHours
import vn.lichgiadinh.engine.ChineseHour
import vn.lichgiadinh.engine.SolarTerms
import vn.lichgiadinh.engine.VietnameseCalendar

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ROOT)

internal val ChineseHour.range: String
    get() = "${start.format(timeFormat)}–${end.format(timeFormat)}"
internal val ChineseHour.status: String
    get() = if (auspicious) "Hoàng đạo" else "Hắc đạo"

internal class Almanac(val date: LocalDate, val now: LocalDateTime, holidays: List<Holiday>) {
    val live = date == now.toLocalDate()
    val scheduleDate = if (live) AuspiciousHours.traditionalDay(now) else date
    val hours = AuspiciousHours.forDate(scheduleDate)
    val current = if (live) AuspiciousHours.currentHour(now) else null
    val clock = now.format(timeFormat)
    val next = if (live) AuspiciousHours.nextAuspicious(now) else null
    val nextLabel = next?.let {
        val suffix = if (it.start.toLocalDate() > date) " ngày mai" else ""
        "${it.branch} lúc ${it.start.format(timeFormat)}$suffix"
    }
    val scheduleNote = if (scheduleDate == date) {
        "Giờ Tý bắt đầu từ 23:00 hôm trước."
    } else {
        "Từ 23:00, giờ Tý theo bảng ngày ${scheduleDate.format(dateFormat)}."
    }
    val relations = AuspiciousHours.relations(date)
    val term = SolarTerms.at(if (live) now else date.atStartOfDay())
    val transition = SolarTerms.changeOn(date)?.let {
        "${it.before} sang ${it.after} khoảng ${it.time.format(timeFormat)}"
    }
    val occasions = upcoming(date, holidays)
}

internal class Occasion(val day: DayDetails, val daysAway: Int) {
    val title = day.labels.joinToString(" · ")
    val countdown = if (daysAway == 0) "Trong ngày" else "Còn $daysAway ngày"
    val date = day.solar.format(dateFormat)
}

// Include the nearest holiday, first day and full moon even if a holiday is months away.
// Group overlapping labels, e.g. the first lunar day and Tết, on one row.
private fun upcoming(start: LocalDate, holidays: List<Holiday>): List<Occasion> {
    val result = mutableListOf<Occasion>()
    var foundFirst = false
    var foundFull = false
    var foundHoliday = holidays.isEmpty()
    val limit = minOf(385L, ChronoUnit.DAYS.between(start, lastDay)).toInt()
    for (offset in 0..limit) {
        val day = start.plusDays(offset.toLong())
        val lunar = VietnameseCalendar.solarToLunar(day)
        val first = !foundFirst && lunar.day == 1
        val full = !foundFull && lunar.day == 15
        val holiday = !foundHoliday && holidays.any { it.matches(day, lunar) }
        if (first || full || holiday) {
            result.add(Occasion(DayDetails(day, holidays), offset))
            foundFirst = foundFirst || first
            foundFull = foundFull || full
            foundHoliday = foundHoliday || holiday
            if (foundFirst && foundFull && foundHoliday) break
        }
    }
    return result
}


internal fun selectionAfterMidnight(selected: LocalDate, yesterday: LocalDate, today: LocalDate) =
    if (selected == yesterday) today else selected
