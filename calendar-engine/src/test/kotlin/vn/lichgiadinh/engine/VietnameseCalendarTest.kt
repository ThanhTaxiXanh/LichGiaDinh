package vn.lichgiadinh.engine

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class VietnameseCalendarTest {
    private val calendar = VietnameseCalendar

    @Test fun independentVietnameseDates() {
        val rows = checkNotNull(javaClass.getResourceAsStream("/vietnam.csv"))
            .bufferedReader().use { it.readLines().drop(1) }
        assertEquals(22, rows.size)
        rows.forEach { row ->
            val (iso, y, m, d, leap) = row.split(',')
            val expected = LunarDate(y.toInt(), m.toInt(), d.toInt(), leap.toBooleanStrict())
            val solar = LocalDate.parse(iso)
            assertEquals(row, expected, calendar.solarToLunar(solar))
            assertEquals(row, solar, calendar.lunarToSolar(expected))
        }
    }

    @Test fun allSolarDaysRoundTrip() {
        var day = LocalDate.of(1900, 1, 1)
        while (day.year <= 2100) {
            val lunar = calendar.solarToLunar(day)
            assertEquals(day, calendar.lunarToSolar(lunar))
            day = day.plusDays(1)
        }
    }

    @Test fun allLunarDaysRoundTripWithoutGaps() {
        var next: LocalDate? = null
        for (year in 1899..2100) {
            val months = calendar.lunarYear(year)
            assertTrue(months.size in 12..13)
            assertEquals((1..12).toList(), months.filterNot { it.leap }.map { it.month })
            months.forEachIndexed { index, month ->
                if (next != null) assertEquals(next, month.start)
                if (month.leap) assertEquals(months[index - 1].month, month.month)
                assertTrue(month.length in 29..30)
                for (d in 1..month.length) {
                    val solar = month.start.plusDays(d - 1L)
                    if (solar.year !in 1900..2100) continue
                    val lunar = LunarDate(year, month.month, d, month.leap)
                    assertEquals(lunar, calendar.solarToLunar(calendar.lunarToSolar(lunar)))
                }
                next = month.start.plusDays(month.length.toLong())
            }
        }
    }

    @Test fun monthIdentityAndLengths() {
        assertNull(calendar.leapMonth(2024))
        assertEquals(2, calendar.leapMonth(2023))
        assertEquals(6, calendar.leapMonth(2025))
        assertEquals(30, calendar.lunarMonth(2025, 6).length)
        assertEquals(29, calendar.lunarMonth(2025, 6, true).length)
        listOf(LunarDate(2025, 6, 30, true), LunarDate(2024, 6, 1, true),
            LunarDate(2023, 2, 0), LunarDate(2023, 13, 1)).forEach {
            assertThrows(IllegalArgumentException::class.java) { calendar.lunarToSolar(it) }
        }
    }

    @Test fun canChiAtTet() {
        val tet = LocalDate.of(2024, 2, 10)
        assertEquals("Giáp Thìn", CanChi.day(tet))
        assertEquals("Bính Dần", CanChi.month(calendar.solarToLunar(tet)))
        assertEquals("Giáp Thìn", CanChi.year(2024))
        assertEquals("Quý Mão", CanChi.year(calendar.solarToLunar(tet.minusDays(1)).year))
        assertEquals("Ất Mùi", CanChi.day(LocalDate.of(2025, 7, 25)))
    }
}
