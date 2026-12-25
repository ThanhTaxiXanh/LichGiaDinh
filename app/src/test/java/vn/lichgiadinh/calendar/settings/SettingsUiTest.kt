package vn.lichgiadinh.calendar.settings

import android.Manifest
import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
}
