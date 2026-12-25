package vn.lichgiadinh.calendar.weather

import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

internal fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(8, TimeUnit.SECONDS)
    .readTimeout(10, TimeUnit.SECONDS)
    .callTimeout(15, TimeUnit.SECONDS)
    .retryOnConnectionFailure(false)
    .build()

internal class OpenMeteoRemote(
    private val client: OkHttpClient = defaultHttpClient(),
    private val forecastBase: HttpUrl = "https://api.open-meteo.com/v1/forecast".toHttpUrl(),
    private val airBase: HttpUrl = "https://air-quality-api.open-meteo.com/v1/air-quality".toHttpUrl(),
    private val geoBase: HttpUrl = "https://geocoding-api.open-meteo.com/v1/search".toHttpUrl(),
    private val maxAttempts: Int = 2,
    private val retryDelayMillis: Long = 300L
) : WeatherRemote {
    private val json = Json { ignoreUnknownKeys = true }

    init {
        require(maxAttempts >= 1) { "maxAttempts must be at least 1" }
    }

    override suspend fun forecast(latitude: Double, longitude: Double): ForecastData {
        val url = forecastBase.newBuilder()
            .addQueryParameter("latitude", coordinate(latitude))
            .addQueryParameter("longitude", coordinate(longitude))
            .addQueryParameter(
                "current",
                "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m,uv_index"
            )
            .addQueryParameter("hourly", "temperature_2m,weather_code,precipitation_probability,uv_index")
            .addQueryParameter("daily", "weather_code,temperature_2m_max,temperature_2m_min,uv_index_max")
            .addQueryParameter("timezone", "auto")
            .addQueryParameter("forecast_days", "7")
            .addQueryParameter("temperature_unit", "celsius")
            .addQueryParameter("wind_speed_unit", "kmh")
            .build()
        val root = getJson(url)
        val currentObject = root["current"].asObject()
            ?: throw WeatherException.Api("Không có dữ liệu thời tiết hiện tại.")
        val temperature = currentObject["temperature_2m"].number()
            ?: throw WeatherException.Api("Không có nhiệt độ hiện tại.")
        val weatherCode = currentObject["weather_code"].integer()
            ?: throw WeatherException.Api("Không có trạng thái thời tiết hiện tại.")
        val current = CurrentWeather(
            time = parseLocalDateTime(currentObject["time"].text()),
            temperature = temperature,
            apparentTemperature = currentObject["apparent_temperature"].number(),
            humidity = currentObject["relative_humidity_2m"].integer(),
            windSpeed = currentObject["wind_speed_10m"].number(),
            weatherCode = weatherCode,
            uvIndex = currentObject["uv_index"].number(),
            isDay = currentObject["is_day"].integer()?.let { it != 0 }
        )
        return ForecastData(
            timezone = root["timezone"].text() ?: "UTC",
            current = current,
            days = parseDays(root["daily"]),
            hours = parseHours(root["hourly"])
        )
    }

    override suspend fun airQuality(latitude: Double, longitude: Double): AirQualityData? {
        val url = airBase.newBuilder()
            .addQueryParameter("latitude", coordinate(latitude))
            .addQueryParameter("longitude", coordinate(longitude))
            .addQueryParameter("current", "us_aqi,pm2_5,pm10")
            .addQueryParameter("timezone", "auto")
            .build()
        val root = getJson(url)
        val current = root["current"].asObject() ?: return null
        val aqi = current["us_aqi"].integer() ?: return null
        return AirQualityData(
            aqi = aqi,
            time = parseLocalDateTime(current["time"].text()),
            pm25 = current["pm2_5"].number(),
            pm10 = current["pm10"].number()
        )
    }

    override suspend fun searchPlace(query: String): Place {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) throw WeatherException.InvalidInput("Nhập tên địa điểm cần tìm.")
        val url = geoBase.newBuilder()
            .addQueryParameter("name", trimmed)
            .addQueryParameter("count", "1")
            .addQueryParameter("language", "vi")
            .addQueryParameter("format", "json")
            .build()
        val root = getJson(url)
        val result = root["results"].asArray()?.firstOrNull().asObject()
            ?: throw WeatherException.PlaceNotFound()
        val latitude = result["latitude"].number() ?: throw WeatherException.PlaceNotFound()
        val longitude = result["longitude"].number() ?: throw WeatherException.PlaceNotFound()
        val name = listOfNotNull(
            result["name"].text(),
            result["admin1"].text(),
            result["country"].text()
        ).map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .joinToString(", ")
            .ifBlank { "Không rõ tên địa điểm" }
        return Place(name, latitude, longitude)
    }

    private fun parseDays(element: JsonElement?): List<WeatherDay> {
        val daily = element.asObject() ?: return emptyList()
        val dates = daily["time"].asArray() ?: return emptyList()
        val codes = daily["weather_code"].asArray() ?: return emptyList()
        val highs = daily["temperature_2m_max"].asArray() ?: return emptyList()
        val lows = daily["temperature_2m_min"].asArray() ?: return emptyList()
        val uvs = daily["uv_index_max"].asArray()
        return dates.mapIndexedNotNull { index, dateElement ->
            val date = parseLocalDate(dateElement.text()) ?: return@mapIndexedNotNull null
            val code = codes.getOrNull(index).integer() ?: return@mapIndexedNotNull null
            val high = highs.getOrNull(index).number() ?: return@mapIndexedNotNull null
            val low = lows.getOrNull(index).number() ?: return@mapIndexedNotNull null
            WeatherDay(date, code, high, low, uvs?.getOrNull(index).number())
        }
    }

    private fun parseHours(element: JsonElement?): List<WeatherHour> {
        val hourly = element.asObject() ?: return emptyList()
        val times = hourly["time"].asArray() ?: return emptyList()
        val temperatures = hourly["temperature_2m"].asArray() ?: return emptyList()
        val codes = hourly["weather_code"].asArray() ?: return emptyList()
        val rain = hourly["precipitation_probability"].asArray()
        val uvs = hourly["uv_index"].asArray()
        return times.mapIndexedNotNull { index, timeElement ->
            val time = parseLocalDateTime(timeElement.text()) ?: return@mapIndexedNotNull null
            val temperature = temperatures.getOrNull(index).number() ?: return@mapIndexedNotNull null
            val code = codes.getOrNull(index).integer() ?: return@mapIndexedNotNull null
            WeatherHour(
                time = time,
                temperature = temperature,
                weatherCode = code,
                precipitationProbability = rain?.getOrNull(index).integer(),
                uvIndex = uvs?.getOrNull(index).number()
            )
        }
    }

    private suspend fun getJson(url: HttpUrl): JsonObject {
        var lastNetwork: IOException? = null
        var attempt = 0
        while (attempt < maxAttempts) {
            attempt += 1
            try {
                val body = executeOnce(url)
                val root = try {
                    json.parseToJsonElement(body) as? JsonObject
                } catch (_: Exception) {
                    null
                } ?: throw WeatherException.Api("Phản hồi thời tiết không hợp lệ.")
                if (root["error"].text() == "true") {
                    val reason = root["reason"].text()
                    throw WeatherException.Api(reason ?: "Máy chủ thời tiết báo lỗi.")
                }
                return root
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (status: HttpStatusException) {
                val retryable = status.code == 429 || status.code in 500..599
                if (retryable && attempt < maxAttempts) {
                    delay(retryDelayMillis)
                } else {
                    throw WeatherException.Api(
                        if (status.code == 429) "Dịch vụ thời tiết đang giới hạn truy cập. Thử lại sau."
                        else "Dịch vụ thời tiết báo lỗi (${status.code})."
                    )
                }
            } catch (network: IOException) {
                lastNetwork = network
                if (attempt < maxAttempts) {
                    delay(retryDelayMillis)
                } else {
                    throw WeatherException.Network(network)
                }
            }
        }
        throw WeatherException.Network(lastNetwork ?: IOException("Không có phản hồi."))
    }

    private suspend fun executeOnce(url: HttpUrl): String = suspendCancellableCoroutine { continuation ->
        val call = client.newCall(
            Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", "LichGiaDinh/0.10.0 (Android)")
                .build()
        )
        continuation.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (continuation.isActive) {
                    continuation.resumeWith(Result.failure(e))
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { received ->
                    val body = received.body?.string().orEmpty()
                    if (continuation.isActive) {
                        if (received.isSuccessful) {
                            continuation.resumeWith(Result.success(body))
                        } else {
                            continuation.resumeWith(Result.failure(HttpStatusException(received.code)))
                        }
                    }
                }
            }
        })
    }

    private fun coordinate(value: Double): String = String.format(Locale.ROOT, "%.5f", value)
}

private class HttpStatusException(val code: Int) : IOException("HTTP $code")

private fun JsonElement?.asObject(): JsonObject? = this as? JsonObject

private fun JsonElement?.asArray(): JsonArray? = this as? JsonArray

private fun JsonElement?.text(): String? {
    val primitive = this as? JsonPrimitive ?: return null
    if (primitive === JsonNull) return null
    return primitive.content
}

private fun JsonElement?.number(): Double? {
    val value = text()?.toDoubleOrNull() ?: return null
    return value.takeIf { it.isFinite() }
}

private fun JsonElement?.integer(): Int? = number()?.roundToInt()
