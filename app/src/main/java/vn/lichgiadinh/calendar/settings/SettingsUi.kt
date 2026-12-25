package vn.lichgiadinh.calendar.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import vn.lichgiadinh.astrology.BirthInput
import vn.lichgiadinh.astrology.BirthReading
import vn.lichgiadinh.calendar.AppPalette
import vn.lichgiadinh.calendar.AppThemeMode
import vn.lichgiadinh.calendar.notifications.canScheduleExactAlarms
import vn.lichgiadinh.calendar.notifications.formatReminderTime
import vn.lichgiadinh.calendar.notifications.hasNotificationPermission
import vn.lichgiadinh.calendar.updates.UpdateActions
import vn.lichgiadinh.calendar.updates.UpdateSection
import vn.lichgiadinh.calendar.updates.UpdateUiState

data class SettingsActions(
    val onTime: (Int, Int) -> Unit = { _, _ -> },
    val onFirstDay: (Boolean) -> Unit = {},
    val onFullMoon: (Boolean) -> Unit = {},
    val onNewYearEve: (Boolean) -> Unit = {},
    val onPalette: (AppPalette) -> Unit = {},
    val onThemeMode: (AppThemeMode) -> Unit = {},
    val onLunarMonthStyle: (LunarMonthStyle) -> Unit = {},
    val onWeekStart: (WeekStart) -> Unit = {},
    val onTimezone: (CalendarTimezone) -> Unit = {},
    val onLanguage: (AppLanguage) -> Unit = {},
    val onStartTab: (StartTab) -> Unit = {},
    val onSaveSolarBirth: (LocalDate) -> Unit = {},
    val onSaveLunarBirthYear: (String) -> Unit = {}
)

internal fun parseReminderTime(hour: String, minute: String): Pair<Int, Int>? {
    val h = hour.trim().toIntOrNull() ?: return null
    val m = minute.trim().toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h to m
}

@Composable
internal fun SettingsScreen(
    state: SettingsUiState,
    actions: SettingsActions,
    updateState: UpdateUiState = UpdateUiState(),
    updateActions: UpdateActions = UpdateActions()
) {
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

    val appSettings = state.appSettings
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "0.11.0"
    }
    var showTimeDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacy by rememberSaveable { mutableStateOf(false) }
    var showLicenses by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            uiText("Cài đặt", "Settings"),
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
                Text(uiText("Đang đọc cài đặt…", "Loading settings…"), style = MaterialTheme.typography.bodyMedium)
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
            SettingsCard(uiText("Thông báo", "Notifications")) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        uiText("Giờ nhắc mặc định", "Default reminder time"),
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
                    title = uiText("Nhắc mùng 1", "Remind on lunar day 1"),
                    subtitle = uiText("Mùng 1 âm lịch hằng tháng.", "The 1st day of each lunar month."),
                    checked = state.remindFirstDay,
                    tag = "settings-first-day",
                    onChange = actions.onFirstDay
                )
                SettingSwitch(
                    title = uiText("Nhắc ngày rằm", "Remind on full moon"),
                    subtitle = uiText("Ngày 15 âm lịch hằng tháng.", "The 15th day of each lunar month."),
                    checked = state.remindFullMoon,
                    tag = "settings-full-moon",
                    onChange = actions.onFullMoon
                )
                SettingSwitch(
                    title = uiText("Nhắc giao thừa", "Remind on New Year's Eve"),
                    subtitle = uiText("Ngày cuối cùng của năm âm lịch.", "The last day of the lunar year."),
                    checked = state.remindNewYearEve,
                    tag = "settings-new-year-eve",
                    onChange = actions.onNewYearEve
                )
                HorizontalDivider(color = colors.surfaceVariant)
                Text(uiText("Quyền thông báo", "Notification permission"), style = MaterialTheme.typography.titleMedium)
                Text(
                    uiText(
                        "Quyền thông báo: ${if (notificationsAllowed) "Đã cấp" else "Chưa cấp"}",
                        "Notification permission: ${if (notificationsAllowed) "Granted" else "Not granted"}"
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (notificationsAllowed) colors.primary else colors.error
                )
                Text(
                    uiText(
                        if (notificationsAllowed) {
                            "Thông báo nhắc sẽ hiển thị trên thiết bị khi đến giờ."
                        } else {
                            "Khi chưa cấp quyền, ứng dụng không thể hiện thông báo nhắc. Bạn có thể cấp lại trong Cài đặt hệ thống."
                        },
                        if (notificationsAllowed) {
                            "Reminders will appear on this device at the scheduled time."
                        } else {
                            "Without permission the app cannot show reminders. You can grant it again in system settings."
                        }
                    ),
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
                    ) { Text(uiText("Cho phép thông báo", "Allow notifications")) }
                    TextButton(
                        onClick = { openNotificationSettings() },
                        modifier = Modifier.testTag("settings-open-notification-settings")
                    ) { Text(uiText("Mở cài đặt thông báo", "Open notification settings")) }
                }
                HorizontalDivider(color = colors.surfaceVariant)
                Text(uiText("Báo thức chính xác", "Exact alarms"), style = MaterialTheme.typography.titleMedium)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Text(
                        uiText(
                            "Báo thức chính xác: ${if (exactAllowed) "Đã cho phép" else "Chưa cho phép"}",
                            "Exact alarms: ${if (exactAllowed) "Allowed" else "Not allowed"}"
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (exactAllowed) colors.primary else colors.error
                    )
                }
                Text(
                    uiText(
                        "Từ Android 12, hệ điều hành có thể giới hạn báo thức chính xác. Nếu chưa cấp quyền, nhắc vẫn hoạt động nhưng có thể đến trễ vài phút. Một số hãng còn tối ưu pin; nên cho phép ứng dụng chạy nền nếu nhắc bị trễ.",
                        "From Android 12, the system may restrict exact alarms. Without it reminders still work but can arrive a few minutes late. Some manufacturers also optimize battery; allow background activity if reminders are delayed."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAllowed) {
                    Button(
                        onClick = { openExactAlarmSettings() },
                        modifier = Modifier.fillMaxWidth().testTag("settings-exact-alarm")
                    ) { Text(uiText("Cho phép báo thức chính xác", "Allow exact alarms")) }
                }
                Text(
                    uiText(
                        "Giờ nhắc tính theo múi giờ đã chọn. Thông báo chỉ được lập và hiển thị trên thiết bị.",
                        "Reminder time follows the selected time zone. Notifications are scheduled and shown only on this device."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            SettingsCard(uiText("Giao diện", "Appearance")) {
                Text(uiText("Màu chủ đạo", "Accent color"), style = MaterialTheme.typography.titleMedium)
                PaletteGrid(
                    selected = appSettings.palette,
                    onSelect = actions.onPalette
                )
                Text(uiText("Chế độ hiển thị", "Display mode"), style = MaterialTheme.typography.titleMedium)
                ChoiceList(
                    options = AppThemeMode.entries,
                    selected = appSettings.themeMode,
                    label = { mode -> uiText(mode.label, when (mode) {
                        AppThemeMode.SYSTEM -> "System default"
                        AppThemeMode.LIGHT -> "Light"
                        AppThemeMode.DARK -> "Dark"
                    }) },
                    tag = { mode -> "settings-theme-${mode.name}" },
                    onSelect = actions.onThemeMode
                )
            }
            SettingsCard(uiText("Cấu hình lịch", "Calendar settings")) {
                Text(uiText("Tên tháng âm", "Lunar month naming"), style = MaterialTheme.typography.titleMedium)
                ChoiceList(
                    options = LunarMonthStyle.entries,
                    selected = appSettings.lunarMonthStyle,
                    label = { style ->
                        uiText(style.label, when (style) {
                            LunarMonthStyle.NUMBER -> "Numbers (month 1)"
                            LunarMonthStyle.TRADITIONAL -> "Traditional (month Giêng)"
                        })
                    },
                    tag = { style -> "settings-lunar-style-${style.name}" },
                    onSelect = actions.onLunarMonthStyle
                )
                Text(uiText("Thứ bắt đầu tuần", "Week starts on"), style = MaterialTheme.typography.titleMedium)
                ChoiceList(
                    options = WeekStart.entries,
                    selected = appSettings.weekStart,
                    label = { start -> uiText(start.label, if (start == WeekStart.MONDAY) "Monday" else "Sunday") },
                    tag = { start -> "settings-week-start-${start.name}" },
                    onSelect = actions.onWeekStart
                )
                Text(uiText("Múi giờ tính lịch", "Calendar time zone"), style = MaterialTheme.typography.titleMedium)
                ChoiceList(
                    options = CalendarTimezone.entries,
                    selected = appSettings.timezone,
                    label = { tz -> uiText(tz.label, if (tz == CalendarTimezone.VIETNAM) "Asia/Ho_Chi_Minh (UTC+7)" else "Device time zone") },
                    tag = { tz -> "settings-timezone-${tz.name}" },
                    onSelect = actions.onTimezone
                )
                Text(
                    uiText(
                        "Mặc định Asia/Ho_Chi_Minh (UTC+7) cho nghiệp vụ lịch Việt Nam. Đổi múi giờ cũng đổi cách xác định ngày hiện tại và giờ nhắc.",
                        "Defaults to Asia/Ho_Chi_Minh (UTC+7) for Vietnamese calendar calculations. Changing it also changes how today and reminder times are determined."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                Text(uiText("Ngôn ngữ", "Language"), style = MaterialTheme.typography.titleMedium)
                ChoiceList(
                    options = AppLanguage.entries,
                    selected = appSettings.language,
                    label = { language -> language.label },
                    tag = { language -> "settings-language-${language.name}" },
                    onSelect = actions.onLanguage
                )
                Text(
                    uiText(
                        "Tiếng Việt là ngôn ngữ chính. English hiện áp dụng cho điều hướng và màn Cài đặt.",
                        "Vietnamese is the primary language. English currently applies to navigation and Settings."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                Text(uiText("Mở ứng dụng vào", "Open app on"), style = MaterialTheme.typography.titleMedium)
                ChoiceList(
                    options = StartTab.entries,
                    selected = appSettings.startTab,
                    label = { tab -> uiText(tab.label, when (tab) {
                        StartTab.TODAY -> "Today"
                        StartTab.CALENDAR -> "Calendar"
                        StartTab.WEATHER -> "Weather"
                        StartTab.EVENTS -> "Events"
                    }) },
                    tag = { tab -> "settings-start-tab-${tab.name}" },
                    onSelect = actions.onStartTab
                )
            }
            SettingsCard(uiText("Tuổi của bạn", "Your age")) {
                BirthSection(state, actions)
            }
            SettingsCard(uiText("Cập nhật ứng dụng", "App updates")) {
                UpdateSection(updateState, updateActions)
            }
            SettingsCard(uiText("Thông tin ứng dụng", "About")) {
                Text(
                    uiText("Lịch Gia Đình", "Lịch Gia Đình (Family Calendar)"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    uiText("Phiên bản $versionName", "Version $versionName"),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    uiText("Nhà phát triển: ThanhTaxiXanh", "Developer: ThanhTaxiXanh"),
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(
                    onClick = { showPrivacy = true },
                    modifier = Modifier.testTag("settings-privacy")
                ) { Text(uiText("Chính sách riêng tư", "Privacy policy")) }
                TextButton(
                    onClick = { showLicenses = true },
                    modifier = Modifier.testTag("settings-licenses")
                ) { Text(uiText("Giấy phép thư viện", "Library licenses")) }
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
    if (showPrivacy) {
        TextInfoDialog(
            title = uiText("Chính sách riêng tư", "Privacy policy"),
            text = privacyPolicyText(),
            onDismiss = { showPrivacy = false }
        )
    }
    if (showLicenses) {
        TextInfoDialog(
            title = uiText("Giấy phép thư viện", "Library licenses"),
            text = licensesText(versionName),
            onDismiss = { showLicenses = false }
        )
    }
}

@Composable
private fun privacyPolicyText(): String = if (LocalAppLanguage.current == AppLanguage.ENGLISH) {
    "Lịch Gia Đình stores calendar selections, events, reminder settings, app settings, your birth details (solar date or lunar birth year) and prayer details (host name, address) locally on this device; birth and prayer details are never sent over the network. No account, ads or tracking SDK is used. When you search a place, use GPS or refresh weather, the selected place coordinates are sent to Open-Meteo; weather and AQI results are cached locally. When you check for app updates or enable automatic updates, the app reads GitHub Releases metadata and downloads the update APK from GitHub; no personal data is sent. Reminder notifications are scheduled on the device with AlarmManager. There is no project server and no automatic cloud backup."
} else {
    "Lịch Gia Đình lưu ngày chọn, sự kiện, cài đặt nhắc, cài đặt ứng dụng, thông tin tuổi (ngày sinh dương hoặc năm sinh âm) và thông tin khấn (tên chủ lễ, địa chỉ) trên thiết bị; thông tin tuổi và thông tin khấn không bao giờ được gửi qua mạng. Không cần tài khoản, không quảng cáo, không SDK theo dõi. Khi bạn tìm địa điểm, dùng GPS hoặc làm mới thời tiết, tọa độ địa điểm được gửi tới Open-Meteo; kết quả thời tiết và AQI được lưu cục bộ. Khi bạn kiểm tra cập nhật hoặc bật tự động cập nhật, ứng dụng đọc thông tin bản phát hành trên GitHub Releases và tải APK cập nhật từ GitHub; không gửi dữ liệu cá nhân. Thông báo nhắc được lập trên thiết bị bằng AlarmManager. Không có máy chủ của dự án và không tự động sao lưu lên đám mây."
}

@Composable
private fun licensesText(versionName: String): String = if (LocalAppLanguage.current == AppLanguage.ENGLISH) {
    "Lịch Gia Đình $versionName uses: Jetpack Compose, AndroidX, Room, DataStore, Navigation, Lifecycle (Apache License 2.0); OkHttp (Apache License 2.0); kotlinx.serialization (Apache License 2.0); Gradle Wrapper (Apache License 2.0); Robolectric for tests (MIT License). Weather and air quality data: Open-Meteo (CC BY 4.0) and Open-Meteo / CAMS ENSEMBLE. The free Open-Meteo API is for non-commercial use; commercial use requires a paid Open-Meteo plan. Lunar and Can Chi calculations are original project code based on Jean Meeus algorithms as documented in the project."
} else {
    "Lịch Gia Đình $versionName sử dụng: Jetpack Compose, AndroidX, Room, DataStore, Navigation, Lifecycle (Apache License 2.0); OkHttp (Apache License 2.0); kotlinx.serialization (Apache License 2.0); Gradle Wrapper (Apache License 2.0); Robolectric cho kiểm thử (MIT License). Dữ liệu thời tiết và chất lượng không khí: Open-Meteo (CC BY 4.0) và Open-Meteo / CAMS ENSEMBLE. API miễn phí Open-Meteo dành cho mục đích phi thương mại; sử dụng thương mại cần gói trả phí. Thuật toán lịch âm và Can Chi là mã nguồn của dự án dựa trên Jean Meeus như ghi trong tài liệu."
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() }
            )
            content()
        }
    }
}

@Composable
private fun PaletteGrid(
    selected: AppPalette,
    onSelect: (AppPalette) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth < 340.dp || LocalDensity.current.fontScale >= 1.5f) 1 else 2
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppPalette.entries.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { palette ->
                        PaletteCard(
                            palette = palette,
                            selected = palette == selected,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelect(palette) }
                        )
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun PaletteCard(
    palette: AppPalette,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.testTag("settings-palette-${palette.name}")
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.primaryContainer else colors.surfaceVariant,
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, colors.primary) else null
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(26.dp)
                    .background(palette.lightPrimary, CircleShape)
                    .border(1.dp, colors.outline, CircleShape)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                palette.label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun <T> ChoiceList(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    tag: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        options.forEach { option ->
            Row(
                Modifier.fillMaxWidth().testTag(tag(option))
                    .selectable(
                        selected = option == selected,
                        role = Role.RadioButton,
                        onClick = { onSelect(option) }
                    )
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = option == selected, onClick = null)
                Text(
                    label(option),
                    Modifier.padding(start = 6.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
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

private enum class BirthMode { SOLAR, LUNAR }

private val birthDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ROOT)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthSection(state: SettingsUiState, actions: SettingsActions) {
    val colors = MaterialTheme.colorScheme
    val saved = state.birthProfile
    var mode by remember(saved) {
        mutableStateOf(if (saved is BirthInput.LunarYear) BirthMode.LUNAR else BirthMode.SOLAR)
    }
    var solarDate by remember(saved) { mutableStateOf((saved as? BirthInput.Solar)?.date) }
    var lunarText by remember(saved) {
        mutableStateOf((saved as? BirthInput.LunarYear)?.year?.toString() ?: "")
    }
    var showPicker by rememberSaveable { mutableStateOf(false) }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (mode == BirthMode.SOLAR) {
            Button(
                onClick = { mode = BirthMode.SOLAR },
                modifier = Modifier.weight(1f).testTag("settings-birth-mode-SOLAR")
            ) { Text(uiText("Ngày sinh dương", "Solar date")) }
        } else {
            OutlinedButton(
                onClick = { mode = BirthMode.SOLAR },
                modifier = Modifier.weight(1f).testTag("settings-birth-mode-SOLAR")
            ) { Text(uiText("Ngày sinh dương", "Solar date")) }
        }
        if (mode == BirthMode.LUNAR) {
            Button(
                onClick = { mode = BirthMode.LUNAR },
                modifier = Modifier.weight(1f).testTag("settings-birth-mode-LUNAR")
            ) { Text(uiText("Năm sinh âm", "Lunar year")) }
        } else {
            OutlinedButton(
                onClick = { mode = BirthMode.LUNAR },
                modifier = Modifier.weight(1f).testTag("settings-birth-mode-LUNAR")
            ) { Text(uiText("Năm sinh âm", "Lunar year")) }
        }
    }
    if (mode == BirthMode.SOLAR) {
        Text(
            solarDate?.let {
                uiText(
                    "Ngày sinh dương: ${it.format(birthDateFormatter)}",
                    "Solar birth date: ${it.format(birthDateFormatter)}"
                )
            } ?: uiText("Chưa chọn ngày sinh.", "No birth date selected."),
            style = MaterialTheme.typography.bodyLarge
        )
        Button(
            onClick = { showPicker = true },
            modifier = Modifier.fillMaxWidth().testTag("settings-birth-pick-date")
        ) { Text(uiText("Chọn ngày sinh", "Choose birth date")) }
        if (solarDate != null) {
            Button(
                onClick = { actions.onSaveSolarBirth(solarDate!!) },
                modifier = Modifier.fillMaxWidth().testTag("settings-birth-save")
            ) { Text(uiText("Lưu ngày sinh", "Save birth date")) }
        }
    } else {
        OutlinedTextField(
            value = lunarText,
            onValueChange = { value ->
                if (value.length <= 4 && value.all { it.isDigit() }) lunarText = value
            },
            modifier = Modifier.fillMaxWidth().testTag("settings-birth-lunar-year"),
            label = { Text(uiText("Năm sinh âm", "Lunar birth year")) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = state.birthError != null
        )
        Button(
            onClick = { actions.onSaveLunarBirthYear(lunarText) },
            modifier = Modifier.fillMaxWidth().testTag("settings-birth-save")
        ) { Text(uiText("Lưu năm sinh", "Save birth year")) }
    }
    state.birthError?.let {
        Text(it, style = MaterialTheme.typography.bodySmall, color = colors.error)
    }
    state.birthReading?.let { reading ->
        BirthResult(reading, state.appSettings.lunarMonthStyle)
    }
    Text(
        uiText(
            "Quy tắc: tuổi dương tính đủ năm theo ngày sinh dương; tuổi âm (tuổi mụ) tính theo năm âm Việt Nam và tăng từ Tết. Khi chỉ nhập năm sinh âm, tuổi dương là ước tính. Can Chi, con giáp theo năm âm sinh; ngũ hành nạp âm theo bảng 60 năm; tam hợp, lục hợp, tương xung theo 12 chi. Thông tin chỉ để tham khảo văn hóa, không phải dự báo khoa học.",
            "Rules: solar age counts full solar years from the solar birth date; lunar age (tuổi mụ) follows the Vietnamese lunar year and increases at Tết. With a lunar birth year only, solar age is an estimate. Can Chi and zodiac use the birth lunar year; nạp âm element uses the 60-year table; tam hợp, lục hợp and tương xung use the 12 branches. For cultural reference only, not a scientific forecast."
        ),
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant
    )
    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = solarDate?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        solarDate = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showPicker = false
                }) { Text(uiText("Chọn", "Select")) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text(uiText("Hủy", "Cancel")) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun BirthResult(reading: BirthReading, lunarMonthStyle: LunarMonthStyle) {
    val colors = MaterialTheme.colorScheme
    HorizontalDivider(color = colors.surfaceVariant)
    Text(uiText("Kết quả", "Reading"), style = MaterialTheme.typography.titleMedium)
    val solarAge = if (reading.solarAgeIsEstimate) {
        uiText(
            "Tuổi dương (ước tính): ${reading.solarAge}",
            "Solar age (estimated): ${reading.solarAge}"
        )
    } else {
        uiText("Tuổi dương: ${reading.solarAge}", "Solar age: ${reading.solarAge}")
    }
    val rows = listOf(
        solarAge,
        uiText("Tuổi âm (tuổi mụ): ${reading.lunarAge}", "Lunar age: ${reading.lunarAge}"),
        uiText("Can Chi: ${reading.canChi}", "Can Chi: ${reading.canChi}"),
        uiText("Con giáp: ${reading.zodiac}", "Zodiac animal: ${reading.zodiac}"),
        uiText(
            "Ngũ hành nạp âm: ${reading.napAmElement} (${reading.napAmName})",
            "Nạp âm element: ${reading.napAmElement} (${reading.napAmName})"
        ),
        uiText("Tam hợp: ${reading.tamHop.joinToString(", ")}", "Tam hợp: ${reading.tamHop.joinToString(", ")}"),
        uiText("Lục hợp: ${reading.lucHop}", "Lục hợp: ${reading.lucHop}"),
        uiText("Tương xung: ${reading.tuongXung}", "Tương xung: ${reading.tuongXung}")
    )
    rows.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
    reading.birthLunarDate?.let { lunar ->
        val lunarLabel = uiText(
            "Âm lịch sinh: Ngày ${lunar.day} tháng ${lunarMonthName(lunar.month, lunarMonthStyle)}" +
                "${if (lunar.leap) " nhuận" else ""} năm ${lunar.year}",
            "Lunar birth date: day ${lunar.day}, month ${lunarMonthName(lunar.month, lunarMonthStyle)}" +
                "${if (lunar.leap) " leap" else ""}, year ${lunar.year}"
        )
        Text(lunarLabel, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}

@Composable
private fun TextInfoDialog(title: String, text: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) { Text(text, style = MaterialTheme.typography.bodyMedium) } },
        confirmButton = { TextButton(onClick = onDismiss) { Text(uiText("Đóng", "Close")) } }
    )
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
    val hourError = uiText("Giờ 0–23, phút 0–59.", "Hour 0–23, minute 0–59.")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(uiText("Đổi giờ nhắc", "Change reminder time")) },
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
                        label = { Text(uiText("Giờ", "Hour")) },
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
                        label = { Text(uiText("Phút", "Minute")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = error != null
                    )
                }
                error?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                Text(
                    uiText("Giờ theo múi giờ tính lịch đã chọn.", "Time follows the selected calendar time zone."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = parseReminderTime(hour, minute)
                if (parsed == null) {
                    error = hourError
                } else {
                    onSave(parsed.first, parsed.second)
                }
            }) { Text(uiText("Lưu", "Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(uiText("Hủy", "Cancel")) }
        }
    )
}
