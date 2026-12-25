package vn.lichgiadinh.calendar

import android.app.Application
import androidx.room.Room
import java.time.Clock
import java.time.ZoneOffset
import vn.lichgiadinh.calendar.events.EventRepository
import vn.lichgiadinh.calendar.notifications.AndroidAlarmBackend
import vn.lichgiadinh.calendar.notifications.AndroidReminderScheduler
import vn.lichgiadinh.calendar.notifications.DataStoreReminderSettings
import vn.lichgiadinh.calendar.notifications.ReminderNotifications
import vn.lichgiadinh.calendar.notifications.ReminderScheduler
import vn.lichgiadinh.calendar.notifications.ReminderSettingsStore
import vn.lichgiadinh.calendar.notifications.reminderDataStore
import vn.lichgiadinh.calendar.weather.AndroidLocationProvider
import vn.lichgiadinh.calendar.weather.LocationProvider
import vn.lichgiadinh.calendar.weather.OpenMeteoRemote
import vn.lichgiadinh.calendar.weather.WeatherRepository

class CalendarApplication : Application() {
    private val clock = Clock.system(ZoneOffset.ofHours(7))
    private val database by lazy {
        Room.databaseBuilder(this, CalendarDatabase::class.java, "calendar.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .build()
    }

    val repository: CalendarRepository by lazy {
        CalendarRepository(database.holidays(), calendarStore, clock)
    }

    val eventRepository: EventRepository by lazy {
        EventRepository(database.events(), clock)
    }

    val reminderSettingsStore: ReminderSettingsStore by lazy {
        DataStoreReminderSettings(reminderDataStore)
    }

    val reminderScheduler: ReminderScheduler by lazy {
        AndroidReminderScheduler(
            eventRepository,
            reminderSettingsStore,
            AndroidAlarmBackend(this),
            clock
        )
    }

    val weatherRepository: WeatherRepository by lazy {
        WeatherRepository(database.weather(), OpenMeteoRemote(), clock)
    }

    val locationProvider: LocationProvider by lazy {
        AndroidLocationProvider(this)
    }

    override fun onCreate() {
        super.onCreate()
        ReminderNotifications.ensureChannel(this)
    }
}
