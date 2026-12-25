package vn.lichgiadinh.engine

import java.time.LocalDate
import java.time.LocalDateTime

/** All times are Vietnamese civil time (UTC+7). Transitions are approximate. */
data class TermChange(val before: String, val after: String, val time: LocalDateTime)

object SolarTerms {
    private val names = listOf(
        "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng",
        "Hạ chí", "Tiểu thử", "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
        "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
        "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập"
    )

    private fun index(day: LocalDate, minute: Int) = (Astronomy.solarLongitude(day, minute) / 15).toInt()

    fun at(time: LocalDateTime) = names[index(time.toLocalDate(), time.hour * 60 + time.minute)]

    // Locate the first whole minute of a new term. Compare indices, not angles,
    // since the apparent longitude wraps from 360° back to 0° at the equinox.
    fun changeOn(day: LocalDate): TermChange? {
        val previous = index(day.minusDays(1), 1439)
        val last = index(day, 1439)
        if (previous == last) return null
        var low = 0
        var high = 1439
        while (low < high) {
            val mid = (low + high) / 2
            if (index(day, mid) == previous) low = mid + 1 else high = mid
        }
        return TermChange(names[previous], names[last], day.atStartOfDay().plusMinutes(low.toLong()))
    }
}
