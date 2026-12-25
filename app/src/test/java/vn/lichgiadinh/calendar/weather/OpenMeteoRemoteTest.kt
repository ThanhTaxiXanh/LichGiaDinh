package vn.lichgiadinh.calendar.weather

import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class OpenMeteoRemoteTest {
    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun remote(maxAttempts: Int = 2, client: OkHttpClient = defaultHttpClient()) = OpenMeteoRemote(
        client = client,
        forecastBase = server.url("/forecast"),
        airBase = server.url("/air"),
        geoBase = server.url("/geo"),
        maxAttempts = maxAttempts,
        retryDelayMillis = 1L
    )

    @Test fun forecastParsesCurrentHourlyAndDailyValuesWithRequiredParameters() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody(FORECAST_JSON))
        val data = remote().forecast(21.0285, 105.8542)
        assertEquals("Asia/Ho_Chi_Minh", data.timezone)
        assertEquals(28.0, data.current.temperature, 0.0)
        assertEquals(31.0, data.current.apparentTemperature ?: 0.0, 0.0)
        assertEquals(70, data.current.humidity)
        assertEquals(12.5, data.current.windSpeed ?: 0.0, 0.0)
        assertEquals(2, data.current.weatherCode)
        assertEquals(4.5, data.current.uvIndex ?: 0.0, 0.0)
        assertEquals(true, data.current.isDay)
        assertEquals(2, data.days.size)
        assertEquals(31.0, data.days.first().tempMax, 0.0)
        assertEquals(6.0, data.days.first().uvMax ?: 0.0, 0.0)
        assertEquals(2, data.hours.size)
        assertEquals(20, data.hours.first().precipitationProbability)

        val request = server.takeRequest()
        assertEquals("/forecast", request.requestUrl?.encodedPath)
        assertEquals("21.02850", request.requestUrl?.queryParameter("latitude"))
        assertEquals("105.85420", request.requestUrl?.queryParameter("longitude"))
        assertEquals("auto", request.requestUrl?.queryParameter("timezone"))
        assertEquals("7", request.requestUrl?.queryParameter("forecast_days"))
        assertTrue(request.requestUrl?.queryParameter("current")?.contains("uv_index") == true)
    }

    @Test fun airQualityReadsUsAqiAndReturnsNullWhenValueMissing() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody(AIR_JSON))
        val air = remote().airQuality(21.0285, 105.8542)
        assertNotNull(air)
        assertEquals(85, air?.aqi)
        assertEquals(30.2, air?.pm25 ?: 0.0, 0.0)
        val request = server.takeRequest()
        assertEquals("/air", request.requestUrl?.encodedPath)
        assertEquals("us_aqi,pm2_5,pm10", request.requestUrl?.queryParameter("current"))

        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"current":{"time":"2026-12-25T14:00","us_aqi":null}}"""))
        assertNull(remote().airQuality(21.0285, 105.8542))
    }

    @Test fun searchPlaceReturnsNamedFirstResultAndRejectsBlankQueryLocally() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody(SEARCH_JSON))
        val place = remote().searchPlace(" Hà Nội ")
        assertEquals("Hà Nội, Việt Nam", place.name)
        assertEquals(21.0285, place.latitude, 0.0)
        assertEquals(105.8542, place.longitude, 0.0)
        val request = server.takeRequest()
        assertEquals("/geo", request.requestUrl?.encodedPath)
        assertEquals("Hà Nội", request.requestUrl?.queryParameter("name"))

        var blankFailure: Throwable? = null
        try {
            remote().searchPlace("   ")
        } catch (error: Throwable) {
            blankFailure = error
        }
        assertTrue(blankFailure is WeatherException.InvalidInput)
        assertEquals(1, server.requestCount)
    }

    @Test fun searchPlaceWithoutResultsRaisesPlaceNotFound() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"generationtime_ms":0.1}"""))
        var failure: Throwable? = null
        try {
            remote().searchPlace("Không có nơi này")
        } catch (error: Throwable) {
            failure = error
        }
        assertTrue(failure is WeatherException.PlaceNotFound)
    }

    @Test fun retryableServerErrorIsRetriedOnceAndThenSucceeds() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(503))
        server.enqueue(MockResponse().setResponseCode(200).setBody(FORECAST_JSON))
        val data = remote(maxAttempts = 2).forecast(21.0, 105.0)
        assertEquals(28.0, data.current.temperature, 0.0)
        assertEquals(2, server.requestCount)
    }

    @Test fun badRequestIsNotRetried() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(400).setBody("""{"error":true,"reason":"bad"}"""))
        var failure: Throwable? = null
        try {
            remote(maxAttempts = 2).forecast(21.0, 105.0)
        } catch (error: Throwable) {
            failure = error
        }
        assertTrue(failure is WeatherException.Api)
        assertTrue(failure?.message?.contains("400") == true)
        assertEquals(1, server.requestCount)
    }

    @Test fun timeoutIsMappedToNetworkFailureAfterLimitedAttempts() = runBlocking {
        val fastClient = OkHttpClient.Builder()
            .connectTimeout(200, TimeUnit.MILLISECONDS)
            .readTimeout(150, TimeUnit.MILLISECONDS)
            .callTimeout(600, TimeUnit.MILLISECONDS)
            .retryOnConnectionFailure(false)
            .build()
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))
        var failure: Throwable? = null
        try {
            remote(maxAttempts = 1, client = fastClient).forecast(21.0, 105.0)
        } catch (error: Throwable) {
            failure = error
        }
        assertTrue(failure is WeatherException.Network)
        assertNotNull(failure?.cause)
        assertEquals(1, server.requestCount)
    }

    @Test fun malformedJsonFailsAsApiError() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("<html>oops</html>"))
        var failure: Throwable? = null
        try {
            remote().forecast(21.0, 105.0)
        } catch (error: Throwable) {
            failure = error
        }
        assertTrue(failure is WeatherException.Api)
    }

    private companion object {
        val FORECAST_JSON = """
            {
              "latitude": 21.0,
              "longitude": 105.8,
              "timezone": "Asia/Ho_Chi_Minh",
              "current": {
                "time": "2026-12-25T14:15",
                "temperature_2m": 28.0,
                "relative_humidity_2m": 70,
                "apparent_temperature": 31.0,
                "is_day": 1,
                "weather_code": 2,
                "wind_speed_10m": 12.5,
                "uv_index": 4.5
              },
              "hourly": {
                "time": ["2026-12-25T14:00", "2026-12-25T15:00"],
                "temperature_2m": [28.0, 29.0],
                "weather_code": [2, 61],
                "precipitation_probability": [20, 60],
                "uv_index": [4.5, 4.8]
              },
              "daily": {
                "time": ["2026-12-25", "2026-12-26"],
                "weather_code": [2, 61],
                "temperature_2m_max": [31.0, 27.0],
                "temperature_2m_min": [22.0, 20.0],
                "uv_index_max": [6.0, 5.0]
              }
            }
        """.trimIndent()

        val AIR_JSON = """
            {
              "timezone": "Asia/Ho_Chi_Minh",
              "current": {
                "time": "2026-12-25T14:00",
                "us_aqi": 85,
                "pm2_5": 30.2,
                "pm10": 52.0
              }
            }
        """.trimIndent()

        val SEARCH_JSON = """
            {
              "results": [
                {
                  "name": "Hà Nội",
                  "admin1": "Hà Nội",
                  "country": "Việt Nam",
                  "latitude": 21.0285,
                  "longitude": 105.8542
                }
              ]
            }
        """.trimIndent()
    }
}
