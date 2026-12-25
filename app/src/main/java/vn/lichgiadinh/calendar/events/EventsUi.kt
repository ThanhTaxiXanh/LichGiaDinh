package vn.lichgiadinh.calendar.events

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import vn.lichgiadinh.calendar.settings.LunarMonthStyle
import vn.lichgiadinh.calendar.settings.lunarMonthName

data class EventActions(
    val onAdd: () -> Unit = {},
    val onSelectTab: (EventTab) -> Unit = {},
    val onOpenDetail: (Long) -> Unit = {},
    val onCloseDetail: () -> Unit = {},
    val onEdit: (Event) -> Unit = {},
    val onDelete: (Long) -> Unit = {},
    val onCloseEditor: () -> Unit = {},
    val onTitle: (String) -> Unit = {},
    val onNote: (String) -> Unit = {},
    val onCalendar: (EventCalendar) -> Unit = {},
    val onYear: (String) -> Unit = {},
    val onMonth: (String) -> Unit = {},
    val onDay: (String) -> Unit = {},
    val onLeap: (Boolean) -> Unit = {},
    val onRepeat: (EventRepeat) -> Unit = {},
    val onReminderChoice: (ReminderChoice) -> Unit = {},
    val onCustomReminderDays: (String) -> Unit = {},
    val onUseToday: () -> Unit = {},
    val onSave: () -> Unit = {}
)

private fun reminderLabel(daysBefore: Int?): String = when (daysBefore) {
    null -> "Không nhắc"
    0 -> "Đúng ngày"
    else -> "Trước $daysBefore ngày"
}

@Composable
internal fun EventsScreen(
    state: EventsUiState,
    actions: EventActions,
    lunarMonthStyle: LunarMonthStyle = LunarMonthStyle.NUMBER
) {
    val editor = state.editor
    if (editor != null) {
        BackHandler { actions.onCloseEditor() }
        EventEditorScreen(editor, state.saving, state.message, actions)
        return
    }
    BackHandler(enabled = state.detail != null) { actions.onCloseDetail() }
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "Sự kiện",
                Modifier.padding(horizontal = 18.dp).semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            Button(
                onClick = actions.onAdd,
                enabled = !state.loading,
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().testTag("event-add")
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Thêm sự kiện")
            }
            state.message?.let {
                Text(
                    it,
                    Modifier.padding(horizontal = 18.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            TabRow(selectedTabIndex = if (state.tab == EventTab.UPCOMING) 0 else 1) {
                Tab(
                    selected = state.tab == EventTab.UPCOMING,
                    onClick = { actions.onSelectTab(EventTab.UPCOMING) },
                    text = { Text("Sắp tới") }
                )
                Tab(
                    selected = state.tab == EventTab.PAST,
                    onClick = { actions.onSelectTab(EventTab.PAST) },
                    text = { Text("Đã qua") }
                )
            }
            Text(
                "Sự kiện lặp lại luôn nằm ở Sắp tới với lần kế tiếp. Mục Đã qua chứa sự kiện không lặp đã qua ngày.",
                Modifier.padding(horizontal = 18.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (state.loading) {
                Row(
                    Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Đang đọc sự kiện…", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                val items = if (state.tab == EventTab.UPCOMING) state.upcoming else state.past
                if (items.isEmpty()) {
                    Surface(
                        Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 1.dp
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                if (state.tab == EventTab.UPCOMING) "Chưa có sự kiện sắp tới" else "Chưa có sự kiện đã qua",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                if (state.tab == EventTab.UPCOMING) {
                                    "Nhấn Thêm sự kiện để tạo sự kiện âm hoặc dương."
                                } else {
                                    "Sự kiện không lặp đã qua ngày sẽ xuất hiện ở đây."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Column(
                        Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items.forEach { item ->
                            EventCard(
                                item = item,
                                past = state.tab == EventTab.PAST,
                                onClick = { actions.onOpenDetail(item.event.id) }
                            )
                        }
                    }
                }
            }
        }
        state.detail?.let { detail -> EventDetailDialog(detail, actions, lunarMonthStyle) }
    }
}

@Composable
private fun EventCard(item: EventItem, past: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val event = item.event
    Surface(
        Modifier.fillMaxWidth().testTag("event-item-${event.id}")
            .clickable(onClickLabel = "Xem chi tiết", onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    event.title,
                    Modifier.weight(1f).padding(end = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    formatEventDate(item.occurrence.date),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (past) colors.onSurfaceVariant else colors.primary,
                    textAlign = TextAlign.End
                )
            }
            Text(
                "${event.calendar.label} · ${event.repeat.label}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
            adjustmentMessage(item.occurrence.adjustments)?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = colors.primary)
            }
        }
    }
}

@Composable
private fun EventDetailDialog(
    detail: EventDetailState,
    actions: EventActions,
    lunarMonthStyle: LunarMonthStyle
) {
    val colors = MaterialTheme.colorScheme
    val event = detail.event
    var confirmDelete by rememberSaveable(event.id) { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = actions.onCloseDetail,
        title = { Text(event.title) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (event.calendar == EventCalendar.SOLAR) {
                    Text("Dương lịch: ${detail.baseSolar?.let(::formatEventDate) ?: "Không xác định"}")
                } else {
                    Text(
                        "Âm lịch gốc: Ngày ${event.day} tháng ${lunarMonthName(event.month, lunarMonthStyle)}" +
                            "${if (event.leap) " nhuận" else ""} năm ${event.year}"
                    )
                    detail.baseSolar?.let { Text("Dương lịch tương ứng: ${formatEventDate(it)}") }
                }
                Text("Lặp lại: ${event.repeat.label}")
                Text("Nhắc nhở: ${reminderLabel(event.reminderDaysBefore)}")
                if (detail.past) {
                    Text("Sự kiện đã qua.", color = colors.onSurfaceVariant)
                } else {
                    detail.next?.let { occurrence ->
                        Text("Lần kế tiếp: ${formatEventDate(occurrence.date)}", color = colors.primary)
                        occurrence.adjustments.takeIf { it.isNotEmpty() }?.let {
                            Text("Điều chỉnh: ${adjustmentMessage(it)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (event.repeat != EventRepeat.NONE && detail.next == null) {
                        Text("Không còn lần lặp nào trong phạm vi 1900–2100.")
                    }
                }
                if (event.note.isNotBlank()) {
                    HorizontalDivider(color = colors.surfaceVariant)
                    Text("Ghi chú", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                    Text(event.note)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { actions.onEdit(event) }) { Text("Sửa") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { confirmDelete = true }) {
                    Text("Xóa", color = colors.error)
                }
                TextButton(onClick = actions.onCloseDetail) { Text("Đóng") }
            }
        }
    )
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Xóa sự kiện?") },
            text = { Text("Xóa \"${event.title}\"? Thao tác này không hoàn tác được.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    actions.onDelete(event.id)
                }) { Text("Xóa sự kiện") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun EventEditorScreen(
    editor: EventEditorState,
    saving: Boolean,
    message: String?,
    actions: EventActions
) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = actions.onCloseEditor) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Hủy")
            }
            Text(
                if (editor.id == 0L) "Thêm sự kiện" else "Sửa sự kiện",
                Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
        message?.let {
            Text(
                it,
                Modifier.padding(horizontal = 18.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.error
            )
        }
        Surface(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 1.dp
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = editor.title,
                    onValueChange = actions.onTitle,
                    modifier = Modifier.fillMaxWidth().testTag("event-title"),
                    label = { Text("Tên sự kiện") },
                    singleLine = true,
                    isError = editor.titleError != null
                )
                editor.titleError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = colors.error)
                }
                Text("Loại lịch", style = MaterialTheme.typography.titleMedium)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (editor.calendar == EventCalendar.SOLAR) {
                        Button(onClick = { actions.onCalendar(EventCalendar.SOLAR) }, modifier = Modifier.weight(1f)) {
                            Text("Dương lịch")
                        }
                    } else {
                        OutlinedButton(onClick = { actions.onCalendar(EventCalendar.SOLAR) }, modifier = Modifier.weight(1f)) {
                            Text("Dương lịch")
                        }
                    }
                    if (editor.calendar == EventCalendar.LUNAR) {
                        Button(onClick = { actions.onCalendar(EventCalendar.LUNAR) }, modifier = Modifier.weight(1f)) {
                            Text("Âm lịch")
                        }
                    } else {
                        OutlinedButton(onClick = { actions.onCalendar(EventCalendar.LUNAR) }, modifier = Modifier.weight(1f)) {
                            Text("Âm lịch")
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editor.day,
                        onValueChange = { value ->
                            if (value.length <= 2 && value.all { it.isDigit() }) actions.onDay(value)
                        },
                        modifier = Modifier.weight(1f).testTag("event-day"),
                        label = { Text("Ngày") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = editor.dateError != null
                    )
                    OutlinedTextField(
                        value = editor.month,
                        onValueChange = { value ->
                            if (value.length <= 2 && value.all { it.isDigit() }) actions.onMonth(value)
                        },
                        modifier = Modifier.weight(1f).testTag("event-month"),
                        label = { Text("Tháng") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = editor.dateError != null
                    )
                }
                OutlinedTextField(
                    value = editor.year,
                    onValueChange = { value ->
                        if (value.length <= 4 && value.all { it.isDigit() }) actions.onYear(value)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("event-year"),
                    label = { Text("Năm") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = editor.dateError != null
                )
                editor.dateError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = colors.error)
                }
                if (editor.calendar == EventCalendar.LUNAR) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = editor.leap,
                            onCheckedChange = actions.onLeap,
                            enabled = editor.leapAvailable
                        )
                        Text("Tháng nhuận", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        "Chọn tháng nhuận khi năm âm và tháng đã nhập có tháng nhuận.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                editor.preview?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                TextButton(onClick = actions.onUseToday) { Text("Dùng ngày hôm nay") }
                Text("Lặp lại", style = MaterialTheme.typography.titleMedium)
                EventRepeat.entries.forEach { rule ->
                    Row(
                        Modifier.fillMaxWidth()
                            .testTag("event-repeat-${rule.name}")
                            .selectable(
                                selected = editor.repeat == rule,
                                onClick = { actions.onRepeat(rule) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = editor.repeat == rule, onClick = null)
                        Text(rule.label, Modifier.padding(start = 6.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Text("Nhắc nhở", style = MaterialTheme.typography.titleMedium)
                ReminderChoice.entries.forEach { choice ->
                    Row(
                        Modifier.fillMaxWidth()
                            .testTag("event-reminder-${choice.name}")
                            .selectable(
                                selected = editor.reminderChoice == choice,
                                onClick = { actions.onReminderChoice(choice) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = editor.reminderChoice == choice, onClick = null)
                        Text(choice.label, Modifier.padding(start = 6.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
                if (editor.reminderChoice == ReminderChoice.CUSTOM) {
                    OutlinedTextField(
                        value = editor.customReminderDays,
                        onValueChange = { value ->
                            if (value.length <= 2 && value.all { it.isDigit() }) actions.onCustomReminderDays(value)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("event-reminder-days"),
                        label = { Text("Số ngày trước") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = editor.reminderError != null
                    )
                }
                editor.reminderError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = colors.error)
                }
                Text(
                    "Giờ nhắc lấy theo cài đặt chung trong Cài đặt. Quyền thông báo và báo thức chính xác được quản lý ở đó.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                OutlinedTextField(
                    value = editor.note,
                    onValueChange = actions.onNote,
                    modifier = Modifier.fillMaxWidth().testTag("event-note"),
                    label = { Text("Ghi chú") },
                    minLines = 2
                )
                Text(
                    "Quy tắc điều chỉnh: tháng dương thiếu ngày dùng ngày cuối tháng; tháng âm thiếu ngày dùng ngày cuối tháng; năm không có tháng nhuận gốc dùng tháng thường cùng số. Điều chỉnh được ghi chú trên sự kiện.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                Button(
                    onClick = actions.onSave,
                    enabled = !saving,
                    modifier = Modifier.fillMaxWidth().testTag("event-save")
                ) {
                    if (saving) {
                        CircularProgressIndicator(
                            Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Đang lưu…")
                    } else {
                        Text("Lưu sự kiện")
                    }
                }
            }
        }
    }
}

@Composable
internal fun UpcomingEventsSection(
    occurrences: List<EventOccurrence>,
    from: LocalDate,
    live: Boolean,
    onSelectDate: (LocalDate) -> Unit
) {
    if (occurrences.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Sự kiện của bạn", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        if (!live) {
            Text(
                "Tính từ ngày đang xem",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        occurrences.forEachIndexed { index, occurrence ->
            if (index > 0) HorizontalDivider(color = colors.surfaceVariant)
            val days = ChronoUnit.DAYS.between(from, occurrence.date).toInt()
            val countdown = when {
                days <= 0 -> if (live) "Hôm nay" else "Trong ngày"
                days == 1 -> "Ngày mai"
                else -> "Còn $days ngày"
            }
            Row(
                Modifier.fillMaxWidth().testTag("event-upcoming-${occurrence.event.id}")
                    .clickable(onClickLabel = "Xem ngày") { onSelectDate(occurrence.date) }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(occurrence.event.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        formatEventDate(occurrence.date),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    adjustmentMessage(occurrence.adjustments)?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = colors.primary)
                    }
                }
                Text(
                    countdown,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}
