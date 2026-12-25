package vn.lichgiadinh.engine

import java.time.LocalDate
import java.time.LocalDateTime

/** The Tý slot belongs to the traditional day starting at 23:00 the previous evening. */
data class ChineseHour(val branch: String, val start: LocalDateTime, val auspicious: Boolean) {
    val end: LocalDateTime get() = start.plusHours(2)
    operator fun contains(time: LocalDateTime) = time >= start && time < end
}

data class DayRelations(val compatible: List<String>, val conflicting: String)

object AuspiciousHours {
    // Tý/Ngọ through Tỵ/Hợi. Indices count from Tý = 0.
    private val goodHours = listOf(
        setOf(0, 1, 3, 6, 8, 9),
        setOf(2, 3, 5, 8, 10, 11),
        setOf(0, 1, 4, 5, 7, 10),
        setOf(0, 2, 3, 6, 7, 9),
        setOf(2, 4, 5, 8, 9, 11),
        setOf(1, 4, 6, 7, 10, 11)
    )

    fun forDate(date: LocalDate): List<ChineseHour> {
        val good = goodHours[CanChi.dayBranchIndex(date) % 6]
        return CanChi.branches.mapIndexed { index, name ->
            ChineseHour(name, date.atStartOfDay().plusHours(2L * index - 1), index in good)
        }
    }

    fun traditionalDay(time: LocalDateTime): LocalDate = time.plusHours(1).toLocalDate()

    fun currentHour(time: LocalDateTime) = forDate(traditionalDay(time)).first { time in it }

    fun nextAuspicious(time: LocalDateTime): ChineseHour {
        val day = traditionalDay(time)
        return forDate(day).firstOrNull { it.auspicious && it.start > time }
            ?: forDate(day.plusDays(1)).first { it.auspicious }
    }

    fun relations(date: LocalDate): DayRelations {
        val day = CanChi.dayBranchIndex(date)
        fun relative(delta: Int) = CanChi.branches[(day + delta) % 12]
        return DayRelations(listOf(relative(4), relative(8)), relative(6))
    }
}
