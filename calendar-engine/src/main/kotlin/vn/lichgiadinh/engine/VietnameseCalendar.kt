package vn.lichgiadinh.engine

import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap

data class LunarDate(val year: Int, val month: Int, val day: Int, val leap: Boolean = false)
data class LunarMonth(val year: Int, val month: Int, val leap: Boolean, val start: LocalDate, val length: Int)

object VietnameseCalendar {
    private val cycles = ConcurrentHashMap<Int, List<LunarMonth>>()
    private fun cycle(year: Int) = cycles.computeIfAbsent(year) { Astronomy.solsticeCycle(it) }

    fun lunarYear(year: Int): List<LunarMonth> {
        require(year in 1899..2101) { "Năm âm ngoài phạm vi" }
        return (cycle(year - 1) + cycle(year)).filter { it.year == year }
    }

    fun leapMonth(year: Int) = lunarYear(year).firstOrNull { it.leap }?.month

    fun lunarMonth(year: Int, month: Int, leap: Boolean = false): LunarMonth =
        requireNotNull(lunarYear(year).find { it.month == month && it.leap == leap }) {
            "Tháng âm không tồn tại"
        }

    fun solarToLunar(day: LocalDate): LunarDate {
        require(day.year in 1900..2100) { "Năm dương ngoài phạm vi" }
        val month = cycle(day.year).lastOrNull { it.start <= day }
            ?: cycle(day.year - 1).last { it.start <= day }
        val number = (day.toEpochDay() - month.start.toEpochDay()).toInt() + 1
        return LunarDate(month.year, month.month, number, month.leap)
    }

    fun lunarToSolar(date: LunarDate): LocalDate {
        val month = lunarMonth(date.year, date.month, date.leap)
        require(date.day in 1..month.length) { "Ngày âm không tồn tại" }
        val result = month.start.plusDays(date.day - 1L)
        require(result.year in 1900..2100) { "Năm dương ngoài phạm vi" }
        return result
    }
}

object CanChi {
    private val stems = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    internal val branches = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
    internal fun dayBranchIndex(date: LocalDate) = ((date.toEpochDay() + 2440589) % 12).toInt()
    private fun pair(stem: Int, branch: Int) = "${stems[stem % 10]} ${branches[branch % 12]}"

    fun year(lunarYear: Int) = pair(lunarYear + 6, lunarYear + 8)
    fun month(date: LunarDate) = pair(date.year * 12 + date.month + 3, date.month + 1)
    fun day(date: LocalDate): String {
        val julian = date.toEpochDay().toInt() + 2440588
        return pair(julian + 9, dayBranchIndex(date))
    }
}
