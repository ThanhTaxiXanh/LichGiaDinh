package vn.lichgiadinh.calendar

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.lichgiadinh.calendar.events.Event
import vn.lichgiadinh.calendar.events.EventCalendar
import vn.lichgiadinh.calendar.events.EventRepeat
import vn.lichgiadinh.engine.LunarDate
import vn.lichgiadinh.engine.VietnameseCalendar

class EventCalendarPageTest {
    @Test
    fun calendarMonthAndTodayReflectPersonalEvents() {
        val eventDate = VietnameseCalendar.lunarToSolar(LunarDate(2025, 8, 15, false))
        val event = Event(
            id = 5L,
            title = "Giỗ ông",
            calendar = EventCalendar.LUNAR,
            year = 2025,
            month = 8,
            day = 15,
            repeat = EventRepeat.YEARLY
        )
        val page = CalendarPage(
            today = LocalDate.of(2025, 9, 1),
            selected = eventDate,
            holidays = bundledHolidays,
            events = listOf(event)
        )
        assertTrue(page.details.eventTitles.contains("Giỗ ông"))
        assertTrue(page.details.labels.contains("Giỗ ông"))
        val gridDay = page.weeks.flatten().filterNotNull().first { it.solar == eventDate }
        assertTrue(gridDay.eventOccurrences.isNotEmpty())
        assertEquals("Giỗ ông", page.upcomingEvents.first().event.title)
        assertEquals(eventDate, page.upcomingEvents.first().date)
    }

    @Test
    fun todaySectionIncludesOnlyFuturePersonalEvents() {
        val today = LocalDate.of(2026, 1, 1)
        val past = Event(
            title = "Đã qua",
            calendar = EventCalendar.SOLAR,
            year = 2025,
            month = 12,
            day = 20
        )
        val future = Event(
            title = "Sinh nhật",
            calendar = EventCalendar.SOLAR,
            year = 2026,
            month = 1,
            day = 10,
            repeat = EventRepeat.YEARLY
        )
        val page = CalendarPage(today, today, bundledHolidays, events = listOf(past, future))
        assertEquals(listOf("Sinh nhật"), page.upcomingEvents.map { it.event.title })
        assertEquals(LocalDate.of(2026, 1, 10), page.upcomingEvents.first().date)
    }
}
