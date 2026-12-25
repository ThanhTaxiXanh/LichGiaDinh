package vn.lichgiadinh.calendar

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class AlmanacTest {
    private val tet = LocalDate.of(2025, 1, 29)

    @Test fun countdownMergesOverlappingLabelsAndRollsOverAtMidnight() {
        val eve = tet.minusDays(1)
        val late = Almanac(eve, eve.atTime(23, 59), bundledHolidays)
        val midnight = Almanac(tet, tet.atStartOfDay(), bundledHolidays)
        assertEquals(tet, late.scheduleDate)
        assertEquals(late.current, midnight.current)
        assertEquals(1, late.occasions.first().daysAway)
        assertEquals(0, midnight.occasions.first().daysAway)
        assertEquals(listOf("Mùng 1", "Tết Nguyên đán"), midnight.occasions.first().day.labels)
        assertEquals(14, midnight.occasions.last().daysAway)
        assertEquals(tet, selectionAfterMidnight(eve, eve, tet))
        val browsing = eve.minusDays(10)
        assertEquals(browsing, selectionAfterMidnight(browsing, eve, tet))
    }

    @Test fun browsingUsesSelectedDateAndNoLiveHighlight() {
        val day = LocalDate.of(2025, 7, 24)
        val info = Almanac(day, tet.atTime(23, 15), bundledHolidays)
        assertNull(info.current)
        assertNull(info.next)
        assertEquals(day, info.scheduleDate)
        val events = info.occasions
        assertEquals(3, events.size)
        assertTrue(events.first().day.lunar.leap)
        assertEquals(1, events.first().daysAway)
        assertEquals(15, events[1].daysAway)
        assertEquals("Quốc khánh", events.last().title)
        assertEquals(events.size, events.distinctBy { it.date }.size)
    }

    @Test fun yearBoundaryAndLastSupportedDate() {
        val day = LocalDate.of(2024, 12, 31)
        val info = Almanac(day, day.atTime(12, 0), bundledHolidays)
        val newYear = info.occasions.single { "Tết Dương lịch" in it.day.occasions }
        assertEquals(1, newYear.daysAway)
        assertTrue(Almanac(lastDay, lastDay.atTime(23, 0), bundledHolidays).occasions.all { it.day.solar == lastDay })
    }

    @Test fun liveTermAndHourChangeOnTheSameDay() {
        val day = LocalDate.of(2025, 3, 20)
        val morning = Almanac(day, day.atTime(9, 0), bundledHolidays)
        val evening = Almanac(day, day.atTime(19, 0), bundledHolidays)
        assertEquals("Kinh trập", morning.term)
        assertEquals("Xuân phân", evening.term)
        assertNotNull(morning.transition)
        assertEquals("Tỵ", morning.current?.branch)
        assertEquals("Tuất", evening.current?.branch)
    }
}
