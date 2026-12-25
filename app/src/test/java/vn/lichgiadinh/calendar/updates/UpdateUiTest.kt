package vn.lichgiadinh.calendar.updates

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
class UpdateUiTest {
    @get:Rule
    val compose = createComposeRule()

    private val application: Application get() = RuntimeEnvironment.getApplication()

    private val release = UpdateRelease(
        tag = "v0.12.0",
        versionCode = 12,
        versionName = "0.12.0",
        apkAsset = "LichViet-release.apk",
        apkUrl = "https://example.test/LichViet-release.apk",
        manifestUrl = "https://example.test/update.json",
        sha256 = "a".repeat(64),
        sizeBytes = 3L,
        notes = "Bản mới có thêm tính năng."
    )

    @Test
    fun updateSectionForwardsCheckDownloadInstallAndAutoToggle() {
        var checked = 0
        var downloaded = 0
        var installed = 0
        var auto: Boolean? = null
        var state by mutableStateOf(
            UpdateUiState(
                currentVersionName = "0.11.0",
                currentVersionCode = 11,
                release = release,
                downloaded = false
            )
        )
        compose.setContent {
            CalendarTheme {
                UpdateSection(
                    state,
                    UpdateActions(
                        onCheck = { checked += 1 },
                        onDownload = { downloaded += 1 },
                        onInstall = { installed += 1 },
                        onAutoUpdate = { auto = it }
                    )
                )
            }
        }
        compose.onNodeWithText("Phiên bản hiện tại: 0.11.0 (build 11)").assertExists()
        compose.onNodeWithText("Có bản mới: 0.12.0 (build 12)").assertExists()
        compose.onNodeWithText("Bản mới có thêm tính năng.").assertExists()
        compose.onNodeWithTag("settings-update-check").performClick()
        assertEquals(1, checked)
        compose.onNodeWithTag("settings-auto-update").performClick()
        assertEquals(true, auto)
        compose.onNodeWithTag("settings-update-download").performClick()
        assertEquals(1, downloaded)
        compose.onNodeWithTag("settings-update-install").assertDoesNotExist()

        compose.runOnUiThread { state = state.copy(downloaded = true) }
        compose.onNodeWithTag("settings-update-install").performClick()
        assertEquals(1, installed)
        compose.onNodeWithTag("settings-update-download").assertDoesNotExist()
    }

    @Test
    fun updateSectionShowsMessagesErrorsAndProgress() {
        compose.setContent {
            CalendarTheme {
                UpdateSection(
                    UpdateUiState(
                        currentVersionName = "0.11.0",
                        currentVersionCode = 11,
                        checking = true,
                        downloading = true,
                        message = "Bạn đang dùng bản mới nhất (0.11.0).",
                        error = "Không kiểm tra được cập nhật."
                    ),
                    UpdateActions()
                )
            }
        }
        compose.onNodeWithText("Đang kiểm tra cập nhật…").assertExists()
        compose.onNodeWithText("Đang tải bản cập nhật…").assertExists()
        compose.onNodeWithText("Bạn đang dùng bản mới nhất (0.11.0).").assertExists()
        compose.onNodeWithText("Không kiểm tra được cập nhật.").assertExists()
    }

    @Test
    fun notificationsRespectPermissionAndSchedulerCancels() {
        Shadows.shadowOf(application).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(!UpdateNotifications.notifyReady(application, release))
        Shadows.shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(UpdateNotifications.notifyReady(application, release))
        val manager = application.getSystemService(android.app.NotificationManager::class.java)
        val notifications = Shadows.shadowOf(manager).allNotifications
        assertTrue(notifications.isNotEmpty())

        UpdateScheduler.schedule(application)
        val alarmManager = application.getSystemService(AlarmManager::class.java)
        val scheduled = Shadows.shadowOf(alarmManager).peekNextScheduledAlarm()
        assertNotNull(scheduled)
        UpdateScheduler.cancel(application)
        assertNull(Shadows.shadowOf(alarmManager).peekNextScheduledAlarm())
    }
}
