package vn.lichgiadinh.calendar

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class CalendarPageTest {
    @Test fun fullWeeksUseMondayFirstAndContainEveryDateOnce() {
        val day = LocalDate.of(2024, 9, 2)
        val page = CalendarPage(day, day, bundledHolidays)
        assertEquals(6, page.weeks.size)
        assertTrue(page.weeks.all { it.size == 7 })
        assertNull(page.weeks.first()[5])
        assertEquals(1, page.weeks.first().last()?.solar?.dayOfMonth)
        assertEquals((1..30).toList(), page.weeks.flatten().filterNotNull().map { it.solar.dayOfMonth })
        assertEquals(listOf("Quốc khánh"), page.details.occasions)
    }

    @Test fun leapMonthsDoNotRepeatHolidays() {
        val date = LocalDate.of(2025, 7, 25)
        val holidays = listOf(Holiday("example", true, 6, 1, "Lễ tháng sáu"))
        val leap = DayDetails(date, holidays)
        assertEquals(listOf("Mùng 1"), leap.labels)
        assertTrue(leap.lunarTitle.contains("nhuận"))
        assertEquals(listOf("Mùng 1", "Lễ tháng sáu"), DayDetails(date.minusDays(30), holidays).labels)
        assertEquals("Ngày rằm", DayDetails(date.plusDays(14), holidays).moon)
        assertTrue(DayDetails(LocalDate.of(2024, 2, 10), bundledHolidays).occasions.contains("Tết Nguyên đán"))
    }

    @Test fun navigationClampsToValidDates() {
        assertEquals(LocalDate.of(2024, 2, 29), LocalDate.of(2024, 1, 31).shiftMonth(1))
        assertEquals(LocalDate.of(2025, 2, 28), LocalDate.of(2025, 3, 31).shiftMonth(-1))
        assertNull(CalendarPage(firstDay, firstDay, emptyList()).previousMonth)
        assertNull(CalendarPage(lastDay, lastDay, emptyList()).nextMonth)
    }
}
