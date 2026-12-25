package vn.lichgiadinh.calendar.events

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.lichgiadinh.engine.LunarDate
import vn.lichgiadinh.engine.VietnameseCalendar

class EventEngineTest {
    private fun solar(
        title: String = "Sự kiện",
        year: Int,
        month: Int,
        day: Int,
        repeat: EventRepeat = EventRepeat.NONE,
        id: Long = 0L
    ) = Event(
        id = id,
        title = title,
        calendar = EventCalendar.SOLAR,
        year = year,
        month = month,
        day = day,
        repeat = repeat
    )

    private fun lunar(
        title: String = "Sự kiện âm",
        year: Int,
        month: Int,
        day: Int,
        leap: Boolean = false,
        repeat: EventRepeat = EventRepeat.NONE,
        id: Long = 0L
    ) = Event(
        id = id,
        title = title,
        calendar = EventCalendar.LUNAR,
        year = year,
        month = month,
        day = day,
        leap = leap,
        repeat = repeat
    )

    @Test fun solarNonRepeatingOnlyOccursOnExactDateAndNextStopsAfterIt() {
        val event = solar(year = 2026, month = 12, day = 25)
        assertNotNull(EventEngine.occurrenceOn(event, LocalDate.of(2026, 12, 25)))
        assertNull(EventEngine.occurrenceOn(event, LocalDate.of(2026, 12, 24)))
        assertNull(EventEngine.occurrenceOn(event, LocalDate.of(2026, 12, 26)))
        assertEquals(LocalDate.of(2026, 12, 25), EventEngine.nextOccurrence(event, LocalDate.of(2026, 12, 1))?.date)
        assertNull(EventEngine.nextOccurrence(event, LocalDate.of(2026, 12, 26)))
    }

    @Test fun nextOccurrenceFindsFarFutureStartDate() {
        val event = solar(year = 2030, month = 6, day = 1, repeat = EventRepeat.YEARLY)
        assertEquals(
            LocalDate.of(2030, 6, 1),
            EventEngine.nextOccurrence(event, LocalDate.of(2026, 1, 1))?.date
        )
    }

    @Test fun solarDailyWeeklyAndWeeklyAnchoringWork() {
        val base = LocalDate.of(2026, 1, 1)
        val daily = Event(title = "Mỗi ngày", calendar = EventCalendar.SOLAR, year = 2026, month = 1, day = 1, repeat = EventRepeat.DAILY)
        assertNotNull(EventEngine.occurrenceOn(daily, base))
        assertNotNull(EventEngine.occurrenceOn(daily, LocalDate.of(2026, 2, 3)))
        assertNull(EventEngine.occurrenceOn(daily, LocalDate.of(2025, 12, 31)))

        val weekly = Event(title = "Mỗi tuần", calendar = EventCalendar.SOLAR, year = 2026, month = 1, day = 1, repeat = EventRepeat.WEEKLY)
        assertNotNull(EventEngine.occurrenceOn(weekly, LocalDate.of(2026, 1, 8)))
        assertNull(EventEngine.occurrenceOn(weekly, LocalDate.of(2026, 1, 9)))
        assertEquals(LocalDate.of(2026, 1, 8), EventEngine.nextOccurrence(weekly, LocalDate.of(2026, 1, 2))?.date)
    }

    @Test fun solarMonthlyAndYearlyClampMissingDaysWithAdjustmentNote() {
        val monthly = solar(year = 2026, month = 1, day = 31, repeat = EventRepeat.MONTHLY)
        val february = EventEngine.occurrenceOn(monthly, LocalDate.of(2026, 2, 28))
        assertNotNull(february)
        assertTrue(february!!.adjustments.contains(EventAdjustment.SOLAR_SHORT_MONTH))
        val march = EventEngine.occurrenceOn(monthly, LocalDate.of(2026, 3, 31))
        assertNotNull(march)
        assertTrue(march!!.adjustments.isEmpty())
        val april = EventEngine.occurrenceOn(monthly, LocalDate.of(2026, 4, 30))
        assertNotNull(april)
        assertTrue(april!!.adjustments.contains(EventAdjustment.SOLAR_SHORT_MONTH))

        val yearly = solar(year = 2024, month = 2, day = 29, repeat = EventRepeat.YEARLY)
        val nonLeap = EventEngine.occurrenceOn(yearly, LocalDate.of(2025, 2, 28))
        assertNotNull(nonLeap)
        assertTrue(nonLeap!!.adjustments.contains(EventAdjustment.SOLAR_SHORT_MONTH))
        val leap = EventEngine.occurrenceOn(yearly, LocalDate.of(2028, 2, 29))
        assertNotNull(leap)
        assertTrue(leap!!.adjustments.isEmpty())
        assertNull(EventEngine.occurrenceOn(yearly, LocalDate.of(2025, 3, 1)))
    }

    @Test fun formValidationCatchesBlankTitleAndSolarInvalidDates() {
        val blank = EventEngine.validateForm(
            EventFormInput(
                title = "  ",
                note = "",
                calendar = EventCalendar.SOLAR,
                year = "2026",
                month = "2",
                day = "28",
                leap = false,
                repeat = EventRepeat.NONE
            )
        )
        assertNotNull(blank.titleError)
        assertNull(blank.dateError)

        val invalid = EventEngine.validateForm(
            EventFormInput(
                title = "Sai ngày",
                note = "",
                calendar = EventCalendar.SOLAR,
                year = "2026",
                month = "2",
                day = "31",
                leap = false,
                repeat = EventRepeat.NONE
            )
        )
        assertNotNull(invalid.dateError)
        assertNull(invalid.event)

        val feb29 = EventEngine.validateForm(
            EventFormInput(
                title = "Sinh nhật",
                note = "",
                calendar = EventCalendar.SOLAR,
                year = "2024",
                month = "2",
                day = "29",
                leap = false,
                repeat = EventRepeat.YEARLY
            )
        )
        assertNull(feb29.dateError)
        assertEquals(LocalDate.of(2024, 2, 29), EventEngine.baseSolarDate(feb29.event!!))
    }

    @Test fun lunarValidationUsesRealMonthLengthsAndLeapMonths() {
        val tet = EventEngine.validateForm(
            EventFormInput(
                title = "Tết",
                note = "",
                calendar = EventCalendar.LUNAR,
                year = "2025",
                month = "1",
                day = "1",
                leap = false,
                repeat = EventRepeat.YEARLY
            )
        )
        assertNull(tet.dateError)
        assertEquals(LocalDate.of(2025, 1, 29), EventEngine.baseSolarDate(tet.event!!))

        val shortMonth = VietnameseCalendar.lunarYear(2025).first { it.length == 29 }
        val badDay = EventEngine.validateForm(
            EventFormInput(
                title = "Ngày 30 thiếu",
                note = "",
                calendar = EventCalendar.LUNAR,
                year = "2025",
                month = shortMonth.month.toString(),
                day = "30",
                leap = shortMonth.leap,
                repeat = EventRepeat.NONE
            )
        )
        assertNotNull(badDay.dateError)
        assertTrue(badDay.dateError!!.contains("29"))

        val badLeap = EventEngine.validateForm(
            EventFormInput(
                title = "Tháng nhuận sai",
                note = "",
                calendar = EventCalendar.LUNAR,
                year = "2025",
                month = "1",
                day = "15",
                leap = true,
                repeat = EventRepeat.NONE
            )
        )
        assertNotNull(badLeap.dateError)
        assertTrue(badLeap.dateError!!.contains("nhuận"))

        val leapMonth = VietnameseCalendar.leapMonth(2025)
        assertNotNull(leapMonth)
        val goodLeap = EventEngine.validateForm(
            EventFormInput(
                title = "Tháng nhuận đúng",
                note = "",
                calendar = EventCalendar.LUNAR,
                year = "2025",
                month = leapMonth.toString(),
                day = "15",
                leap = true,
                repeat = EventRepeat.YEARLY
            )
        )
        assertNull(goodLeap.dateError)
        assertNotNull(goodLeap.event)
        assertTrue(goodLeap.event!!.leap)
    }

    @Test fun lunarYearlyRecomputesSolarDateAcrossYears() {
        val event = lunar(year = 2024, month = 8, day = 15, repeat = EventRepeat.YEARLY)
        for (year in 2024..2030) {
            val expected = VietnameseCalendar.lunarToSolar(LunarDate(year, 8, 15, false))
            val occurrence = EventEngine.occurrenceOn(event, expected)
            assertNotNull("Thiếu lần lặp năm $year", occurrence)
            assertEquals(expected, occurrence!!.date)
            assertTrue(occurrence.adjustments.isEmpty())
            assertNull(EventEngine.occurrenceOn(event, expected.minusDays(1)))
        }
    }

    @Test fun lunarYearlyLeapMonthFallsBackToRegularMonthWhenLeapMonthIsAbsent() {
        val leapMonth = VietnameseCalendar.leapMonth(2025)
        assertEquals(6, leapMonth)
        val event = lunar(year = 2025, month = 6, day = 15, leap = true, repeat = EventRepeat.YEARLY)
        val base = VietnameseCalendar.lunarToSolar(LunarDate(2025, 6, 15, true))
        val baseOccurrence = EventEngine.occurrenceOn(event, base)
        assertNotNull(baseOccurrence)
        assertTrue(baseOccurrence!!.adjustments.isEmpty())

        val fallbackYear = (2026..2045).first { VietnameseCalendar.leapMonth(it) != 6 }
        val expected = VietnameseCalendar.lunarToSolar(LunarDate(fallbackYear, 6, 15, false))
        val fallback = EventEngine.occurrenceOn(event, expected)
        assertNotNull(fallback)
        assertTrue(fallback!!.adjustments.contains(EventAdjustment.LUNAR_NO_LEAP_MONTH))
        assertFalse(fallback.adjustments.contains(EventAdjustment.LUNAR_SHORT_MONTH))
    }

    @Test fun lunarYearlyDay30FallsBackToLastDayInShortMonth() {
        var baseEvent: Event? = null
        var targetDate: LocalDate? = null
        outer@ for (baseYear in 2024..2035) {
            for (month in 1..12) {
                val baseMonth = VietnameseCalendar.lunarYear(baseYear)
                    .firstOrNull { !it.leap && it.month == month && it.length == 30 } ?: continue
                for (targetYear in baseYear + 1..baseYear + 12) {
                    val targetMonth = VietnameseCalendar.lunarYear(targetYear)
                        .firstOrNull { !it.leap && it.month == month }
                    if (targetMonth != null && targetMonth.length == 29) {
                        baseEvent = lunar(year = baseYear, month = month, day = 30, repeat = EventRepeat.YEARLY)
                        targetDate = VietnameseCalendar.lunarToSolar(LunarDate(targetYear, month, 29, false))
                        break@outer
                    }
                }
            }
        }
        assertNotNull("Không tìm thấy kịch bản tháng âm 30 ngày sang tháng 29 ngày", baseEvent)
        val event = baseEvent!!
        val base = EventEngine.baseSolarDate(event)!!
        assertTrue(EventEngine.occurrenceOn(event, base)!!.adjustments.isEmpty())
        val occurrence = EventEngine.occurrenceOn(event, targetDate!!)
        assertNotNull(occurrence)
        assertTrue(occurrence!!.adjustments.contains(EventAdjustment.LUNAR_SHORT_MONTH))
        assertNull(EventEngine.occurrenceOn(event, targetDate!!.minusDays(1)))
    }

    @Test fun lunarMonthlyRepeatsEveryLunarMonthAndClampsDay30() {
        var baseEvent: Event? = null
        var nextAdjustmentDate: LocalDate? = null
        for (year in 2024..2035) {
            val months = VietnameseCalendar.lunarYear(year).sortedBy { it.start }
            for (index in 0 until months.size - 1) {
                val current = months[index]
                val next = months[index + 1]
                if (current.length == 30 && next.length == 29) {
                    baseEvent = lunar(year = year, month = current.month, day = 30, leap = current.leap, repeat = EventRepeat.MONTHLY)
                    nextAdjustmentDate = next.start.plusDays(28)
                    break
                }
            }
            if (baseEvent != null) break
        }
        assertNotNull("Không tìm thấy cặp tháng âm liền kề 30 rồi 29 ngày", baseEvent)
        val event = baseEvent!!
        val base = EventEngine.baseSolarDate(event)!!
        val nextOccurrence = EventEngine.nextOccurrence(event, base.plusDays(1))
        assertNotNull(nextOccurrence)
        assertEquals(nextAdjustmentDate, nextOccurrence!!.date)
        assertTrue(nextOccurrence.adjustments.contains(EventAdjustment.LUNAR_SHORT_MONTH))
        assertNull(EventEngine.occurrenceOn(event, nextOccurrence.date.plusDays(1)))
    }

    @Test fun lunarDailyAndWeeklyUseBaseSolarDateOffsets() {
        val baseLunar = lunar(year = 2025, month = 1, day = 1, repeat = EventRepeat.DAILY)
        val base = LocalDate.of(2025, 1, 29)
        assertEquals(base, EventEngine.baseSolarDate(baseLunar))
        assertNotNull(EventEngine.occurrenceOn(baseLunar, base))
        assertNotNull(EventEngine.occurrenceOn(baseLunar, base.plusDays(1)))
        assertNull(EventEngine.occurrenceOn(baseLunar, base.minusDays(1)))

        val weekly = baseLunar.copy(repeat = EventRepeat.WEEKLY)
        assertNotNull(EventEngine.occurrenceOn(weekly, base.plusDays(7)))
        assertNull(EventEngine.occurrenceOn(weekly, base.plusDays(8)))
    }

    @Test fun upcomingEventsSortsAndLimitsAcrossCalendarTypes() {
        val late = solar(title = "Muộn", year = 2026, month = 1, day = 10, id = 1)
        val early = solar(title = "Sớm", year = 2026, month = 1, day = 5, id = 2)
        val past = solar(title = "Đã qua", year = 2025, month = 12, day = 20, id = 3)
        val tet = lunar(title = "Tết", year = 2026, month = 1, day = 1, repeat = EventRepeat.YEARLY, id = 4)
        val upcoming = EventEngine.upcomingEvents(listOf(late, past, tet, early), LocalDate.of(2026, 1, 1), 3)
        assertEquals(listOf("Sớm", "Muộn", "Tết"), upcoming.map { it.event.title })
        assertEquals(
            VietnameseCalendar.lunarToSolar(LunarDate(2026, 1, 1, false)),
            upcoming.last().date
        )
    }

    @Test fun supportedRangeBoundariesAreEnforced() {
        val last = solar(year = 2100, month = 12, day = 31)
        assertNotNull(EventEngine.occurrenceOn(last, LocalDate.of(2100, 12, 31)))
        assertNull(EventEngine.nextOccurrence(last, LocalDate.of(2101, 1, 1)))
        val outside = solar(year = 2101, month = 1, day = 1)
        assertNull(EventEngine.baseSolarDate(outside))
        assertNull(EventEngine.occurrenceOn(outside, LocalDate.of(2100, 12, 31)))
    }

    @Test fun formValidationMapsReminderOffsetsAndRejectsBadCustomDays() {
        val base = EventFormInput(
            title = "Nhắc họp",
            note = "",
            calendar = EventCalendar.SOLAR,
            year = "2026",
            month = "12",
            day = "25",
            leap = false,
            repeat = EventRepeat.NONE
        )
        assertNull(EventEngine.validateForm(base).event!!.reminderDaysBefore)
        assertEquals(
            0,
            EventEngine.validateForm(base.copy(reminderChoice = ReminderChoice.ON_DAY)).event!!.reminderDaysBefore
        )
        assertEquals(
            3,
            EventEngine.validateForm(base.copy(reminderChoice = ReminderChoice.THREE_DAYS)).event!!.reminderDaysBefore
        )
        assertEquals(
            7,
            EventEngine.validateForm(
                base.copy(reminderChoice = ReminderChoice.CUSTOM, customReminderDays = "7")
            ).event!!.reminderDaysBefore
        )
        assertNotNull(
            EventEngine.validateForm(
                base.copy(reminderChoice = ReminderChoice.CUSTOM, customReminderDays = "0")
            ).reminderError
        )
        assertNotNull(
            EventEngine.validateForm(
                base.copy(reminderChoice = ReminderChoice.CUSTOM, customReminderDays = "31")
            ).reminderError
        )
    }
}
