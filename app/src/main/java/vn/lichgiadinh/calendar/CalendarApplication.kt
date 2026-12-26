package vn.lichgiadinh.calendar

import android.app.Application
import androidx.room.Room
import vn.lichgiadinh.calendar.events.EventRepository
import vn.lichgiadinh.calendar.notifications.AndroidAlarmBackend
import vn.lichgiadinh.calendar.notifications.AndroidReminderScheduler
import vn.lichgiadinh.calendar.notifications.DataStoreReminderSettings
import vn.lichgiadinh.calendar.notifications.ReminderNotifications
import vn.lichgiadinh.calendar.notifications.ReminderScheduler
import vn.lichgiadinh.calendar.notifications.ReminderSettingsStore
import vn.lichgiadinh.calendar.notifications.reminderDataStore
import vn.lichgiadinh.calendar.prayers.DataStorePrayerStore
import vn.lichgiadinh.calendar.prayers.PrayerStore
import vn.lichgiadinh.calendar.prayers.prayerDataStore
import vn.lichgiadinh.calendar.settings.AppSettingsStore
import vn.lichgiadinh.calendar.settings.BirthProfileStore
import vn.lichgiadinh.calendar.settings.DataStoreAppSettings
import vn.lichgiadinh.calendar.settings.DataStoreBirthProfile
import vn.lichgiadinh.calendar.settings.ZoneAwareClock
import vn.lichgiadinh.calendar.settings.appSettingsDataStore
import vn.lichgiadinh.calendar.updates.AndroidApkVerifier
import vn.lichgiadinh.calendar.updates.AndroidUpdateInstaller
import vn.lichgiadinh.calendar.updates.OkHttpUpdateRemote
import vn.lichgiadinh.calendar.updates.UpdateInstaller
import vn.lichgiadinh.calendar.updates.UpdateNotifications
import vn.lichgiadinh.calendar.updates.UpdateRepository
import vn.lichgiadinh.calendar.settings.birthDataStore
import vn.lichgiadinh.calendar.weather.AndroidLocationProvider
import vn.lichgiadinh.calendar.weather.LocationProvider
import vn.lichgiadinh.calendar.weather.OpenMeteoRemote
import vn.lichgiadinh.calendar.weather.WeatherRepository
import vn.lichgiadinh.calendar.widget.AndroidWidgetUpdater
import vn.lichgiadinh.calendar.widget.WidgetUpdater

class CalendarApplication : Application() {
    val clock = ZoneAwareClock()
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

    val appSettingsStore: AppSettingsStore by lazy {
        DataStoreAppSettings(appSettingsDataStore)
    }

    val birthProfileStore: BirthProfileStore by lazy {
        DataStoreBirthProfile(birthDataStore)
    }

    val prayerStore: PrayerStore by lazy {
        DataStorePrayerStore(prayerDataStore)
    }

    val widgetUpdater: WidgetUpdater by lazy {
        AndroidWidgetUpdater(this)
    }

    val updateRepository: UpdateRepository by lazy {
        UpdateRepository(
            this,
            OkHttpUpdateRemote("LichGiaDinh/0.11.0 (Android)"),
            apkVerifier = AndroidApkVerifier(this)
        )
    }

    val updateInstaller: UpdateInstaller by lazy {
        AndroidUpdateInstaller(this)
    }

    val reminderSettingsStore: ReminderSettingsStore by lazy {
        DataStoreReminderSettings(reminderDataStore)
    }

    val reminderScheduler: ReminderScheduler by lazy {
        AndroidReminderScheduler(
            eventRepository,
            reminderSettingsStore,
            AndroidAlarmBackend(this),
            clock,
            {
                val zone = appSettingsStore.current().zoneId()
                clock.setZone(zone)
                zone
            }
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
        UpdateNotifications.ensureChannel(this)
    }
}
