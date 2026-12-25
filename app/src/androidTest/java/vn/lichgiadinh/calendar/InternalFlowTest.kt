package vn.lichgiadinh.calendar

import android.graphics.Bitmap
import android.provider.Settings
import android.util.Log
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InternalFlowTest {
    private val offlineRule = object : ExternalResource() {
        override fun before() {
            setAirplaneMode(true)
        }

        override fun after() {
            setAirplaneMode(false)
        }
    }

    @get:Rule(order = 0)
    val offline = offlineRule

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    private fun instrumentation() = InstrumentationRegistry.getInstrumentation()

    private fun setAirplaneMode(enabled: Boolean) {
        try {
            val command = "cmd connectivity airplane-mode ${if (enabled) "enable" else "disable"}"
            val descriptor = instrumentation().uiAutomation.executeShellCommand(command)
            descriptor.close()
            Thread.sleep(1500)
            val state = Settings.Global.getInt(
                instrumentation().targetContext.contentResolver,
                Settings.Global.AIRPLANE_MODE_ON,
                -1
            )
            Log.i(TAG, "airplane mode requested=$enabled actual=$state")
        } catch (error: Throwable) {
            Log.w(TAG, "Could not change airplane mode", error)
        }
    }

    private fun shot(name: String) {
        try {
            val bitmap = instrumentation().uiAutomation.takeScreenshot() ?: return
            val directory = instrumentation().targetContext.getExternalFilesDir("screenshots") ?: return
            directory.mkdirs()
            FileOutputStream(File(directory, "$name.png")).use { output ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            }
        } catch (error: Throwable) {
            Log.w(TAG, "Could not capture screenshot $name", error)
        }
    }

    private fun waitForText(text: String, substring: Boolean = false, timeout: Long = 20_000) {
        Log.i(TAG, "waitForText: $text")
        try {
            compose.waitUntil(timeout) {
                compose.onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (error: Throwable) {
            Log.e(TAG, "Timed out waiting for text: $text", error)
            throw error
        }
    }

    private fun waitForTag(tag: String, timeout: Long = 20_000) {
        Log.i(TAG, "waitForTag: $tag")
        try {
            compose.waitUntil(timeout) {
                compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (error: Throwable) {
            Log.e(TAG, "Timed out waiting for tag: $tag", error)
            throw error
        }
    }

    private fun clickTag(tag: String, scroll: Boolean = false) {
        Log.i(TAG, "clickTag: $tag scroll=$scroll")
        waitForTag(tag)
        val node = compose.onNodeWithTag(tag)
        if (scroll) {
            node.performScrollTo().performClick()
        } else {
            node.performClick()
        }
        compose.waitForIdle()
    }

    private fun hideKeyboard() {
        runCatching { Espresso.closeSoftKeyboard() }
        compose.waitForIdle()
    }

    @Test
    fun offlineInternalFlowCoversTabsCalendarEventsSettingsAgeAndPrayers() {
        waitForTag("nav-today")
        waitForText("Lịch Gia Đình")
        shot("01-today-offline")

        clickTag("nav-month")
        waitForText("Lịch tháng")
        waitForText("Can Chi")
        val zone = ZoneId.of("Asia/Ho_Chi_Minh")
        val today = LocalDate.now(zone)
        val thisMonth = "Tháng ${today.monthValue} năm ${today.year}"
        val next = today.withDayOfMonth(1).plusMonths(1)
        val nextMonth = "Tháng ${next.monthValue} năm ${next.year}"
        waitForText(thisMonth)
        compose.onNodeWithContentDescription("Tháng sau").performClick()
        waitForText(nextMonth)
        compose.waitForIdle()
        shot("02-calendar-month")

        clickTag("nav-weather")
        waitForText("Chưa có dữ liệu thời tiết")
        shot("03-weather-offline")

        clickTag("nav-events")
        waitForText("Thêm sự kiện")
        shot("04-events")
        clickTag("event-add")
        waitForTag("event-title")
        compose.onNodeWithTag("event-title").performTextInput("Sự kiện kiểm thử")
        hideKeyboard()
        clickTag("event-save", scroll = true)
        waitForText("Sự kiện kiểm thử")
        shot("05-event-created")
        compose.onNodeWithText("Sự kiện kiểm thử").performClick()
        waitForText("Xóa")
        compose.onNodeWithText("Xóa").performClick()
        waitForText("Xóa sự kiện?")
        compose.onNodeWithText("Xóa sự kiện").performClick()
        compose.waitUntil(20_000) {
            compose.onAllNodesWithText("Sự kiện kiểm thử").fetchSemanticsNodes().isEmpty()
        }
        compose.waitForIdle()
        shot("06-event-deleted")

        clickTag("nav-settings")
        waitForTag("settings-birth-mode-LUNAR")
        clickTag("settings-birth-mode-LUNAR", scroll = true)
        waitForTag("settings-birth-lunar-year")
        compose.onNodeWithTag("settings-birth-lunar-year").performScrollTo().performTextInput("1990")
        hideKeyboard()
        clickTag("settings-birth-save", scroll = true)
        waitForText("Can Chi: Canh Ngọ")
        shot("07-settings-age")
        clickTag("settings-privacy", scroll = true)
        waitForText("Không cần tài khoản", substring = true)
        compose.onNodeWithText("Đóng").performClick()
        compose.waitForIdle()

        clickTag("nav-today")
        waitForText("Lịch Gia Đình")
        clickTag("today-prayers-open", scroll = true)
        waitForTag("prayer-search")
        compose.onNodeWithTag("prayer-search").performTextInput("ong cong")
        hideKeyboard()
        waitForTag("prayer-item-ong-cong-ong-tao")
        shot("08-prayer-search")
        clickTag("prayer-item-ong-cong-ong-tao", scroll = true)
        waitForText("Văn khấn Ông Công Ông Táo")
        waitForText("Nam mô A Di Đà Phật (3 lần).")
        assertTrue(compose.onAllNodesWithText("{{", substring = true).fetchSemanticsNodes().isEmpty())
        shot("09-prayer-detail")
        clickTag("prayer-copy", scroll = true)
        waitForText("Đã sao chép bài khấn.")
        shot("10-prayer-copied")
        clickTag("prayer-back", scroll = true)
        waitForTag("prayer-search")
        clickTag("prayer-back", scroll = true)
        waitForText("Lịch Gia Đình")
        shot("11-today-final")
    }

    private companion object {
        const val TAG = "LichInternalTest"
    }
}
