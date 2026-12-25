package vn.lichgiadinh.calendar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import vn.lichgiadinh.calendar.settings.LunarMonthStyle
import vn.lichgiadinh.calendar.settings.StartTab
import vn.lichgiadinh.calendar.settings.WeekStart
import vn.lichgiadinh.calendar.settings.lunarMonthName
import vn.lichgiadinh.engine.LunarDate
import vn.lichgiadinh.engine.VietnameseCalendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemeAndFormatTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun themeAppliesSelectedPaletteAndLightDarkMode() {
        val palette = mutableStateOf(AppPalette.DO_SON)
        val mode = mutableStateOf(AppThemeMode.LIGHT)
        var capturedPrimary: Color? = null
        var capturedBackground: Color? = null
        compose.setContent {
            CalendarTheme(mode.value, palette.value) {
                capturedPrimary = MaterialTheme.colorScheme.primary
                capturedBackground = MaterialTheme.colorScheme.background
                Box(Modifier.size(10.dp))
            }
        }
        compose.waitForIdle()
        assertEquals(AppPalette.DO_SON.lightPrimary, capturedPrimary)
        val lightBackground = capturedBackground
        compose.runOnIdle {
            palette.value = AppPalette.TIM_HUE
            mode.value = AppThemeMode.DARK
        }
        compose.waitForIdle()
        assertEquals(AppPalette.TIM_HUE.darkPrimary, capturedPrimary)
        assertNotEquals(lightBackground, capturedBackground)
        assertNotEquals(AppPalette.DO_SON.lightPrimary, capturedPrimary)
    }

    @Test
    fun lunarMonthNameSupportsNumbersAndTraditionalNames() {
        assertEquals("1", lunarMonthName(1, LunarMonthStyle.NUMBER))
        assertEquals("12", lunarMonthName(12, LunarMonthStyle.NUMBER))
        assertEquals("Giêng", lunarMonthName(1, LunarMonthStyle.TRADITIONAL))
        assertEquals("Tư", lunarMonthName(4, LunarMonthStyle.TRADITIONAL))
        assertEquals("Chạp", lunarMonthName(12, LunarMonthStyle.TRADITIONAL))
        val tet = VietnameseCalendar.lunarToSolar(LunarDate(2026, 1, 1, false))
        val traditional = CalendarPage(
            today = tet,
            selected = tet,
            holidays = bundledHolidays,
            lunarMonthStyle = LunarMonthStyle.TRADITIONAL
        )
        assertTrue(traditional.details.lunarTitle.contains("Giêng"))
        val numeric = CalendarPage(
            today = tet,
            selected = tet,
            holidays = bundledHolidays,
            lunarMonthStyle = LunarMonthStyle.NUMBER
        )
        assertTrue(numeric.details.lunarTitle.contains("tháng 1"))
    }

    @Test
    fun sundayWeekStartPlacesSundayFirstAndChangesMonthOffset() {
        val monday = CalendarPage(LocalDate.of(2024, 9, 2), LocalDate.of(2024, 9, 2), bundledHolidays)
        assertEquals(listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN"), monday.weekdayLabels)
        assertEquals(6, monday.sundayIndex)
        assertEquals(null, monday.weeks.first().first())

        val sunday = CalendarPage(
            today = LocalDate.of(2024, 9, 2),
            selected = LocalDate.of(2024, 9, 2),
            holidays = bundledHolidays,
            weekStart = WeekStart.SUNDAY
        )
        assertEquals(listOf("CN", "T2", "T3", "T4", "T5", "T6", "T7"), sunday.weekdayLabels)
        assertEquals(0, sunday.sundayIndex)
        assertEquals(LocalDate.of(2024, 9, 1), sunday.weeks.first().first()?.solar)
    }

    @Test
    fun monthGridRendersAtLargeFontInPortraitAndLandscapeSizes() {
        val day = LocalDate.of(2024, 9, 2)
        val page = CalendarPage(day, day, bundledHolidays)
        val landscape = mutableStateOf(false)
        compose.setContent {
            CalendarTheme(mode = AppThemeMode.LIGHT) {
                CompositionLocalProvider(LocalDensity provides Density(2f, 2f)) {
                    Box(
                        Modifier.size(
                            if (landscape.value) 640.dp else 320.dp,
                            if (landscape.value) 320.dp else 640.dp
                        )
                    ) {
                        MonthGrid(page) {}
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("T2").assertExists()
        compose.runOnIdle { landscape.value = true }
        compose.waitForIdle()
        compose.onNodeWithText("T2").assertExists()
        compose.onNodeWithText("CN").assertExists()
    }

    @Test
    fun startTabOptionsMatchTheFourContentRoutes() {
        assertEquals(listOf("today", "month", "weather", "events"), StartTab.entries.map { it.route })
        assertEquals(4, StartTab.entries.size)
    }
}
