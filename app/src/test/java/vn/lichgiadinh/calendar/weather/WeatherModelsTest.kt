package vn.lichgiadinh.calendar.weather

import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherModelsTest {
    @Test fun mapsRepresentativeWmoCodesAndGlyphKinds() {
        assertEquals("Trời quang", weatherDescription(0))
        assertEquals("Mưa phùn nhẹ", weatherDescription(51))
        assertEquals("Mưa rào lớn", weatherDescription(82))
        assertEquals("Giông kèm mưa đá lớn", weatherDescription(99))
        assertEquals("Không xác định", weatherDescription(123))
        assertEquals(WeatherGlyphKind.SUN, weatherGlyphKind(0))
        assertEquals(WeatherGlyphKind.PARTLY_CLOUDY, weatherGlyphKind(2))
        assertEquals(WeatherGlyphKind.FOG, weatherGlyphKind(48))
        assertEquals(WeatherGlyphKind.RAIN, weatherGlyphKind(63))
        assertEquals(WeatherGlyphKind.SNOW, weatherGlyphKind(75))
        assertEquals(WeatherGlyphKind.STORM, weatherGlyphKind(95))
    }

    @Test fun usAqiCategoriesFollowOfficialBreakpoints() {
        assertEquals("Tốt", aqiCategory(0))
        assertEquals("Tốt", aqiCategory(50))
        assertEquals("Trung bình", aqiCategory(51))
        assertEquals("Trung bình", aqiCategory(100))
        assertEquals("Kém cho nhóm nhạy cảm", aqiCategory(101))
        assertEquals("Kém cho nhóm nhạy cảm", aqiCategory(150))
        assertEquals("Xấu", aqiCategory(151))
        assertEquals("Xấu", aqiCategory(200))
        assertEquals("Rất xấu", aqiCategory(201))
        assertEquals("Rất xấu", aqiCategory(300))
        assertEquals("Nguy hại", aqiCategory(301))
    }

    @Test fun upcomingHoursStartsAtCurrentHourAndHonorsLimit() {
        val snapshot = WeatherSnapshot(
            place = Place("Hà Nội", 21.0, 105.8),
            fetchedAtMillis = 0L,
            timezone = "Asia/Ho_Chi_Minh",
            current = CurrentWeather(
                time = LocalDateTime.of(2026, 12, 25, 14, 15),
                temperature = 28.0,
                apparentTemperature = 31.0,
                humidity = 70,
                windSpeed = 12.0,
                weatherCode = 2,
                uvIndex = 4.5,
                isDay = true
            ),
            days = listOf(WeatherDay(LocalDate.of(2026, 12, 25), 2, 31.0, 22.0, 6.0)),
            hours = listOf(
                WeatherHour(LocalDateTime.of(2026, 12, 25, 13, 0), 27.0, 2, null, null),
                WeatherHour(LocalDateTime.of(2026, 12, 25, 14, 0), 28.0, 2, 20, 4.5),
                WeatherHour(LocalDateTime.of(2026, 12, 25, 15, 0), 29.0, 2, 10, 4.8),
                WeatherHour(LocalDateTime.of(2026, 12, 25, 16, 0), 30.0, 2, 5, 5.0)
            ),
            air = null
        )
        val hours = snapshot.upcomingHours(2)
        assertEquals(listOf(14, 15), hours.map { it.time.hour })
        assertEquals(LocalDateTime.of(2026, 12, 25, 14, 0), hours.first().time)
    }

    @Test fun todayUsesCurrentDateWhenAvailable() {
        val currentDate = LocalDate.of(2026, 12, 26)
        val snapshot = WeatherSnapshot(
            place = Place("Hà Nội", 21.0, 105.8),
            fetchedAtMillis = 0L,
            timezone = "Asia/Ho_Chi_Minh",
            current = CurrentWeather(
                time = currentDate.atTime(8, 0),
                temperature = 20.0,
                apparentTemperature = null,
                humidity = null,
                windSpeed = null,
                weatherCode = 3,
                uvIndex = null,
                isDay = true
            ),
            days = listOf(
                WeatherDay(LocalDate.of(2026, 12, 25), 2, 31.0, 22.0, 6.0),
                WeatherDay(currentDate, 3, 24.0, 18.0, 3.0)
            ),
            hours = emptyList(),
            air = null
        )
        assertEquals(24.0, snapshot.today?.tempMax ?: 0.0, 0.0)
        assertTrue(snapshot.upcomingHours().isEmpty())
    }
}
