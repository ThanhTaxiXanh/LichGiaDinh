package vn.lichgiadinh.calendar.widget

import android.app.AlarmManager
import android.app.Application
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import vn.lichgiadinh.calendar.AppPalette
import vn.lichgiadinh.calendar.AppThemeMode
import vn.lichgiadinh.calendar.R
import vn.lichgiadinh.calendar.bundledHolidays
import vn.lichgiadinh.calendar.events.Event
import vn.lichgiadinh.calendar.events.EventCalendar
import vn.lichgiadinh.calendar.settings.AppSettings

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WidgetProviderTest {
    private val application: Application get() = RuntimeEnvironment.getApplication()

    private fun snapshotWithEvents(): WidgetSnapshot {
        val today = LocalDate.of(2025, 1, 29)
        val events = listOf(
            Event(
                title = "Giỗ ông",
                calendar = EventCalendar.SOLAR,
                year = today.year,
                month = today.monthValue,
                day = today.dayOfMonth
            ),
            Event(
                title = "Khám sức khỏe",
                calendar = EventCalendar.SOLAR,
                year = 2025,
                month = 2,
                day = 10
            )
        )
        return CalendarWidgetEngine.build(today, bundledHolidays, events)
    }

    @Test
    fun largeWidgetAppliesTextsEventsPaletteAndClickIntent() {
        val snapshot = snapshotWithEvents()
        val views = renderWidget(
            application,
            7,
            snapshot,
            AppSettings(palette = AppPalette.DO_SON, themeMode = AppThemeMode.LIGHT),
            WidgetSize.LARGE
        )
        val root = views.apply(application, FrameLayout(application))
        assertEquals("Thứ Tư", root.findViewById<TextView>(R.id.widget_weekday).text.toString())
        assertEquals("29/01/2025", root.findViewById<TextView>(R.id.widget_solar).text.toString())
        assertEquals(
            "Âm lịch: Ngày 1 tháng 1 năm Ất Tỵ",
            root.findViewById<TextView>(R.id.widget_lunar).text.toString()
        )
        assertTrue(
            root.findViewById<TextView>(R.id.widget_canchi).text.toString().contains("Năm Ất Tỵ")
        )
        assertEquals(
            "Dịp: Mùng 1 · Tết Nguyên đán",
            root.findViewById<TextView>(R.id.widget_occasion).text.toString()
        )
        assertEquals(View.VISIBLE, root.findViewById<View>(R.id.widget_event_1).visibility)
        assertEquals(View.VISIBLE, root.findViewById<View>(R.id.widget_event_2).visibility)
        assertEquals(View.GONE, root.findViewById<View>(R.id.widget_event_3).visibility)
        assertEquals(View.GONE, root.findViewById<View>(R.id.widget_events_empty).visibility)
        assertEquals(
            "29/01/2025 · Giỗ ông",
            root.findViewById<TextView>(R.id.widget_event_1).text.toString()
        )
        assertEquals(Color.parseColor("#B3261E"), root.findViewById<TextView>(R.id.widget_weekday).currentTextColor)
    }

    @Test
    fun smallWidgetHidesOccasionAndEventsAndUsesCompactLunarDate() {
        val views = renderWidget(
            application,
            8,
            snapshotWithEvents(),
            AppSettings(palette = AppPalette.TIM_HUE, themeMode = AppThemeMode.DARK),
            WidgetSize.SMALL
        )
        val root = views.apply(application, FrameLayout(application))
        assertEquals("Âm lịch: 1/1 Ất Tỵ", root.findViewById<TextView>(R.id.widget_lunar).text.toString())
        assertTrue(
            root.findViewById<TextView>(R.id.widget_canchi).text.toString().startsWith("Can Chi: ")
        )
        assertEquals(View.GONE, root.findViewById<View>(R.id.widget_occasion).visibility)
        assertEquals(View.GONE, root.findViewById<View>(R.id.widget_events_title).visibility)
        assertEquals(View.GONE, root.findViewById<View>(R.id.widget_event_1).visibility)
        assertEquals(
            0xFFD6BBFA.toInt(),
            root.findViewById<TextView>(R.id.widget_weekday).currentTextColor
        )
    }

    @Test
    fun mediumWidgetWithoutEventsShowsEmptyText() {
        val snapshot = CalendarWidgetEngine.build(
            LocalDate.of(2025, 2, 13),
            bundledHolidays,
            emptyList()
        )
        val views = renderWidget(
            application,
            9,
            snapshot,
            AppSettings(),
            WidgetSize.MEDIUM
        )
        val root = views.apply(application, FrameLayout(application))
        assertEquals(View.VISIBLE, root.findViewById<View>(R.id.widget_events_empty).visibility)
        assertEquals(
            "Chưa có sự kiện sắp tới",
            root.findViewById<TextView>(R.id.widget_events_empty).text.toString()
        )
        assertEquals(View.GONE, root.findViewById<View>(R.id.widget_occasion).visibility)
        assertEquals(View.GONE, root.findViewById<View>(R.id.widget_event_1).visibility)
    }

    @Test
    fun widgetOpenIntentCarriesDisplayedDate() {
        val date = LocalDate.of(2025, 1, 29)
        val intent = widgetOpenIntent(application, date)
        assertEquals(ACTION_OPEN_DAY, intent.action)
        assertEquals(date.toEpochDay(), intent.getLongExtra(EXTRA_DAY_EPOCH, Long.MIN_VALUE))
        assertTrue(intent.flags and Intent.FLAG_ACTIVITY_SINGLE_TOP != 0)
        assertNotNull(widgetOpenPendingIntent(application, 3, date))
    }

    @Test
    fun midnightAlarmTargetsNextDayInSelectedZoneAndCancels() {
        val zone = ZoneId.of("Asia/Ho_Chi_Minh")
        val now = ZonedDateTime.of(2025, 1, 29, 23, 50, 0, 0, zone)
        val trigger = nextMidnightMillis(zone, now)
        val expected = ZonedDateTime.of(2025, 1, 30, 0, 0, 30, 0, zone)
            .toInstant().toEpochMilli()
        assertEquals(expected, trigger)
        val scheduledTrigger = nextMidnightMillis(zone)
        scheduleMidnight(application, zone)
        val alarmManager = application.getSystemService(AlarmManager::class.java)
        val scheduled = Shadows.shadowOf(alarmManager).peekNextScheduledAlarm()
        assertNotNull(scheduled)
        assertEquals(scheduledTrigger, scheduled!!.triggerAtTime)
        cancelMidnight(application)
        assertEquals(null, Shadows.shadowOf(alarmManager).peekNextScheduledAlarm())
    }

    @Test
    fun providerReceivesSystemRefreshAndLifecycleEventsWithoutCrashing() {
        val provider = CalendarWidgetProvider()
        provider.onReceive(application, Intent(Intent.ACTION_DATE_CHANGED))
        provider.onReceive(application, Intent(Intent.ACTION_TIME_CHANGED))
        provider.onReceive(application, Intent(Intent.ACTION_TIMEZONE_CHANGED))
        provider.onReceive(application, Intent(Intent.ACTION_BOOT_COMPLETED))
        provider.onDisabled(application)
        provider.onDeleted(application, intArrayOf(1))
        assertEquals(WidgetSize.LARGE, CalendarWidgetEngine.sizeFor(260, 200))
    }
}
