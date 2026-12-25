package vn.lichgiadinh.calendar.weather

import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherRepositoryTest {
    private val fixedClock = Clock.fixed(Instant.parse("2026-12-25T07:00:00Z"), ZoneOffset.UTC)
    private val place = Place("Hà Nội", 21.0285, 105.8542)
    private val remote = FakeWeatherRemote()
    private val dao = FakeWeatherDao()
    private val repository = WeatherRepository(dao, remote, fixedClock)

    @Test fun fetchStoresForecastAndAirQualityAndReloadsFromCache() = runBlocking {
        val result = repository.fetch(place)
        assertTrue(result.cacheSaved)
        assertEquals(place, result.snapshot.place)
        assertEquals(fixedClock.millis(), result.snapshot.fetchedAtMillis)
        assertEquals(28.0, result.snapshot.current.temperature, 0.0)
        assertEquals(31.0, result.snapshot.today?.tempMax ?: 0.0, 0.0)
        assertEquals(85, result.snapshot.air?.aqi)
        assertEquals("Trung bình", result.snapshot.air?.category)

        val cached = repository.cached()
        assertNotNull(cached)
        assertEquals(result.snapshot, cached)
        assertEquals(2, cached?.days?.size)
        assertEquals(2, cached?.hours?.size)
        assertEquals("Asia/Ho_Chi_Minh", cached?.timezone)
    }

    @Test fun airQualityFailureKeepsWeatherWithoutInventingAqi() = runBlocking {
        remote.failAir = true
        val result = repository.fetch(place)
        assertTrue(result.cacheSaved)
        assertNull(result.snapshot.air)
        assertEquals(28.0, result.snapshot.current.temperature, 0.0)
        assertNull(repository.cached()?.air)
    }

    @Test fun networkFailureLeavesExistingCacheUntouched() = runBlocking {
        repository.fetch(place)
        val before = repository.cached()
        remote.failForecast = true
        var failure: Throwable? = null
        try {
            repository.fetch(place.copy(name = "Đà Nẵng"))
        } catch (error: Throwable) {
            failure = error
        }
        assertTrue(failure is WeatherException.Network)
        val after = repository.cached()
        assertEquals(before, after)
        assertEquals("Hà Nội", after?.place?.name)
    }

    @Test fun cacheWriteFailureStillReturnsFetchedSnapshot() = runBlocking {
        dao.failWrites = true
        val result = repository.fetch(place)
        assertFalse(result.cacheSaved)
        assertEquals(28.0, result.snapshot.current.temperature, 0.0)
        assertNull(repository.cached())
    }

    @Test fun invalidCoordinatesFailBeforeNetworkCall() = runBlocking {
        var failure: Throwable? = null
        try {
            repository.fetch(Place("Sai tọa độ", 91.0, 105.0))
        } catch (error: Throwable) {
            failure = error
        }
        assertTrue(failure is WeatherException.InvalidInput)
        assertEquals(0, remote.forecastCalls)
    }

    @Test fun blankPlaceNameGetsAnHonestFallbackLabel() = runBlocking {
        val result = repository.fetch(Place("   ", 21.0, 105.0))
        assertEquals("Vị trí đã chọn", result.snapshot.place.name)
    }

    private class FakeWeatherRemote : WeatherRemote {
        var failForecast = false
        var failAir = false
        var forecastCalls = 0

        override suspend fun forecast(latitude: Double, longitude: Double): ForecastData {
            forecastCalls += 1
            if (failForecast) throw WeatherException.Network(IOException("offline"))
            return ForecastData(
                timezone = "Asia/Ho_Chi_Minh",
                current = CurrentWeather(
                    time = LocalDateTime.of(2026, 12, 25, 14, 15),
                    temperature = 28.0,
                    apparentTemperature = 31.0,
                    humidity = 70,
                    windSpeed = 12.5,
                    weatherCode = 2,
                    uvIndex = 4.5,
                    isDay = true
                ),
                days = listOf(
                    WeatherDay(LocalDate.of(2026, 12, 25), 2, 31.0, 22.0, 6.0),
                    WeatherDay(LocalDate.of(2026, 12, 26), 61, 27.0, 20.0, 5.0)
                ),
                hours = listOf(
                    WeatherHour(LocalDateTime.of(2026, 12, 25, 14, 0), 28.0, 2, 20, 4.5),
                    WeatherHour(LocalDateTime.of(2026, 12, 25, 15, 0), 29.0, 2, 10, 4.8)
                )
            )
        }

        override suspend fun airQuality(latitude: Double, longitude: Double): AirQualityData? {
            if (failAir) throw WeatherException.Network(IOException("air offline"))
            return AirQualityData(
                aqi = 85,
                time = LocalDateTime.of(2026, 12, 25, 14, 0),
                pm25 = 30.2,
                pm10 = 52.0
            )
        }

        override suspend fun searchPlace(query: String): Place = Place("Hà Nội", 21.0285, 105.8542)
    }

    private class FakeWeatherDao : WeatherDao() {
        var failWrites = false
        private var cacheRow: WeatherCacheEntity? = null
        private var dayRows: List<WeatherDayEntity> = emptyList()
        private var hourRows: List<WeatherHourEntity> = emptyList()

        override suspend fun cache(): WeatherCacheEntity? = cacheRow

        override suspend fun days(): List<WeatherDayEntity> = dayRows

        override suspend fun hours(): List<WeatherHourEntity> = hourRows

        override suspend fun putCache(row: WeatherCacheEntity) {
            if (failWrites) throw IllegalStateException("disk full")
            cacheRow = row
        }

        override suspend fun putDays(rows: List<WeatherDayEntity>) {
            if (failWrites) throw IllegalStateException("disk full")
            dayRows = rows
        }

        override suspend fun putHours(rows: List<WeatherHourEntity>) {
            if (failWrites) throw IllegalStateException("disk full")
            hourRows = rows
        }

        override suspend fun clearDays() {
            if (failWrites) throw IllegalStateException("disk full")
            dayRows = emptyList()
        }

        override suspend fun clearHours() {
            if (failWrites) throw IllegalStateException("disk full")
            hourRows = emptyList()
        }
    }
}
