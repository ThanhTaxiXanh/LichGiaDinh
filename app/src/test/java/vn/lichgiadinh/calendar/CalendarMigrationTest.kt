package vn.lichgiadinh.calendar

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import vn.lichgiadinh.calendar.events.EventCalendar
import vn.lichgiadinh.calendar.events.EventEntity
import vn.lichgiadinh.calendar.weather.WeatherCacheEntity

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CalendarMigrationTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val databaseName = "migration-audit-test.db"
    private var database: CalendarDatabase? = null

    private val holidaysTable =
        "CREATE TABLE IF NOT EXISTS `holidays` (`id` TEXT NOT NULL, `lunar` INTEGER NOT NULL, " +
            "`month` INTEGER NOT NULL, `day` INTEGER NOT NULL, `title` TEXT NOT NULL, PRIMARY KEY(`id`))"

    private val weatherTables = listOf(
        "CREATE TABLE IF NOT EXISTS `weather_cache` (" +
            "`id` INTEGER NOT NULL, `placeName` TEXT NOT NULL, `latitude` REAL NOT NULL, " +
            "`longitude` REAL NOT NULL, `fetchedAtMillis` INTEGER NOT NULL, `timezone` TEXT NOT NULL, " +
            "`currentTime` TEXT, `temperature` REAL NOT NULL, `apparentTemperature` REAL, " +
            "`humidity` INTEGER, `windSpeed` REAL, `weatherCode` INTEGER NOT NULL, `uvIndex` REAL, " +
            "`isDay` INTEGER, `aqi` INTEGER, `aqiTime` TEXT, `pm25` REAL, `pm10` REAL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `weather_days` (`cacheId` INTEGER NOT NULL, `date` TEXT NOT NULL, " +
            "`weatherCode` INTEGER NOT NULL, `tempMax` REAL NOT NULL, `tempMin` REAL NOT NULL, " +
            "`uvMax` REAL, PRIMARY KEY(`cacheId`, `date`))",
        "CREATE TABLE IF NOT EXISTS `weather_hours` (`cacheId` INTEGER NOT NULL, `time` TEXT NOT NULL, " +
            "`temperature` REAL NOT NULL, `weatherCode` INTEGER NOT NULL, " +
            "`precipitationProbability` INTEGER, `uvIndex` REAL, PRIMARY KEY(`cacheId`, `time`))"
    )

    private val eventsV3Table =
        "CREATE TABLE IF NOT EXISTS `events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`title` TEXT NOT NULL, `note` TEXT NOT NULL, `lunar` INTEGER NOT NULL, " +
            "`year` INTEGER NOT NULL, `month` INTEGER NOT NULL, `day` INTEGER NOT NULL, " +
            "`leap` INTEGER NOT NULL, `repeatRule` TEXT NOT NULL)"

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        database?.close()
        context.deleteDatabase(databaseName)
    }

    private fun createRawDatabase(
        version: Int,
        statements: List<String>,
        seed: (SQLiteDatabase) -> Unit = {}
    ) {
        val file = context.getDatabasePath(databaseName)
        file.parentFile?.mkdirs()
        val raw = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            statements.forEach(raw::execSQL)
            seed(raw)
            raw.version = version
        } finally {
            raw.close()
        }
    }

    private fun openWithMigrations(): CalendarDatabase =
        Room.databaseBuilder(context, CalendarDatabase::class.java, databaseName)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .allowMainThreadQueries()
            .build()
            .also { database = it }

    @Test
    fun migratesFromSchemaOneKeepingHolidaysAndCreatingLaterTables() = runBlocking {
        createRawDatabase(1, listOf(holidaysTable)) { raw ->
            raw.execSQL(
                "INSERT INTO `holidays` (`id`,`lunar`,`month`,`day`,`title`) " +
                    "VALUES ('custom',0,7,4,'Ngày kiểm thử')"
            )
        }
        val opened = openWithMigrations()
        val holidays = opened.holidays().all()
        assertTrue(holidays.any { it.id == "custom" && it.title == "Ngày kiểm thử" })

        val eventId = opened.events().insert(
            EventEntity(
                title = "Sự kiện sau migration",
                note = "",
                lunar = false,
                year = 2026,
                month = 12,
                day = 25,
                leap = false,
                repeatRule = "YEARLY",
                reminderDaysBefore = 2
            )
        )
        assertTrue(eventId > 0L)
        assertEquals(2, opened.events().all().single().reminderDaysBefore)
    }

    @Test
    fun migratesFromSchemaTwoKeepingWeatherCache() = runBlocking {
        createRawDatabase(2, listOf(holidaysTable) + weatherTables) { raw ->
            raw.execSQL(
                "INSERT INTO `weather_cache` (`id`,`placeName`,`latitude`,`longitude`," +
                    "`fetchedAtMillis`,`timezone`,`currentTime`,`temperature`,`apparentTemperature`," +
                    "`humidity`,`windSpeed`,`weatherCode`,`uvIndex`,`isDay`,`aqi`,`aqiTime`,`pm25`,`pm10`) " +
                    "VALUES (1,'Hà Nội',21.03,105.85,1234567890,'Asia/Ho_Chi_Minh','2026-12-25T10:00',24.5,26.0," +
                    "70,8.0,1,3.0,1,NULL,NULL,NULL,NULL)"
            )
        }
        val opened = openWithMigrations()
        val cache = opened.weather().cache()
        assertEquals("Hà Nội", cache?.placeName)
        assertEquals(24.5, cache?.temperature ?: 0.0, 0.001)
        val inserted = opened.events().insert(
            EventEntity(
                title = "Kiểm tra schema 4",
                note = "",
                lunar = true,
                year = 2025,
                month = 8,
                day = 15,
                leap = false,
                repeatRule = "YEARLY",
                reminderDaysBefore = 1
            )
        )
        assertTrue(inserted > 0L)
    }

    @Test
    fun migratesFromSchemaThreeKeepingEventsAndAddingReminderColumn() = runBlocking {
        createRawDatabase(3, listOf(holidaysTable) + weatherTables + eventsV3Table) { raw ->
            raw.execSQL(
                "INSERT INTO `events` (`title`,`note`,`lunar`,`year`,`month`,`day`,`leap`,`repeatRule`) " +
                    "VALUES ('Giỗ ông',0,1,2025,8,15,0,'YEARLY')"
            )
        }
        val opened = openWithMigrations()
        val loaded = opened.events().all().single()
        assertEquals("Giỗ ông", loaded.title)
        assertNull(loaded.reminderDaysBefore)
        opened.events().update(loaded.copy(reminderDaysBefore = 3))
        assertEquals(3, opened.events().all().single().reminderDaysBefore)
        assertEquals(1, opened.events().observeAll().first().size)
    }
}
