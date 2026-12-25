package vn.lichgiadinh.calendar.weather

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import java.time.Clock
import kotlinx.coroutines.CancellationException

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val id: Int = 1,
    val placeName: String,
    val latitude: Double,
    val longitude: Double,
    val fetchedAtMillis: Long,
    val timezone: String,
    val currentTime: String?,
    val temperature: Double,
    val apparentTemperature: Double?,
    val humidity: Int?,
    val windSpeed: Double?,
    val weatherCode: Int,
    val uvIndex: Double?,
    val isDay: Boolean?,
    val aqi: Int?,
    val aqiTime: String?,
    val pm25: Double?,
    val pm10: Double?
)

@Entity(tableName = "weather_days", primaryKeys = ["cacheId", "date"])
data class WeatherDayEntity(
    val cacheId: Int = 1,
    val date: String,
    val weatherCode: Int,
    val tempMax: Double,
    val tempMin: Double,
    val uvMax: Double?
)

@Entity(tableName = "weather_hours", primaryKeys = ["cacheId", "time"])
data class WeatherHourEntity(
    val cacheId: Int = 1,
    val time: String,
    val temperature: Double,
    val weatherCode: Int,
    val precipitationProbability: Int?,
    val uvIndex: Double?
)

@Dao
abstract class WeatherDao {
    @Query("SELECT * FROM weather_cache WHERE id = 1")
    abstract suspend fun cache(): WeatherCacheEntity?

    @Query("SELECT * FROM weather_days WHERE cacheId = 1 ORDER BY date")
    abstract suspend fun days(): List<WeatherDayEntity>

    @Query("SELECT * FROM weather_hours WHERE cacheId = 1 ORDER BY time")
    abstract suspend fun hours(): List<WeatherHourEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun putCache(row: WeatherCacheEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun putDays(rows: List<WeatherDayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun putHours(rows: List<WeatherHourEntity>)

    @Query("DELETE FROM weather_days WHERE cacheId = 1")
    abstract suspend fun clearDays()

    @Query("DELETE FROM weather_hours WHERE cacheId = 1")
    abstract suspend fun clearHours()

    @Transaction
    open suspend fun replace(
        cacheRow: WeatherCacheEntity,
        dayRows: List<WeatherDayEntity>,
        hourRows: List<WeatherHourEntity>
    ) {
        clearDays()
        clearHours()
        putCache(cacheRow)
        if (dayRows.isNotEmpty()) putDays(dayRows)
        if (hourRows.isNotEmpty()) putHours(hourRows)
    }
}

class WeatherRepository(
    private val dao: WeatherDao,
    private val remote: WeatherRemote,
    private val clock: Clock
) {
    suspend fun cached(): WeatherSnapshot? {
        val row = dao.cache() ?: return null
        val days = dao.days().mapNotNull { stored ->
            val date = parseLocalDate(stored.date) ?: return@mapNotNull null
            WeatherDay(date, stored.weatherCode, stored.tempMax, stored.tempMin, stored.uvMax)
        }
        val hours = dao.hours().mapNotNull { stored ->
            val time = parseLocalDateTime(stored.time) ?: return@mapNotNull null
            WeatherHour(
                time,
                stored.temperature,
                stored.weatherCode,
                stored.precipitationProbability,
                stored.uvIndex
            )
        }
        return WeatherSnapshot(
            place = Place(row.placeName, row.latitude, row.longitude),
            fetchedAtMillis = row.fetchedAtMillis,
            timezone = row.timezone,
            current = CurrentWeather(
                time = parseLocalDateTime(row.currentTime),
                temperature = row.temperature,
                apparentTemperature = row.apparentTemperature,
                humidity = row.humidity,
                windSpeed = row.windSpeed,
                weatherCode = row.weatherCode,
                uvIndex = row.uvIndex,
                isDay = row.isDay
            ),
            days = days,
            hours = hours,
            air = row.aqi?.let { aqi ->
                AirQuality(
                    aqi = aqi,
                    time = parseLocalDateTime(row.aqiTime),
                    pm25 = row.pm25,
                    pm10 = row.pm10
                )
            }
        )
    }

    suspend fun fetch(place: Place): WeatherFetchResult {
        validate(place)
        val cleanPlace = place.copy(name = place.name.trim().ifBlank { "Vị trí đã chọn" })
        val forecast = remote.forecast(cleanPlace.latitude, cleanPlace.longitude)
        val air = try {
            remote.airQuality(cleanPlace.latitude, cleanPlace.longitude)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
        val snapshot = WeatherSnapshot(
            place = cleanPlace,
            fetchedAtMillis = clock.millis(),
            timezone = forecast.timezone,
            current = forecast.current,
            days = forecast.days,
            hours = forecast.hours,
            air = air?.let { AirQuality(it.aqi, it.time, it.pm25, it.pm10) }
        )
        val saved = try {
            dao.replace(
                cacheRow = snapshot.toCacheEntity(),
                dayRows = snapshot.days.map { day ->
                    WeatherDayEntity(
                        date = day.date.toString(),
                        weatherCode = day.weatherCode,
                        tempMax = day.tempMax,
                        tempMin = day.tempMin,
                        uvMax = day.uvMax
                    )
                },
                hourRows = snapshot.hours.map { hour ->
                    WeatherHourEntity(
                        time = hour.time.toString(),
                        temperature = hour.temperature,
                        weatherCode = hour.weatherCode,
                        precipitationProbability = hour.precipitationProbability,
                        uvIndex = hour.uvIndex
                    )
                }
            )
            true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }
        return WeatherFetchResult(snapshot, saved)
    }

    suspend fun resolvePlace(query: String): Place = remote.searchPlace(query)

    private fun validate(place: Place) {
        if (!place.latitude.isFinite() || !place.longitude.isFinite() ||
            place.latitude !in -90.0..90.0 || place.longitude !in -180.0..180.0
        ) {
            throw WeatherException.InvalidInput("Tọa độ địa điểm không hợp lệ.")
        }
    }
}

private fun WeatherSnapshot.toCacheEntity() = WeatherCacheEntity(
    placeName = place.name,
    latitude = place.latitude,
    longitude = place.longitude,
    fetchedAtMillis = fetchedAtMillis,
    timezone = timezone,
    currentTime = current.time?.toString(),
    temperature = current.temperature,
    apparentTemperature = current.apparentTemperature,
    humidity = current.humidity,
    windSpeed = current.windSpeed,
    weatherCode = current.weatherCode,
    uvIndex = current.uvIndex,
    isDay = current.isDay,
    aqi = air?.aqi,
    aqiTime = air?.time?.toString(),
    pm25 = air?.pm25,
    pm10 = air?.pm10
)
