package vn.lichgiadinh.calendar

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.io.IOException
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import vn.lichgiadinh.calendar.events.EventDao
import vn.lichgiadinh.calendar.events.EventEntity
import vn.lichgiadinh.calendar.weather.WeatherCacheEntity
import vn.lichgiadinh.calendar.weather.WeatherDao
import vn.lichgiadinh.calendar.weather.WeatherDayEntity
import vn.lichgiadinh.calendar.weather.WeatherHourEntity

val Context.calendarStore by preferencesDataStore("calendar")

@Entity(tableName = "holidays")
data class Holiday(
    @PrimaryKey val id: String,
    val lunar: Boolean,
    val month: Int,
    val day: Int,
    val title: String
)

@Dao
interface HolidayDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun seed(rows: List<Holiday>)

    @Query("SELECT * FROM holidays ORDER BY id")
    suspend fun all(): List<Holiday>
}

@Database(
    entities = [
        Holiday::class,
        WeatherCacheEntity::class,
        WeatherDayEntity::class,
        WeatherHourEntity::class,
        EventEntity::class
    ],
    version = 4
)
abstract class CalendarDatabase : RoomDatabase() {
    abstract fun holidays(): HolidayDao
    abstract fun weather(): WeatherDao
    abstract fun events(): EventDao
}

val MIGRATION_1_2: Migration = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `weather_cache` (" +
                "`id` INTEGER NOT NULL, `placeName` TEXT NOT NULL, `latitude` REAL NOT NULL, " +
                "`longitude` REAL NOT NULL, `fetchedAtMillis` INTEGER NOT NULL, `timezone` TEXT NOT NULL, " +
                "`currentTime` TEXT, `temperature` REAL NOT NULL, `apparentTemperature` REAL, " +
                "`humidity` INTEGER, `windSpeed` REAL, `weatherCode` INTEGER NOT NULL, `uvIndex` REAL, " +
                "`isDay` INTEGER, `aqi` INTEGER, `aqiTime` TEXT, `pm25` REAL, `pm10` REAL, PRIMARY KEY(`id`))"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `weather_days` (`cacheId` INTEGER NOT NULL, `date` TEXT NOT NULL, " +
                "`weatherCode` INTEGER NOT NULL, `tempMax` REAL NOT NULL, `tempMin` REAL NOT NULL, " +
                "`uvMax` REAL, PRIMARY KEY(`cacheId`, `date`))"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `weather_hours` (`cacheId` INTEGER NOT NULL, `time` TEXT NOT NULL, " +
                "`temperature` REAL NOT NULL, `weatherCode` INTEGER NOT NULL, " +
                "`precipitationProbability` INTEGER, `uvIndex` REAL, PRIMARY KEY(`cacheId`, `time`))"
        )
    }
}

val MIGRATION_2_3: Migration = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`title` TEXT NOT NULL, `note` TEXT NOT NULL, `lunar` INTEGER NOT NULL, " +
                "`year` INTEGER NOT NULL, `month` INTEGER NOT NULL, `day` INTEGER NOT NULL, " +
                "`leap` INTEGER NOT NULL, `repeatRule` TEXT NOT NULL)"
        )
    }
}

val MIGRATION_3_4: Migration = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `events` ADD COLUMN `reminderDaysBefore` INTEGER")
    }
}

internal val bundledHolidays = listOf(
    Holiday("new-year", false, 1, 1, "Tết Dương lịch"),
    Holiday("reunification", false, 4, 30, "Ngày Thống nhất đất nước"),
    Holiday("labour", false, 5, 1, "Ngày Quốc tế Lao động"),
    Holiday("national", false, 9, 2, "Quốc khánh"),
    Holiday("tet", true, 1, 1, "Tết Nguyên đán"),
    Holiday("tet2", true, 1, 2, "Mùng 2 Tết"),
    Holiday("tet3", true, 1, 3, "Mùng 3 Tết"),
    Holiday("lantern", true, 1, 15, "Tết Nguyên tiêu"),
    Holiday("hung", true, 3, 10, "Giỗ Tổ Hùng Vương"),
    Holiday("doan-ngo", true, 5, 5, "Tết Đoan Ngọ"),
    Holiday("vu-lan", true, 7, 15, "Lễ Vu Lan"),
    Holiday("autumn", true, 8, 15, "Tết Trung thu"),
    Holiday("kitchen", true, 12, 23, "Ông Công ông Táo")
)

class CalendarRepository(
    private val dao: HolidayDao,
    private val store: DataStore<Preferences>,
    val clock: Clock
) {
    private val chosen = longPreferencesKey("last_day")
    private val opened = longPreferencesKey("opened_on")

    suspend fun holidays(): List<Holiday> {
        dao.seed(bundledHolidays)
        return dao.all()
    }

    suspend fun restore(today: LocalDate): Long? = try {
        val preferences = store.data.first()
        preferences[chosen]?.takeIf { preferences[opened] == today.toEpochDay() }
    } catch (_: IOException) {
        null
    }

    suspend fun save(selected: LocalDate, today: LocalDate) {
        store.edit {
            it[chosen] = selected.toEpochDay()
            it[opened] = today.toEpochDay()
        }
    }
}
