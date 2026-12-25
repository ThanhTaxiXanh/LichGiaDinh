package vn.lichgiadinh.calendar.widget

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.lichgiadinh.calendar.Holiday
import vn.lichgiadinh.calendar.bundledHolidays
import vn.lichgiadinh.calendar.events.Event
import vn.lichgiadinh.calendar.events.EventCalendar
import vn.lichgiadinh.calendar.events.EventRepeat
import vn.lichgiadinh.calendar.settings.LunarMonthStyle
import vn.lichgiadinh.engine.CanChi
import vn.lichgiadinh.engine.VietnameseCalendar

class WidgetEngineTest {
    private fun solarEvent(title: String, date: LocalDate, repeat: EventRepeat = EventRepeat.NONE) = Event(
        title = title,
        calendar = EventCalendar.SOLAR,
        year = date.year,
        month = date.monthValue,
        day = date.dayOfMonth,
        repeat = repeat
    )

    @Test
    fun snapshotShowsSolarLunarCanChiHolidayAndUpcomingEvents() {
        val today = LocalDate.of(2025, 1, 29)
        val events = listOf(
            solarEvent("Giỗ ông", today),
            solarEvent("Khám sức khỏe", LocalDate.of(2025, 2, 10)),
            solarEvent("Đóng tiền điện", LocalDate.of(2025, 3, 1)),
            solarEvent("Sinh nhật", LocalDate.of(2025, 4, 1)),
            solarEvent("Đã qua", LocalDate.of(2024, 12, 1))
        )
        val snapshot = CalendarWidgetEngine.build(today, bundledHolidays, events)
        assertEquals(today, snapshot.today)
        assertEquals("Thứ Tư", snapshot.weekday)
        assertEquals("29/01/2025", snapshot.solarDate)
        assertEquals("Ngày 1 tháng 1 năm Ất Tỵ", snapshot.lunarDate)
        assertEquals("1/1 Ất Tỵ", snapshot.lunarCompact)
        assertEquals(CanChi.day(today), snapshot.canChiDay)
        assertEquals("Ất Tỵ", snapshot.canChiYear)
        assertEquals(CanChi.month(VietnameseCalendar.solarToLunar(today)), snapshot.canChiMonth)
        assertTrue(snapshot.occasions.contains("Tết Nguyên đán"))
        assertTrue(snapshot.occasions.contains("Mùng 1"))
        assertEquals(
            listOf("Giỗ ông", "Khám sức khỏe", "Đóng tiền điện"),
            snapshot.upcomingEvents.map { it.title }
        )
        assertEquals(
            listOf("29/01/2025", "10/02/2025", "01/03/2025"),
            snapshot.upcomingEvents.map { it.dateLabel }
        )
        assertTrue(snapshot.fullCanChi.contains("Năm Ất Tỵ"))
    }

    @Test
    fun lunarMonthStyleAndLunarEventsAreApplied() {
        val today = LocalDate.of(2025, 2, 12)
        val lunarYearly = Event(
            title = "Giỗ bà",
            calendar = EventCalendar.LUNAR,
            year = 2020,
            month = 1,
            day = 15,
            repeat = EventRepeat.YEARLY
        )
        val snapshot = CalendarWidgetEngine.build(
            today = today,
            holidays = bundledHolidays,
            events = listOf(lunarYearly),
            lunarMonthStyle = LunarMonthStyle.TRADITIONAL
        )
        assertEquals("Ngày 15 tháng Giêng năm Ất Tỵ", snapshot.lunarDate)
        assertEquals("15/1 Ất Tỵ", snapshot.lunarCompact)
        assertTrue(snapshot.occasions.contains("Tết Nguyên tiêu"))
        assertTrue(snapshot.occasions.contains("Ngày rằm"))
        assertEquals(listOf("Giỗ bà"), snapshot.upcomingEvents.map { it.title })
        assertEquals("12/02/2025", snapshot.upcomingEvents.single().dateLabel)
    }

    @Test
    fun emptyOccasionsAndEventsAreReportedHonestly() {
        val today = LocalDate.of(2025, 2, 13)
        val snapshot = CalendarWidgetEngine.build(today, bundledHolidays, emptyList())
        assertTrue(snapshot.occasions.isEmpty())
        assertTrue(snapshot.upcomingEvents.isEmpty())
        val small = CalendarWidgetEngine.texts(snapshot, WidgetSize.SMALL)
        assertEquals("Âm lịch: 16/1 Ất Tỵ", small.lunarDate)
        assertEquals("Can Chi: ${snapshot.canChiDay}", small.canChi)
        assertNull(small.occasion)
        assertNull(small.eventsTitle)
        assertTrue(small.events.isEmpty())
        assertNull(small.emptyEvents)
        val medium = CalendarWidgetEngine.texts(snapshot, WidgetSize.MEDIUM)
        assertEquals("Âm lịch: Ngày 16 tháng 1 năm Ất Tỵ", medium.lunarDate)
        assertTrue(medium.canChi.contains("Năm Ất Tỵ"))
        assertNull(medium.occasion)
        assertEquals("Sự kiện sắp tới", medium.eventsTitle)
        assertTrue(medium.events.isEmpty())
        assertEquals("Chưa có sự kiện sắp tới", medium.emptyEvents)
    }

    @Test
    fun textsShowLimitedEventsAndOccasionsByWidgetSize() {
        val today = LocalDate.of(2025, 1, 29)
        val events = listOf(
            solarEvent("Giỗ ông", today),
            solarEvent("Khám sức khỏe", LocalDate.of(2025, 2, 10)),
            solarEvent("Đóng tiền điện", LocalDate.of(2025, 3, 1)),
            solarEvent("Sinh nhật", LocalDate.of(2025, 4, 1))
        )
        val snapshot = CalendarWidgetEngine.build(today, bundledHolidays, events)
        val small = CalendarWidgetEngine.texts(snapshot, WidgetSize.SMALL)
        assertNull(small.occasion)
        assertNull(small.eventsTitle)
        assertTrue(small.events.isEmpty())
        val medium = CalendarWidgetEngine.texts(snapshot, WidgetSize.MEDIUM)
        assertTrue(medium.occasion.orEmpty().startsWith("Dịp: "))
        assertTrue(medium.occasion.orEmpty().contains("Tết Nguyên đán"))
        assertEquals(1, medium.events.size)
        assertEquals("29/01/2025 · Giỗ ông", medium.events.single())
        assertEquals("Sự kiện sắp tới", medium.eventsTitle)
        assertNull(medium.emptyEvents)
        val large = CalendarWidgetEngine.texts(snapshot, WidgetSize.LARGE)
        assertEquals(3, large.events.size)
        assertEquals("29/01/2025 · Giỗ ông", large.events[0])
        assertEquals("01/03/2025 · Đóng tiền điện", large.events[2])
        assertNull(large.emptyEvents)
    }

    @Test
    fun holidaysMissingStillShowLunarOccasionWithoutInventingHoliday() {
        val today = LocalDate.of(2025, 1, 29)
        val noHolidays = CalendarWidgetEngine.build(today, emptyList<Holiday>(), emptyList())
        assertFalse(noHolidays.occasions.contains("Tết Nguyên đán"))
        assertTrue(noHolidays.occasions.contains("Mùng 1"))
        assertTrue(noHolidays.upcomingEvents.isEmpty())
    }

    @Test
    fun widgetSizeSelectionUsesWidthAndHeightThresholds() {
        assertEquals(WidgetSize.SMALL, CalendarWidgetEngine.sizeFor(110, 110))
        assertEquals(WidgetSize.SMALL, CalendarWidgetEngine.sizeFor(150, 220))
        assertEquals(WidgetSize.MEDIUM, CalendarWidgetEngine.sizeFor(250, 110))
        assertEquals(WidgetSize.MEDIUM, CalendarWidgetEngine.sizeFor(200, 180))
        assertEquals(WidgetSize.MEDIUM, CalendarWidgetEngine.sizeFor(0, 0))
        assertEquals(WidgetSize.LARGE, CalendarWidgetEngine.sizeFor(260, 180))
        assertEquals(WidgetSize.LARGE, CalendarWidgetEngine.sizeFor(320, 240))
    }

    @Test
    fun buildClampsOutOfRangeDatesAndSurvivesBoundaries() {
        val early = CalendarWidgetEngine.build(LocalDate.of(1899, 12, 31), bundledHolidays, emptyList())
        assertEquals(LocalDate.of(1900, 1, 1), early.today)
        assertEquals("01/01/1900", early.solarDate)
        val late = CalendarWidgetEngine.build(LocalDate.of(2200, 1, 1), bundledHolidays, emptyList())
        assertEquals(LocalDate.of(2100, 12, 31), late.today)
        assertEquals("31/12/2100", late.solarDate)
        assertTrue(late.lunarDate.contains("năm"))
    }

    @Test
    fun maxEventsIsRespected() {
        val today = LocalDate.of(2025, 6, 1)
        val events = (1..5).map { offset ->
            solarEvent("Việc $offset", today.plusDays(offset.toLong()))
        }
        val snapshot = CalendarWidgetEngine.build(today, emptyList(), events, maxEvents = 2)
        assertEquals(listOf("Việc 1", "Việc 2"), snapshot.upcomingEvents.map { it.title })
        assertNotNull(snapshot.upcomingEvents.first().dateLabel)
    }
}
