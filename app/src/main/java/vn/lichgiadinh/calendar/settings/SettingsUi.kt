package vn.lichgiadinh.calendar.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import vn.lichgiadinh.calendar.notifications.canScheduleExactAlarms
import vn.lichgiadinh.calendar.notifications.formatReminderTime
import vn.lichgiadinh.calendar.notifications.hasNotificationPermission

data class SettingsActions(
    val onTime: (Int, Int) -> Unit = { _, _ -> },
    val onFirstDay: (Boolean) -> Unit = {},
    val onFullMoon: (Boolean) -> Unit = {},
    val onNewYearEve: (Boolean) -> Unit = {}
)

internal fun parseReminderTime(hour: String, minute: String): Pair<Int, Int>? {
    val h = hour.trim().toIntOrNull() ?: return null
    val m = minute.trim().toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h to m
}

@Composable
internal fun SettingsScreen(state: SettingsUiState, actions: SettingsActions) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var notificationsAllowed by remember { mutableStateOf(hasNotificationPermission(context)) }
    var exactAllowed by remember { mutableStateOf(canScheduleExactAlarms(context)) }
    val refreshPermissionState: () -> Unit = {
        notificationsAllowed = hasNotificationPermission(context)
        exactAllowed = canScheduleExactAlarms(context)
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshPermissionState()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { refreshPermissionState() }
    val settingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { refreshPermissionState() }

    fun openNotificationSettings() {
        val intent = Intent(AndroidSettings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(AndroidSettings.EXTRA_APP_PACKAGE, context.packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { settingsLauncher.launch(intent) }
    }

    fun openExactAlarmSettings() {
        val intent = Intent(
            AndroidSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { settingsLauncher.launch(intent) }.onFailure {
            val details = Intent(
                AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { settingsLauncher.launch(details) }
        }
    }

    var showTimeDialog by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "Cài đặt",
            Modifier.padding(horizontal = 18.dp).semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )
        if (state.loading) {
            Row(
                Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("Đang đọc cài đặt…", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            state.message?.let {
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
                    Text(
                        "Thông báo",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() }
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Giờ nhắc mặc định",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        TextButton(
                            onClick = { showTimeDialog = true },
                            modifier = Modifier.testTag("settings-time")
                        ) { Text(formatReminderTime(state.timeMinutes)) }
                    }
                    HorizontalDivider(color = colors.surfaceVariant)
                    SettingSwitch(
                        title = "Nhắc mùng 1",
                        subtitle = "Mùng 1 âm lịch hằng tháng.",
                        checked = state.remindFirstDay,
                        tag = "settings-first-day",
                        onChange = actions.onFirstDay
                    )
                    SettingSwitch(
                        title = "Nhắc ngày rằm",
                        subtitle = "Ngày 15 âm lịch hằng tháng.",
                        checked = state.remindFullMoon,
                        tag = "settings-full-moon",
                        onChange = actions.onFullMoon
                    )
                    SettingSwitch(
                        title = "Nhắc giao thừa",
                        subtitle = "Ngày cuối cùng của năm âm lịch.",
                        checked = state.remindNewYearEve,
                        tag = "settings-new-year-eve",
                        onChange = actions.onNewYearEve
                    )
                    HorizontalDivider(color = colors.surfaceVariant)
                    Text("Quyền thông báo", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Quyền thông báo: ${if (notificationsAllowed) "Đã cấp" else "Chưa cấp"}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (notificationsAllowed) colors.primary else colors.error
                    )
                    Text(
                        if (notificationsAllowed) {
                            "Thông báo nhắc sẽ hiển thị trên thiết bị khi đến giờ."
                        } else {
                            "Khi chưa cấp quyền, ứng dụng không thể hiện thông báo nhắc. Bạn có thể cấp lại trong Cài đặt hệ thống."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    if (!notificationsAllowed) {
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    openNotificationSettings()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("settings-allow-notifications")
                        ) { Text("Cho phép thông báo") }
                        TextButton(
                            onClick = { openNotificationSettings() },
                            modifier = Modifier.testTag("settings-open-notification-settings")
                        ) { Text("Mở cài đặt thông báo") }
                    }
                    HorizontalDivider(color = colors.surfaceVariant)
                    Text("Báo thức chính xác", style = MaterialTheme.typography.titleMedium)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Text(
                            "Báo thức chính xác: ${if (exactAllowed) "Đã cho phép" else "Chưa cho phép"}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (exactAllowed) colors.primary else colors.error
                        )
                    }
                    Text(
                        "Từ Android 12, hệ điều hành có thể giới hạn báo thức chính xác. Nếu chưa cấp quyền, nhắc vẫn hoạt động nhưng có thể đến trễ vài phút. Một số hãng còn tối ưu pin; nên cho phép ứng dụng chạy nền nếu nhắc bị trễ.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAllowed) {
                        Button(
                            onClick = { openExactAlarmSettings() },
                            modifier = Modifier.fillMaxWidth().testTag("settings-exact-alarm")
                        ) { Text("Cho phép báo thức chính xác") }
                    }
                    Text(
                        "Giờ nhắc tính theo múi giờ Việt Nam (UTC+7). Thông báo chỉ được lập và hiển thị trên thiết bị.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
    if (showTimeDialog) {
        TimeReminderDialog(
            initialMinutes = state.timeMinutes,
            onDismiss = { showTimeDialog = false },
            onSave = { hour, minute ->
                actions.onTime(hour, minute)
                showTimeDialog = false
            }
        )
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth()
            .testTag(tag)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun TimeReminderDialog(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    var hour by remember { mutableStateOf((initialMinutes / 60).toString()) }
    var minute by remember { mutableStateOf((initialMinutes % 60).toString()) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Đổi giờ nhắc") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hour,
                        onValueChange = { value ->
                            if (value.length <= 2 && value.all { it.isDigit() }) {
                                hour = value
                                error = null
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("settings-hour"),
                        label = { Text("Giờ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = error != null
                    )
                    OutlinedTextField(
                        value = minute,
                        onValueChange = { value ->
                            if (value.length <= 2 && value.all { it.isDigit() }) {
                                minute = value
                                error = null
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("settings-minute"),
                        label = { Text("Phút") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = error != null
                    )
                }
                error?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                Text(
                    "Giờ Việt Nam (UTC+7).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = parseReminderTime(hour, minute)
                if (parsed == null) {
                    error = "Giờ 0–23, phút 0–59."
                } else {
                    onSave(parsed.first, parsed.second)
                }
            }) { Text("Lưu") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}
