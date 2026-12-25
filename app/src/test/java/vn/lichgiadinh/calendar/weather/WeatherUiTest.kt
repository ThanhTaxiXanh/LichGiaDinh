package vn.lichgiadinh.calendar.weather

import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import vn.lichgiadinh.calendar.CalendarTheme

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WeatherUiTest {
    @get:Rule
    val compose = createComposeRule()

    private val snapshot = WeatherSnapshot(
        place = Place("Hà Nội", 21.0285, 105.8542),
        fetchedAtMillis = Instant.parse("2026-12-25T07:00:00Z").toEpochMilli(),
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
            WeatherHour(LocalDateTime.of(2026, 12, 25, 15, 0), 29.0, 61, 60, 4.8)
        ),
        air = AirQuality(
            aqi = 85,
            time = LocalDateTime.of(2026, 12, 25, 14, 0),
            pm25 = 30.2,
            pm10 = 52.0
        )
    )

    @Test
    fun emptyStatePromptsForPlaceWithoutFakeWeather() {
        compose.setContent {
            CalendarTheme {
                WeatherScreen(
                    state = WeatherUiState(loading = false),
                    onRefresh = {},
                    onSearch = {},
                    onUseLocation = {},
                    onLocationDenied = {}
                )
            }
        }
        compose.onNodeWithText("Chưa có dữ liệu thời tiết").assertExists()
        compose.onNodeWithText("Nhập tên địa điểm", substring = true).assertExists()
        compose.onNodeWithText("28°C").assertDoesNotExist()
        compose.onNodeWithText("Dự báo theo giờ").assertDoesNotExist()
    }

    @Test
    fun cachedSnapshotShowsAllWeatherMetricsAndOfflineState() {
        compose.setContent {
            CalendarTheme {
                WeatherScreen(
                    state = WeatherUiState(
                        loading = false,
                        snapshot = snapshot,
                        offline = true,
                        message = "Không có kết nối mạng. Đang hiển thị dữ liệu đã lưu."
                    ),
                    onRefresh = {},
                    onSearch = {},
                    onUseLocation = {},
                    onLocationDenied = {}
                )
            }
        }
        compose.onNodeWithText("Hà Nội").assertExists()
        compose.onNodeWithText("28°C").assertExists()
        compose.onNodeWithText("Cảm giác như 31°C").assertExists()
        compose.onNodeWithText("Cao 31°C · Thấp 22°C").assertExists()
        compose.onNodeWithText("Độ ẩm").assertExists()
        compose.onNodeWithText("70%").assertExists()
        compose.onNodeWithText("Gió").assertExists()
        compose.onNodeWithText("13 km/h").assertExists()
        compose.onNodeWithText("UV").assertExists()
        compose.onNodeWithText("4.5").assertExists()
        compose.onNodeWithText("AQI").assertExists()
        compose.onNodeWithText("85 · Trung bình").assertExists()
        compose.onNodeWithText("Cập nhật lúc 14:00 25/12/2026").assertExists()
        compose.onNodeWithText("Không có kết nối mạng. Đang hiển thị dữ liệu đã lưu.").assertExists()
        compose.onNodeWithText("Dự báo theo giờ").assertExists()
        compose.onNodeWithText("Dự báo nhiều ngày").assertExists()
        compose.onNodeWithText("Hôm nay").assertExists()
        compose.onNodeWithText("Open-Meteo", substring = true).assertExists()
    }

    @Test
    fun refreshAndSearchControlsSendUserActions() {
        var refreshed = 0
        var searched = ""
        compose.setContent {
            CalendarTheme {
                WeatherScreen(
                    state = WeatherUiState(loading = false, snapshot = snapshot),
                    onRefresh = { refreshed += 1 },
                    onSearch = { searched = it },
                    onUseLocation = {},
                    onLocationDenied = {}
                )
            }
        }
        compose.onNodeWithContentDescription("Làm mới").performClick()
        assertEquals(1, refreshed)
        compose.onNode(hasSetTextAction()).performTextInput("Đà Nẵng")
        compose.onNodeWithText("Tìm").performClick()
        assertEquals("Đà Nẵng", searched)
    }

    @Test
    fun cachedErrorOffersRetryAndKeepsSnapshotVisible() {
        var refreshed = 0
        compose.setContent {
            CalendarTheme {
                WeatherScreen(
                    state = WeatherUiState(
                        loading = false,
                        snapshot = snapshot,
                        offline = true,
                        message = "Không có kết nối mạng. Đang hiển thị dữ liệu đã lưu."
                    ),
                    onRefresh = { refreshed += 1 },
                    onSearch = {},
                    onUseLocation = {},
                    onLocationDenied = {}
                )
            }
        }
        compose.onNodeWithText("Thử lại").performClick()
        assertEquals(1, refreshed)
        compose.onNodeWithText("Hà Nội").assertExists()
        compose.onNodeWithText("28°C").assertExists()
    }

    @Test
    fun todaySummaryCardShowsTemperatureAqiOfflineAndOpensWeather() {
        var opened = 0
        compose.setContent {
            CalendarTheme {
                WeatherSummaryCard(
                    state = WeatherUiState(loading = false, snapshot = snapshot, offline = true),
                    openWeather = { opened += 1 }
                )
            }
        }
        compose.onNodeWithText("Hà Nội").assertExists()
        compose.onNodeWithText("28°").assertExists()
        compose.onNodeWithText("Có mây").assertExists()
        compose.onNodeWithText("Cao 31° · Thấp 22°").assertExists()
        compose.onNodeWithText("AQI 85 · Trung bình").assertExists()
        compose.onNodeWithText("Cập nhật lúc 14:00 25/12/2026", substring = true).assertExists()
        compose.onNodeWithText("Ngoại tuyến", substring = true).assertExists()
        compose.onNodeWithText("Mở thời tiết").performClick()
        assertEquals(1, opened)
    }

    @Test
    fun todaySummaryCardWithoutCacheExplainsHowToStart() {
        compose.setContent {
            CalendarTheme {
                WeatherSummaryCard(
                    state = WeatherUiState(loading = false),
                    openWeather = {}
                )
            }
        }
        compose.onNodeWithText("Chưa có dữ liệu thời tiết", substring = true).assertExists()
        compose.onNodeWithText("AQI", substring = true).assertDoesNotExist()
    }
}
