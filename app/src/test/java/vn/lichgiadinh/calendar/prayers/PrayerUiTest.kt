package vn.lichgiadinh.calendar.prayers

import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import vn.lichgiadinh.calendar.CalendarTheme

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PrayerUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun listShowsAllPrayersMatchingOccasionAndForwardsActions() {
        val date = LocalDate.of(2025, 2, 12)
        var stepped: Long? = null
        var todayCalls = 0
        var opened: String? = null
        compose.setContent {
            CalendarTheme {
                PrayerScreen(
                    state = PrayerUiState(loading = false, date = date),
                    actions = PrayerActions(
                        onStepDate = { stepped = it },
                        onToday = { todayCalls += 1 },
                        onOpenDetail = { opened = it }
                    )
                )
            }
        }
        compose.onNodeWithText("Văn khấn").assertExists()
        compose.onNodeWithText("Dịp phù hợp: Rằm tháng Giêng, Gia tiên mùng 1 và rằm").assertExists()
        compose.onNodeWithText("Chưa nhập tên chủ lễ và địa chỉ", substring = true).assertExists()
        PrayerLibrary.prayers.forEach { prayer ->
            compose.onNodeWithText(prayer.title).assertExists()
        }
        assertTrue(
            compose.onAllNodesWithText("Phù hợp ngày đang chọn").fetchSemanticsNodes().size >= 2
        )
        compose.onNodeWithTag("prayer-item-ram-thang-gieng").performScrollTo().performClick()
        assertEquals("ram-thang-gieng", opened)
        compose.onNodeWithTag("prayer-date-prev").performScrollTo().performClick()
        assertEquals(-1L, stepped)
        compose.onNodeWithTag("prayer-date-today").performScrollTo().performClick()
        assertEquals(1, todayCalls)
    }

    @Test
    fun searchFiltersByOccasionAndShowsEmptyState() {
        var state by mutableStateOf(PrayerUiState(loading = false, date = LocalDate.of(2025, 1, 29)))
        compose.setContent {
            CalendarTheme {
                PrayerScreen(
                    state = state,
                    actions = PrayerActions(onQuery = { state = state.copy(query = it) })
                )
            }
        }
        compose.onNodeWithTag("prayer-search").performScrollTo().performTextInput("ong cong")
        compose.waitForIdle()
        compose.onNodeWithTag("prayer-item-ong-cong-ong-tao").assertExists()
        compose.onNodeWithTag("prayer-item-ram-thang-bay").assertDoesNotExist()
        compose.onNodeWithTag("prayer-search").performScrollTo().performTextClearance()
        compose.onNodeWithTag("prayer-search").performTextInput("khong co bai nay")
        compose.waitForIdle()
        compose.onNodeWithText("Không tìm thấy bài khấn phù hợp.").assertExists()
        compose.onNodeWithTag("prayer-item-ong-cong-ong-tao").assertDoesNotExist()
    }

    @Test
    fun detailShowsPersonalizedTextAndCopiesToClipboard() {
        val date = LocalDate.of(2025, 2, 12)
        compose.setContent {
            CalendarTheme {
                PrayerScreen(
                    state = PrayerUiState(
                        loading = false,
                        date = date,
                        profile = PrayerProfile("Nguyễn Văn A", "Xã B, huyện C"),
                        detailId = "ram-thang-gieng"
                    ),
                    actions = PrayerActions()
                )
            }
        }
        compose.onNodeWithText("Văn khấn Rằm tháng Giêng").assertExists()
        compose.onNodeWithText("Ngày khấn: 12/02/2025").assertExists()
        compose.onNodeWithText("Âm lịch: ngày 15 tháng 1 năm Ất Tỵ").assertExists()
        compose.onNodeWithText("Con là Nguyễn Văn A, ngụ tại Xã B, huyện C.").assertExists()
        compose.onNodeWithText("Hôm nay là ngày 15 tháng 1 năm Ất Tỵ, tức ngày 12 tháng 2 năm 2025.").assertExists()
        compose.onNodeWithText("Lễ vật gợi ý").assertExists()
        compose.onNodeWithText("Chia sẻ").assertExists()
        assertTrue(compose.onAllNodesWithText("{{", substring = true).fetchSemanticsNodes().isEmpty())
        compose.onNodeWithTag("prayer-copy").performScrollTo().performClick()
        compose.onNodeWithText("Đã sao chép bài khấn.").assertExists()
        val clipboard = RuntimeEnvironment.getApplication()
            .getSystemService(ClipboardManager::class.java)
        val copied = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
        assertTrue(copied.contains("Văn khấn Rằm tháng Giêng"))
        assertTrue(copied.contains("Con là Nguyễn Văn A, ngụ tại Xã B, huyện C."))
        assertTrue(copied.contains("ngày 15 tháng 1 năm Ất Tỵ"))
    }

    @Test
    fun missingProfileDetailOmitsIdentificationLine() {
        compose.setContent {
            CalendarTheme {
                PrayerScreen(
                    state = PrayerUiState(
                        loading = false,
                        date = LocalDate.of(2025, 1, 29),
                        detailId = "mung-1-tet"
                    ),
                    actions = PrayerActions()
                )
            }
        }
        compose.onNodeWithText("Chưa nhập tên chủ lễ và địa chỉ; bài khấn bỏ phần xưng danh.").assertExists()
        compose.onNodeWithText("Nam mô A Di Đà Phật (3 lần).").assertExists()
        compose.onNodeWithText("Hôm nay là ngày 1 tháng 1 năm Ất Tỵ, tức ngày 29 tháng 1 năm 2025.").assertExists()
        assertTrue(compose.onAllNodesWithText("Con là", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithText("{{", substring = true).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun profileDialogForwardsHostAddressAndSave() {
        var saved = 0
        var state by mutableStateOf(
            PrayerUiState(loading = false, date = LocalDate.of(2025, 2, 12), editingProfile = true)
        )
        compose.setContent {
            CalendarTheme {
                PrayerScreen(
                    state = state,
                    actions = PrayerActions(
                        onHostName = { state = state.copy(hostNameInput = it) },
                        onAddress = { state = state.copy(addressInput = it) },
                        onSaveProfile = { saved += 1 },
                        onCloseProfile = { state = state.copy(editingProfile = false) }
                    )
                )
            }
        }
        compose.onNodeWithTag("prayer-profile-host").performTextInput("Nguyễn Văn A")
        compose.onNodeWithTag("prayer-profile-address").performTextInput("Xã B, huyện C")
        assertEquals("Nguyễn Văn A", state.hostNameInput)
        assertEquals("Xã B, huyện C", state.addressInput)
        compose.onNodeWithTag("prayer-profile-save").performClick()
        assertEquals(1, saved)
        compose.onNodeWithTag("prayer-profile-cancel").performClick()
        assertFalse(state.editingProfile)
    }

    @Test
    fun todayPrayerCardShowsMatchingOccasionAndOpens() {
        var opened = 0
        val matches = PrayerEngine.matchingPrayers(LocalDate.of(2025, 2, 12))
        compose.setContent {
            CalendarTheme {
                TodayPrayerCard(matches) { opened += 1 }
            }
        }
        compose.onNodeWithText("Dịp phù hợp ngày đang chọn: Rằm tháng Giêng", substring = true).assertExists()
        compose.onNodeWithTag("today-prayers-open").performClick()
        assertEquals(1, opened)
    }

    @Test
    fun shareIntentCarriesPlainText() {
        val intent = shareIntentFor("xin chào")
        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals("text/plain", intent.type)
        assertEquals("xin chào", intent.getStringExtra(Intent.EXTRA_TEXT))
    }
}
