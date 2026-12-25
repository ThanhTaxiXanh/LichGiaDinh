package vn.lichgiadinh.calendar.weather

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class Place(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

data class CurrentWeather(
    val time: LocalDateTime?,
    val temperature: Double,
    val apparentTemperature: Double?,
    val humidity: Int?,
    val windSpeed: Double?,
    val weatherCode: Int,
    val uvIndex: Double?,
    val isDay: Boolean?
)

data class WeatherDay(
    val date: LocalDate,
    val weatherCode: Int,
    val tempMax: Double,
    val tempMin: Double,
    val uvMax: Double?
)

data class WeatherHour(
    val time: LocalDateTime,
    val temperature: Double,
    val weatherCode: Int,
    val precipitationProbability: Int?,
    val uvIndex: Double?
)

data class AirQuality(
    val aqi: Int,
    val time: LocalDateTime?,
    val pm25: Double?,
    val pm10: Double?
) {
    val category: String get() = aqiCategory(aqi)
}

data class WeatherSnapshot(
    val place: Place,
    val fetchedAtMillis: Long,
    val timezone: String,
    val current: CurrentWeather,
    val days: List<WeatherDay>,
    val hours: List<WeatherHour>,
    val air: AirQuality?
) {
    val today: WeatherDay?
        get() {
            val date = current.time?.toLocalDate()
            return date?.let { target -> days.firstOrNull { it.date == target } } ?: days.firstOrNull()
        }

    fun upcomingHours(limit: Int = 24): List<WeatherHour> {
        val start = current.time?.truncatedTo(ChronoUnit.HOURS)
        return if (start == null) {
            hours.take(limit)
        } else {
            hours.filter { !it.time.isBefore(start) }.take(limit)
        }
    }
}

data class ForecastData(
    val timezone: String,
    val current: CurrentWeather,
    val days: List<WeatherDay>,
    val hours: List<WeatherHour>
)

data class AirQualityData(
    val aqi: Int,
    val time: LocalDateTime?,
    val pm25: Double?,
    val pm10: Double?
)

data class WeatherFetchResult(
    val snapshot: WeatherSnapshot,
    val cacheSaved: Boolean
)

sealed class WeatherException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class Network(cause: Throwable) : WeatherException("Không có kết nối mạng.", cause)
    class Api(message: String) : WeatherException(message)
    class PlaceNotFound : WeatherException("Không tìm thấy địa điểm.")
    class InvalidInput(message: String) : WeatherException(message)
}

interface WeatherRemote {
    suspend fun forecast(latitude: Double, longitude: Double): ForecastData
    suspend fun airQuality(latitude: Double, longitude: Double): AirQualityData?
    suspend fun searchPlace(query: String): Place
}

enum class WeatherGlyphKind {
    SUN,
    PARTLY_CLOUDY,
    CLOUD,
    FOG,
    RAIN,
    SNOW,
    STORM,
    UNKNOWN
}

fun weatherDescription(code: Int): String = when (code) {
    0 -> "Trời quang"
    1 -> "Ít mây"
    2 -> "Có mây"
    3 -> "Nhiều mây"
    45, 48 -> "Sương mù"
    51 -> "Mưa phùn nhẹ"
    53 -> "Mưa phùn vừa"
    55 -> "Mưa phùn dày"
    56, 57 -> "Mưa phùn đóng băng"
    61 -> "Mưa nhỏ"
    63 -> "Mưa vừa"
    65 -> "Mưa to"
    66, 67 -> "Mưa đóng băng"
    71 -> "Tuyết rơi nhẹ"
    73 -> "Tuyết rơi vừa"
    75 -> "Tuyết rơi dày"
    77 -> "Hạt tuyết"
    80 -> "Mưa rào nhẹ"
    81 -> "Mưa rào vừa"
    82 -> "Mưa rào lớn"
    85 -> "Mưa tuyết nhẹ"
    86 -> "Mưa tuyết lớn"
    95 -> "Giông"
    96 -> "Giông kèm mưa đá nhẹ"
    97 -> "Giông mạnh"
    99 -> "Giông kèm mưa đá lớn"
    else -> "Không xác định"
}

fun weatherGlyphKind(code: Int): WeatherGlyphKind = when (code) {
    0 -> WeatherGlyphKind.SUN
    1, 2 -> WeatherGlyphKind.PARTLY_CLOUDY
    3 -> WeatherGlyphKind.CLOUD
    45, 48 -> WeatherGlyphKind.FOG
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherGlyphKind.RAIN
    71, 73, 75, 77, 85, 86 -> WeatherGlyphKind.SNOW
    95, 96, 97, 99 -> WeatherGlyphKind.STORM
    else -> WeatherGlyphKind.UNKNOWN
}

fun aqiCategory(aqi: Int): String = when {
    aqi <= 50 -> "Tốt"
    aqi <= 100 -> "Trung bình"
    aqi <= 150 -> "Kém cho nhóm nhạy cảm"
    aqi <= 200 -> "Xấu"
    aqi <= 300 -> "Rất xấu"
    else -> "Nguy hại"
}

fun formatTemperature(value: Double): String = "${value.roundToInt()}°"

fun formatTemperatureC(value: Double): String = "${value.roundToInt()}°C"

fun formatOneDecimal(value: Double): String = ((value * 10).roundToInt() / 10.0).toString()

internal fun parseLocalDateTime(text: String?): LocalDateTime? {
    if (text.isNullOrBlank()) return null
    return try {
        LocalDateTime.parse(text)
    } catch (_: DateTimeParseException) {
        try {
            OffsetDateTime.parse(text).toLocalDateTime()
        } catch (_: DateTimeParseException) {
            null
        }
    }
}

internal fun parseLocalDate(text: String?): LocalDate? {
    if (text.isNullOrBlank()) return null
    return try {
        LocalDate.parse(text)
    } catch (_: DateTimeParseException) {
        null
    }
}
