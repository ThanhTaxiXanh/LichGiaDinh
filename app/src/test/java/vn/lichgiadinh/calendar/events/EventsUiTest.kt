package vn.lichgiadinh.calendar.events

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import vn.lichgiadinh.calendar.CalendarTheme
import vn.lichgiadinh.engine.VietnameseCalendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EventsUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun emptyUpcomingPromptsToAddAndCallsAddAction() {
        var added = 0
        compose.setContent {
            CalendarTheme {
                EventsScreen(
                    state = EventsUiState(loading = false),
                    actions = EventActions(onAdd = { added += 1 })
                )
            }
        }
        compose.onNodeWithText("Sắp tới").assertExists()
        compose.onNodeWithText("Đã qua").assertExists()
        compose.onNodeWithText("Chưa có sự kiện sắp tới").assertExists()
        compose.onNodeWithTag("event-add").performClick()
        assertEquals(1, added)
    }

    @Test
    fun upcomingListShowsNextOccurrenceAndOpensDetail() {
        val event = Event(
            id = 7L,
            title = "Giỗ ông",
            calendar = EventCalendar.LUNAR,
            year = 2025,
            month = 8,
            day = 15,
            repeat = EventRepeat.YEARLY
        )
        val occurrence = EventEngine.nextOccurrence(event, LocalDate.of(2026, 1, 1))!!
        var opened: Long? = null
        compose.setContent {
            CalendarTheme {
                EventsScreen(
                    state = EventsUiState(
                        loading = false,
                        upcoming = listOf(EventItem(event, occurrence))
                    ),
                    actions = EventActions(onOpenDetail = { opened = it })
                )
            }
        }
        compose.onNodeWithText("Giỗ ông").assertExists()
        compose.onNodeWithText(formatEventDate(occurrence.date)).assertExists()
        compose.onNodeWithText("Âm lịch · Hằng năm").assertExists()
        compose.onNodeWithTag("event-item-7").performClick()
        assertEquals(7L, opened)
    }

    @Test
    fun pastDetailShowsOriginalDateNoteAndDeleteConfirmation() {
        val date = LocalDate.of(2025, 12, 20)
        val event = Event(
            id = 9L,
            title = "Kỷ niệm",
            note = "Ảnh gia đình",
            calendar = EventCalendar.SOLAR,
            year = 2025,
            month = 12,
            day = 20
        )
        val detail = EventDetailState(
            event = event,
            baseSolar = date,
            lunar = VietnameseCalendar.solarToLunar(date),
            next = null,
            past = true
        )
        var deleted: Long? = null
        var edited: Event? = null
        compose.setContent {
            CalendarTheme {
                EventsScreen(
                    state = EventsUiState(
                        loading = false,
                        tab = EventTab.PAST,
                        past = listOf(EventItem(event, EventOccurrence(event, date))),
                        detail = detail
                    ),
                    actions = EventActions(
                        onEdit = { edited = it },
                        onDelete = { deleted = it }
                    )
                )
            }
        }
        compose.onNodeWithText("Dương lịch: 20/12/2025").assertExists()
        compose.onNodeWithText("Lặp lại: Không lặp").assertExists()
        compose.onNodeWithText("Sự kiện đã qua.").assertExists()
        compose.onNodeWithText("Ảnh gia đình").assertExists()
        compose.onNodeWithText("Sửa").performClick()
        assertEquals(9L, edited?.id)
        compose.onNodeWithText("Xóa").performClick()
        compose.onNodeWithText("Xóa sự kiện?").assertExists()
        compose.onNodeWithText("Xóa sự kiện").performClick()
        assertEquals(9L, deleted)
    }

    @Test
    fun editorShowsValidationErrorsPreviewAndForwardsInputs() {
        val editor = EventEditorState(
            title = "",
            calendar = EventCalendar.LUNAR,
            year = "2025",
            month = "6",
            day = "15",
            leap = true,
            leapAvailable = true,
            repeat = EventRepeat.YEARLY,
            titleError = "Nhập tên sự kiện.",
            dateError = "Thông báo ngày",
            preview = "Ngày dương: 09/08/2025"
        )
        var title = ""
        var calendar: EventCalendar? = null
        var repeat: EventRepeat? = null
        var saved = 0
        var closed = 0
        compose.setContent {
            CalendarTheme {
                EventsScreen(
                    state = EventsUiState(loading = false, editor = editor),
                    actions = EventActions(
                        onTitle = { title = it },
                        onCalendar = { calendar = it },
                        onRepeat = { repeat = it },
                        onSave = { saved += 1 },
                        onCloseEditor = { closed += 1 }
                    )
                )
            }
        }
        compose.onNodeWithText("Thêm sự kiện").assertExists()
        compose.onNodeWithText("Nhập tên sự kiện.").assertExists()
        compose.onNodeWithText("Thông báo ngày").assertExists()
        compose.onNodeWithText("Ngày dương: 09/08/2025").assertExists()
        compose.onNodeWithText("Tháng nhuận").assertExists()
        compose.onNodeWithTag("event-title").performTextInput("Tết")
        assertEquals("Tết", title)
        compose.onNodeWithText("Dương lịch").performClick()
        assertEquals(EventCalendar.SOLAR, calendar)
        compose.onNodeWithTag("event-repeat-DAILY").performScrollTo().performClick()
        assertEquals(EventRepeat.DAILY, repeat)
        compose.onNodeWithTag("event-save").performScrollTo().performClick()
        assertEquals(1, saved)
        compose.onNodeWithContentDescription("Hủy").performScrollTo().performClick()
        assertEquals(1, closed)
    }

    @Test
    fun todayUpcomingEventSectionShowsCountdownAndSelectsDate() {
        val event = Event(
            id = 11L,
            title = "Họp gia đình",
            calendar = EventCalendar.SOLAR,
            year = 2026,
            month = 1,
            day = 2,
            repeat = EventRepeat.YEARLY
        )
        val occurrence = EventOccurrence(event, LocalDate.of(2026, 1, 2))
        var selected: LocalDate? = null
        compose.setContent {
            CalendarTheme {
                UpcomingEventsSection(
                    occurrences = listOf(occurrence),
                    from = LocalDate.of(2026, 1, 1),
                    live = true,
                    onSelectDate = { selected = it }
                )
            }
        }
        compose.onNodeWithText("Sự kiện của bạn").assertExists()
        compose.onNodeWithText("Họp gia đình").assertExists()
        compose.onNodeWithText("02/01/2026").assertExists()
        compose.onNodeWithText("Ngày mai").assertExists()
        compose.onNodeWithTag("event-upcoming-11").performClick()
        assertEquals(LocalDate.of(2026, 1, 2), selected)
    }

    @Test
    fun editorForwardsReminderChoiceAndCustomDaysWithValidationMessage() {
        val editor = EventEditorState(
            title = "Họp",
            calendar = EventCalendar.SOLAR,
            year = "2026",
            month = "12",
            day = "25",
            reminderChoice = ReminderChoice.CUSTOM,
            customReminderDays = "",
            reminderError = "Nhập số ngày từ 1 đến 30."
        )
        var choice: ReminderChoice? = null
        var days = ""
        compose.setContent {
            CalendarTheme {
                EventsScreen(
                    state = EventsUiState(loading = false, editor = editor),
                    actions = EventActions(
                        onReminderChoice = { choice = it },
                        onCustomReminderDays = { days = it }
                    )
                )
            }
        }
        compose.onNodeWithText("Nhắc nhở").assertExists()
        compose.onNodeWithText("Nhập số ngày từ 1 đến 30.").assertExists()
        compose.onNodeWithTag("event-reminder-days").performScrollTo().performTextInput("7")
        assertEquals("7", days)
        compose.onNodeWithTag("event-reminder-ONE_DAY").performScrollTo().performClick()
        assertEquals(ReminderChoice.ONE_DAY, choice)
    }
}
