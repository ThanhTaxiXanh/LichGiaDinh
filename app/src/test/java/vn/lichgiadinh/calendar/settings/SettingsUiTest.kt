package vn.lichgiadinh.calendar.settings

import android.Manifest
import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import vn.lichgiadinh.astrology.AstrologyEngine
import vn.lichgiadinh.astrology.BirthInput
import vn.lichgiadinh.calendar.AppPalette
import vn.lichgiadinh.calendar.AppThemeMode
import vn.lichgiadinh.calendar.CalendarTheme

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsUiTest {
    @get:Rule
    val compose = createComposeRule()

    private val application get() = RuntimeEnvironment.getApplication() as Application

    @Test
    fun parseReminderTimeRejectsOutOfRangeAndInvalidValues() {
        assertEquals(8 to 0, parseReminderTime("08", "00"))
        assertEquals(23 to 59, parseReminderTime("23", "59"))
        assertEquals(0 to 0, parseReminderTime("0", "0"))
        assertNull(parseReminderTime("24", "00"))
        assertNull(parseReminderTime("12", "60"))
        assertNull(parseReminderTime("", "00"))
        assertNull(parseReminderTime("ab", "10"))
    }

    @Test
    fun deniedPermissionShowsExplanationAndTogglesAndTimeSaveForwardActions() {
        Shadows.shadowOf(application).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        var savedHour: Int? = null
        var savedMinute: Int? = null
        var firstDay: Boolean? = null
        var fullMoon: Boolean? = null
        var newYearEve: Boolean? = null
        compose.setContent {
            CalendarTheme {
                SettingsScreen(
                    state = SettingsUiState(loading = false),
                    actions = SettingsActions(
                        onTime = { h, m -> savedHour = h; savedMinute = m },
                        onFirstDay = { firstDay = it },
                        onFullMoon = { fullMoon = it },
                        onNewYearEve = { newYearEve = it }
                    )
                )
            }
        }
        compose.onNodeWithText("Cài đặt").assertExists()
        compose.onNodeWithText("Thông báo").assertExists()
        compose.onNodeWithText("08:00").assertExists()
        compose.onNodeWithText("Quyền thông báo: Chưa cấp").assertExists()
        compose.onNodeWithText("Cho phép thông báo").assertExists()
        compose.onNodeWithText("Từ Android 12", substring = true).assertExists()
        compose.onNodeWithTag("settings-time").performScrollTo().performClick()
        compose.onNodeWithText("Đổi giờ nhắc").assertExists()
        compose.onNodeWithText("Lưu").performClick()
        assertEquals(8, savedHour)
        assertEquals(0, savedMinute)
        compose.onNodeWithTag("settings-first-day").performScrollTo().performClick()
        assertEquals(true, firstDay)
        compose.onNodeWithTag("settings-full-moon").performScrollTo().performClick()
        assertEquals(true, fullMoon)
        compose.onNodeWithTag("settings-new-year-eve").performScrollTo().performClick()
        assertEquals(true, newYearEve)
    }

    @Test
    fun grantedPermissionShowsGrantedStatusWithoutPermissionButtons() {
        Shadows.shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        compose.setContent {
            CalendarTheme {
                SettingsScreen(
                    state = SettingsUiState(loading = false),
                    actions = SettingsActions()
                )
            }
        }
        compose.onNodeWithText("Quyền thông báo: Đã cấp").assertExists()
        compose.onNodeWithText("Cho phép thông báo").assertDoesNotExist()
    }

    @Test
    fun appearanceCalendarAndAboutControlsForwardCallbacksAndShowInfoDialogs() {
        val paletteState = mutableListOf<AppPalette>()
        val modeState = mutableListOf<AppThemeMode>()
        var lunarStyle: LunarMonthStyle? = null
        var weekStart: WeekStart? = null
        var timezone: CalendarTimezone? = null
        var language: AppLanguage? = null
        var startTab: StartTab? = null
        compose.setContent {
            CalendarTheme {
                SettingsScreen(
                    state = SettingsUiState(loading = false),
                    actions = SettingsActions(
                        onPalette = { paletteState.add(it) },
                        onThemeMode = { modeState.add(it) },
                        onLunarMonthStyle = { lunarStyle = it },
                        onWeekStart = { weekStart = it },
                        onTimezone = { timezone = it },
                        onLanguage = { language = it },
                        onStartTab = { startTab = it }
                    )
                )
            }
        }
        compose.onNodeWithTag("settings-palette-DO_SON").performScrollTo().performClick()
        assertEquals(AppPalette.DO_SON, paletteState.single())
        compose.onNodeWithTag("settings-theme-DARK").performScrollTo().performClick()
        assertEquals(AppThemeMode.DARK, modeState.single())
        compose.onNodeWithTag("settings-lunar-style-TRADITIONAL").performScrollTo().performClick()
        assertEquals(LunarMonthStyle.TRADITIONAL, lunarStyle)
        compose.onNodeWithTag("settings-week-start-SUNDAY").performScrollTo().performClick()
        assertEquals(WeekStart.SUNDAY, weekStart)
        compose.onNodeWithTag("settings-timezone-SYSTEM").performScrollTo().performClick()
        assertEquals(CalendarTimezone.SYSTEM, timezone)
        compose.onNodeWithTag("settings-language-ENGLISH").performScrollTo().performClick()
        assertEquals(AppLanguage.ENGLISH, language)
        compose.onNodeWithTag("settings-start-tab-CALENDAR").performScrollTo().performClick()
        assertEquals(StartTab.CALENDAR, startTab)
        compose.onNodeWithText("Phiên bản", substring = true).assertExists()
        compose.onNodeWithText("Nhà phát triển: ThanhTaxiXanh").assertExists()
        compose.onNodeWithTag("settings-privacy").performScrollTo().performClick()
        compose.onNodeWithText("Không cần tài khoản", substring = true).assertExists()
        compose.onNodeWithText("Đóng").performClick()
        compose.onNodeWithTag("settings-licenses").performScrollTo().performClick()
        compose.onNodeWithText("Apache License 2.0", substring = true).assertExists()
        compose.onNodeWithText("Đóng").performClick()
    }

    @Test
    fun englishLanguageAndLargeFontRenderSettingsScreen() {
        compose.setContent {
            CalendarTheme {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.ENGLISH,
                    LocalDensity provides Density(1f, 2f)
                ) {
                    Box(Modifier.size(360.dp, 640.dp)) {
                        SettingsScreen(
                            state = SettingsUiState(
                                loading = false,
                                appSettings = AppSettings(language = AppLanguage.ENGLISH)
                            ),
                            actions = SettingsActions()
                        )
                    }
                }
            }
        }
        compose.onNodeWithText("Settings").assertExists()
        compose.onNodeWithText("Notifications").assertExists()
        compose.onNodeWithText("Appearance").assertExists()
        compose.onNodeWithText("Calendar settings").assertExists()
        compose.onNodeWithText("About").assertExists()
    }

    @Test
    fun birthSectionShowsReadingAndForwardsSolarAndLunarSaves() {
        val solarDate = LocalDate.of(2025, 1, 29)
        val reading = AstrologyEngine.read(BirthInput.Solar(solarDate), LocalDate.of(2026, 12, 25))!!
        var savedSolar: LocalDate? = null
        var savedLunar: String? = null
        compose.setContent {
            CalendarTheme {
                SettingsScreen(
                    state = SettingsUiState(
                        loading = false,
                        birthProfile = BirthInput.Solar(solarDate),
                        birthReading = reading
                    ),
                    actions = SettingsActions(
                        onSaveSolarBirth = { savedSolar = it },
                        onSaveLunarBirthYear = { savedLunar = it }
                    )
                )
            }
        }
        compose.onNodeWithText("Tuổi của bạn").assertExists()
        compose.onNodeWithText("Tuổi dương: 1").assertExists()
        compose.onNodeWithText("Tuổi âm (tuổi mụ): 2").assertExists()
        compose.onNodeWithText("Can Chi: Ất Tỵ").assertExists()
        compose.onNodeWithText("Con giáp: Rắn").assertExists()
        compose.onNodeWithText("Ngũ hành nạp âm: Hỏa (Phú Đăng Hỏa)").assertExists()
        compose.onNodeWithText("Tam hợp: Dậu (Gà), Sửu (Trâu)").assertExists()
        compose.onNodeWithText("Lục hợp: Thân (Khỉ)").assertExists()
        compose.onNodeWithText("Tương xung: Hợi (Lợn)").assertExists()
        compose.onNodeWithText("Ngày sinh dương: 29/01/2025").assertExists()
        compose.onNodeWithTag("settings-birth-pick-date").performScrollTo().assertExists()
        compose.onNodeWithTag("settings-birth-save").performScrollTo().performClick()
        assertEquals(solarDate, savedSolar)
        compose.onNodeWithTag("settings-birth-mode-LUNAR").performScrollTo().performClick()
        compose.onNodeWithTag("settings-birth-lunar-year").performScrollTo().performTextInput("1990")
        compose.onNodeWithTag("settings-birth-save").performScrollTo().performClick()
        assertEquals("1990", savedLunar)
    }
}
