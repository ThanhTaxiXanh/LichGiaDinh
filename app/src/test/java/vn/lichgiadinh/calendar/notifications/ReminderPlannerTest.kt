package vn.lichgiadinh.calendar.notifications

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.lichgiadinh.calendar.events.Event
import vn.lichgiadinh.calendar.events.EventCalendar
import vn.lichgiadinh.calendar.events.EventRepeat
import vn.lichgiadinh.engine.LunarDate
import vn.lichgiadinh.engine.VietnameseCalendar

class ReminderPlannerTest {
    private fun now(year: Int, month: Int, day: Int, hour: Int, minute: Int): ZonedDateTime =
        LocalDateTime.of(year, month, day, hour, minute).atZone(VIETNAM_ZONE)

    private fun triggerDate(reminder: PlannedReminder): LocalDate =
        java.time.Instant.ofEpochMilli(reminder.triggerAtMillis).atZone(VIETNAM_ZONE).toLocalDate()

    private fun triggerTime(reminder: PlannedReminder): LocalDateTime =
        java.time.Instant.ofEpochMilli(reminder.triggerAtMillis).atZone(VIETNAM_ZONE).toLocalDateTime()

    @Test fun defaultSettingsUseEightOClockAndAllOccasionsOff() {
        val settings = ReminderSettings()
        assertEquals(8, settings.hour)
        assertEquals(0, settings.minute)
        assertEquals("08:00", formatReminderTime(settings.timeMinutes))
        assertFalse(settings.remindFirstDay)
        assertFalse(settings.remindFullMoon)
        assertFalse(settings.remindNewYearEve)
    }

    @Test fun eventReminderBeforeDaysTriggersAtConfiguredTime() {
        val event = Event(
            id = 3,
            title = "Họp gia đình",
            note = "Mang giấy tờ",
            calendar = EventCalendar.SOLAR,
            year = 2026,
            month = 12,
            day = 25,
            repeat = EventRepeat.NONE,
            reminderDaysBefore = 1
        )
        val planned = ReminderPlanner.plan(
            listOf(event),
            ReminderSettings(timeMinutes = 8 * 60),
            now(2026, 12, 23, 9, 0)
        ).single()
        assertEquals("event:3", planned.token)
        assertEquals(LocalDateTime.of(2026, 12, 24, 8, 0), triggerTime(planned))
        assertTrue(planned.title.contains("Họp gia đình"))
        assertTrue(planned.text.contains("Ngày mai"))
        assertTrue(planned.text.contains("Mang giấy tờ"))
    }

    @Test fun eventReminderOnDayOnlySchedulesBeforeReminderTime() {
        val event = Event(
            id = 4,
            title = "Tiệc",
            calendar = EventCalendar.SOLAR,
            year = 2026,
            month = 12,
            day = 25,
            reminderDaysBefore = 0
        )
        val before = ReminderPlanner.plan(
            listOf(event),
            ReminderSettings(timeMinutes = 8 * 60),
            now(2026, 12, 25, 7, 59)
        ).single()
        assertEquals(LocalDateTime.of(2026, 12, 25, 8, 0), triggerTime(before))
        assertTrue(before.text.contains("Hôm nay"))

        val after = ReminderPlanner.plan(
            listOf(event),
            ReminderSettings(timeMinutes = 8 * 60),
            now(2026, 12, 25, 8, 0)
        )
        assertTrue(after.isEmpty())
    }

    @Test fun customDaysAndCustomTimeAreApplied() {
        val event = Event(
            id = 5,
            title = "Kỷ niệm",
            calendar = EventCalendar.SOLAR,
            year = 2027,
            month = 1,
            day = 10,
            reminderDaysBefore = 5
        )
        val planned = ReminderPlanner.plan(
            listOf(event),
            ReminderSettings(timeMinutes = 6 * 60 + 30),
            now(2026, 12, 1, 12, 0)
        ).single()
        assertEquals(LocalDateTime.of(2027, 1, 5, 6, 30), triggerTime(planned))
        assertTrue(planned.text.contains("Còn 5 ngày"))
    }

    @Test fun recurringEventSkipsPassedOccurrenceAndFindsNext() {
        val event = Event(
            id = 6,
            title = "Uống thuốc",
            calendar = EventCalendar.SOLAR,
            year = 2026,
            month = 1,
            day = 1,
            repeat = EventRepeat.DAILY,
            reminderDaysBefore = 0
        )
        val planned = ReminderPlanner.plan(
            listOf(event),
            ReminderSettings(timeMinutes = 8 * 60),
            now(2026, 1, 5, 9, 0)
        ).single()
        assertEquals(LocalDateTime.of(2026, 1, 6, 8, 0), triggerTime(planned))
        assertEquals("event:6", planned.token)
        assertTrue(planned.text.contains("Hôm nay"))
    }

    @Test fun eventWithoutReminderIsNotPlanned() {
        val event = Event(
            id = 7,
            title = "Không nhắc",
            calendar = EventCalendar.SOLAR,
            year = 2026,
            month = 12,
            day = 25,
            reminderDaysBefore = null
        )
        val planned = ReminderPlanner.plan(
            listOf(event),
            ReminderSettings(remindFirstDay = false, remindFullMoon = false, remindNewYearEve = false),
            now(2026, 12, 1, 8, 0)
        )
        assertTrue(planned.isEmpty())
    }

    @Test fun enabledOccasionsScheduleNextMungMotRamAndGiaoThuaAtDefaultTime() {
        val tet = VietnameseCalendar.lunarToSolar(LunarDate(2026, 1, 1, false))
        val eve = tet.minusDays(1)
        val date = now(2026, 2, 1, 9, 0)
        val planned = ReminderPlanner.plan(
            emptyList(),
            ReminderSettings(
                timeMinutes = 8 * 60,
                remindFirstDay = true,
                remindFullMoon = true,
                remindNewYearEve = true
            ),
            date
        )
        assertEquals(3, planned.size)
        assertEquals(3, planned.map { it.token }.distinct().size)
        val first = planned.first { it.token == ReminderPlanner.TOKEN_FIRST_DAY }
        assertEquals(tet.atTime(8, 0).atZone(VIETNAM_ZONE).toInstant().toEpochMilli(), first.triggerAtMillis)
        val newYearEve = planned.first { it.token == ReminderPlanner.TOKEN_NEW_YEAR_EVE }
        assertEquals(eve.atTime(8, 0).atZone(VIETNAM_ZONE).toInstant().toEpochMilli(), newYearEve.triggerAtMillis)
        val fullMoon = planned.first { it.token == ReminderPlanner.TOKEN_FULL_MOON }
        val fullLunar = VietnameseCalendar.solarToLunar(triggerDate(fullMoon))
        assertEquals(15, fullLunar.day)
        assertEquals(LocalDateTime.of(triggerDate(fullMoon), java.time.LocalTime.of(8, 0)), triggerTime(fullMoon))
        assertTrue(planned.zipWithNext().all { (a, b) -> a.triggerAtMillis <= b.triggerAtMillis })
    }

    @Test fun occasionsRespectTogglesAndCustomTimeAndLeapMonthsStillHaveFirstDay() {
        val plannedOff = ReminderPlanner.plan(
            emptyList(),
            ReminderSettings(timeMinutes = 20 * 60 + 15, remindFirstDay = false, remindFullMoon = false, remindNewYearEve = false),
            now(2026, 2, 1, 9, 0)
        )
        assertTrue(plannedOff.isEmpty())

        val plannedFirst = ReminderPlanner.plan(
            emptyList(),
            ReminderSettings(timeMinutes = 20 * 60 + 15, remindFirstDay = true),
            now(2025, 7, 1, 9, 0)
        ).single()
        val lunar = VietnameseCalendar.solarToLunar(triggerDate(plannedFirst))
        assertEquals(1, lunar.day)
        assertEquals(20, triggerTime(plannedFirst).hour)
        assertEquals(15, triggerTime(plannedFirst).minute)
    }

    @Test fun duplicateEventsAndDuplicateOccasionsProduceOneTokenEach() {
        val event = Event(
            id = 9,
            title = "Một lần",
            calendar = EventCalendar.SOLAR,
            year = 2026,
            month = 12,
            day = 25,
            reminderDaysBefore = 0
        )
        val planned = ReminderPlanner.plan(
            listOf(event, event),
            ReminderSettings(remindFirstDay = true),
            now(2026, 12, 1, 8, 0)
        )
        assertEquals(planned.size, planned.map { it.token }.distinct().size)
        assertEquals(1, planned.count { it.token == "event:9" })
        assertEquals(1, planned.count { it.token == ReminderPlanner.TOKEN_FIRST_DAY })
        assertNotNull(planned.firstOrNull { it.token == "event:9" })
    }

    @Test fun requestCodesForTokensAreStableAndDistinct() {
        val eventCode = ReminderPlanner.eventRequestCode(12)
        assertEquals(eventCode, ReminderPlanner.requestCodeForToken("event:12"))
        assertTrue(eventCode > 0)
        val occasionCodes = listOf(
            ReminderPlanner.TOKEN_FIRST_DAY,
            ReminderPlanner.TOKEN_FULL_MOON,
            ReminderPlanner.TOKEN_NEW_YEAR_EVE
        ).map(ReminderPlanner::requestCodeForToken)
        assertEquals(3, occasionCodes.distinct().size)
        assertTrue(occasionCodes.none { it == eventCode })
    }
}
