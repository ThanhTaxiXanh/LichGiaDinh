package vn.lichgiadinh.calendar.prayers

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import vn.lichgiadinh.calendar.settings.uiText
import vn.lichgiadinh.engine.CanChi
import vn.lichgiadinh.engine.VietnameseCalendar

data class PrayerActions(
    val onBack: () -> Unit = {},
    val onQuery: (String) -> Unit = {},
    val onDate: (LocalDate) -> Unit = {},
    val onStepDate: (Long) -> Unit = {},
    val onToday: () -> Unit = {},
    val onOpenDetail: (String) -> Unit = {},
    val onCloseDetail: () -> Unit = {},
    val onOpenProfile: () -> Unit = {},
    val onCloseProfile: () -> Unit = {},
    val onHostName: (String) -> Unit = {},
    val onAddress: (String) -> Unit = {},
    val onSaveProfile: () -> Unit = {}
}

private val prayerDateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ROOT)

internal fun formatPrayerDate(date: LocalDate): String = date.format(prayerDateFormat)

internal fun shareIntentFor(text: String): Intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_TEXT, text)
}

internal fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

internal fun shareText(context: Context, text: String) {
    val chooser = Intent.createChooser(shareIntentFor(text), "Chia sẻ văn khấn").apply {
        if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(chooser) }
}

@Composable
internal fun PrayerScreen(
    state: PrayerUiState,
    actions: PrayerActions
) {
    val prayer = state.detailId?.let(PrayerLibrary::byId)
    BackHandler {
        if (prayer != null) actions.onCloseDetail() else actions.onBack()
    }
    if (prayer != null) {
        PrayerDetailScreen(state, prayer, actions)
    } else {
        PrayerListScreen(state, actions)
    }
    if (state.editingProfile) {
        PrayerProfileDialog(state, actions)
    }
}

@Composable
private fun PrayerListScreen(state: PrayerUiState, actions: PrayerActions) {
    val colors = MaterialTheme.colorScheme
    val results = remember(state.query) { PrayerEngine.search(state.query) }
    val matches = remember(state.date) { PrayerEngine.matchingPrayers(state.date) }
    val matchIds = matches.map { it.id }.toSet()
    val lunar = remember(state.date) {
        runCatching { VietnameseCalendar.solarToLunar(state.date) }.getOrNull()
    }
    val canChiYear = remember(lunar) { lunar?.let { CanChi.year(it.year) } }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = actions.onBack,
                modifier = Modifier.testTag("prayer-back")
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, uiText("Quay lại", "Back")) }
            Text(
                uiText("Văn khấn", "Prayers"),
                Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            TextButton(
                onClick = actions.onOpenProfile,
                modifier = Modifier.testTag("prayer-profile")
            ) { Text(uiText("Thông tin khấn", "Details")) }
        }
        Surface(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 1.dp
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    uiText("Ngày khấn", "Prayer date"),
                    style = MaterialTheme.typography.titleMedium
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { actions.onStepDate(-1) },
                        modifier = Modifier.testTag("prayer-date-prev")
                    ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, uiText("Ngày trước", "Previous day")) }
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            formatPrayerDate(state.date),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            if (lunar != null && canChiYear != null) {
                                "Âm lịch: ${PrayerEngine.lunarDateText(lunar, canChiYear)}"
                            } else {
                                "Âm lịch: ngoài phạm vi 1900–2100"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                    IconButton(
                        onClick = { actions.onStepDate(1) },
                        modifier = Modifier.testTag("prayer-date-next")
                    ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, uiText("Ngày sau", "Next day")) }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (matches.isEmpty()) {
                            uiText("Không có dịp cố định cho ngày này.", "No fixed occasion for this date.")
                        } else {
                            uiText(
                                "Dịp phù hợp: ${matches.joinToString(", ") { it.occasion.title }}",
                                "Matching occasions: ${matches.joinToString(", ") { it.occasion.title }}"
                            )
                        },
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (matches.isEmpty()) colors.onSurfaceVariant else colors.primary
                    )
                    TextButton(
                        onClick = actions.onToday,
                        modifier = Modifier.testTag("prayer-date-today")
                    ) { Text(uiText("Hôm nay", "Today")) }
                }
            }
        }
        Surface(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 1.dp
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val profile = state.profile
                if (profile.hostName.isBlank() && profile.address.isBlank()) {
                    Text(
                        uiText(
                            "Chưa nhập tên chủ lễ và địa chỉ. Bài khấn vẫn đọc được, chỉ thiếu phần xưng danh.",
                            "No host name or address saved yet. Prayers still work, only the identification line is omitted."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                } else {
                    if (profile.hostName.isNotBlank()) {
                        Text(
                            uiText("Chủ lễ: ${profile.hostName}", "Host: ${profile.hostName}"),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    if (profile.address.isNotBlank()) {
                        Text(
                            uiText("Địa chỉ: ${profile.address}", "Address: ${profile.address}"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
        OutlinedTextField(
            value = state.query,
            onValueChange = actions.onQuery,
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().testTag("prayer-search"),
            label = { Text(uiText("Tìm bài khấn", "Search prayers")) },
            placeholder = { Text(uiText("Tên bài, dịp, nội dung", "Title, occasion, text")) },
            singleLine = true,
            trailingIcon = if (state.query.isNotEmpty()) {
                {
                    TextButton(onClick = { actions.onQuery("") }) {
                        Text(uiText("Xóa", "Clear"))
                    }
                }
            } else {
                null
            }
        )
        if (state.message != null) {
            Text(
                state.message,
                Modifier.padding(horizontal = 18.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.error
            )
        }
        if (state.loading) {
            Row(
                Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text(uiText("Đang đọc thông tin khấn…", "Loading prayer details…"), style = MaterialTheme.typography.bodyMedium)
            }
        } else if (results.isEmpty()) {
            Text(
                uiText("Không tìm thấy bài khấn phù hợp.", "No matching prayer found."),
                Modifier.padding(horizontal = 18.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant
            )
        } else {
            results.forEach { prayer ->
                PrayerCard(
                    prayer = prayer,
                    matched = prayer.id in matchIds,
                    onClick = { actions.onOpenDetail(prayer.id) }
                )
            }
        }
        Text(
            uiText(
                "Tám bài khấn cổ truyền được biên soạn rút gọn để tham khảo văn hóa. Thông tin chủ lễ và địa chỉ chỉ lưu trên thiết bị, không gửi qua mạng.",
                "Eight traditional Vietnamese prayers abridged for cultural reference. Host name and address stay on this device and are never sent over the network."
            ),
            Modifier.padding(horizontal = 18.dp),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
    }
}

@Composable
private fun PrayerCard(prayer: Prayer, matched: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth()
            .testTag("prayer-item-${prayer.id}")
            .clickable(onClickLabel = uiText("Xem bài khấn", "Open prayer"), onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                prayer.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                prayer.occasion.title,
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary
            )
            Text(prayer.summary, style = MaterialTheme.typography.bodyMedium)
            if (matched) {
                Text(
                    uiText("Phù hợp ngày đang chọn", "Matches the selected date"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.primary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun PrayerDetailScreen(
    state: PrayerUiState,
    prayer: Prayer,
    actions: PrayerActions
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val personalized = remember(prayer.id, state.date, state.profile) {
        PrayerEngine.personalize(prayer, state.date, state.profile)
    }
    var copied by remember(personalized.fullText) { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = actions.onCloseDetail,
                modifier = Modifier.testTag("prayer-back")
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, uiText("Quay lại", "Back")) }
            Text(
                prayer.title,
                Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
        Surface(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 1.dp
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(prayer.occasion.title, style = MaterialTheme.typography.titleMedium, color = colors.primary)
                Text(prayer.occasion.rule, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Text(
                    uiText(
                        "Ngày khấn: ${formatPrayerDate(personalized.date)}",
                        "Prayer date: ${formatPrayerDate(personalized.date)}"
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Âm lịch: ${PrayerEngine.lunarDateText(personalized.lunar, personalized.canChiYear)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                val profile = state.profile
                if (profile.hostName.isNotBlank() && profile.address.isNotBlank()) {
                    Text(uiText("Chủ lễ: ${profile.hostName}", "Host: ${profile.hostName}"), style = MaterialTheme.typography.bodyMedium)
                    Text(uiText("Địa chỉ: ${profile.address}", "Address: ${profile.address}"), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                } else if (profile.hostName.isNotBlank()) {
                    Text(uiText("Chủ lễ: ${profile.hostName}", "Host: ${profile.hostName}"), style = MaterialTheme.typography.bodyMedium)
                    Text(uiText("Chưa nhập địa chỉ; bài khấn bỏ phần địa chỉ.", "No address saved; the address is omitted."), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                } else if (profile.address.isNotBlank()) {
                    Text(uiText("Địa chỉ: ${profile.address}", "Address: ${profile.address}"), style = MaterialTheme.typography.bodyMedium)
                    Text(uiText("Chưa nhập tên chủ lễ; bài khấn bỏ phần tên.", "No host name saved; the name is omitted."), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                } else {
                    Text(
                        uiText("Chưa nhập tên chủ lễ và địa chỉ; bài khấn bỏ phần xưng danh.", "No host name or address; the identification line is omitted."),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = actions.onOpenProfile,
                    modifier = Modifier.testTag("prayer-profile")
                ) { Text(uiText("Sửa thông tin khấn", "Edit prayer details")) }
            }
        }
        personalized.sections.forEach { section ->
            Column(
                Modifier.padding(horizontal = 18.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    section.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary
                )
                section.paragraphs.forEach { paragraph ->
                    Text(paragraph, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        Column(
            Modifier.padding(horizontal = 18.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                uiText("Lễ vật gợi ý", "Suggested offerings"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary
            )
            prayer.offerings.forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodyMedium)
            }
            prayer.note?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            Text(
                uiText("Nguồn: ${prayer.source}", "Source: ${prayer.source}"),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        Row(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    copyToClipboard(context, prayer.title, personalized.fullText)
                    copied = true
                },
                modifier = Modifier.weight(1f).testTag("prayer-copy")
            ) { Text(uiText("Sao chép", "Copy")) }
            OutlinedButton(
                onClick = { shareText(context, personalized.fullText) },
                modifier = Modifier.weight(1f).testTag("prayer-share")
            ) { Text(uiText("Chia sẻ", "Share")) }
        }
        if (copied) {
            Text(
                uiText("Đã sao chép bài khấn.", "Prayer copied."),
                Modifier.padding(horizontal = 18.dp).testTag("prayer-copied"),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.primary
            )
        }
        Text(
            uiText(
                "Nội dung chỉ để tham khảo văn hóa, không thay thế hướng dẫn của gia đình hay tôn giáo. Thông tin khấn lưu trên thiết bị, không gửi qua mạng.",
                "For cultural reference only; not a substitute for family or religious guidance. Prayer details stay on this device and are never sent over the network."
            ),
            Modifier.padding(horizontal = 18.dp),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
    }
}

@Composable
private fun PrayerProfileDialog(state: PrayerUiState, actions: PrayerActions) {
    AlertDialog(
        onDismissRequest = actions.onCloseProfile,
        title = { Text(uiText("Thông tin khấn", "Prayer details")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = state.hostNameInput,
                    onValueChange = actions.onHostName,
                    modifier = Modifier.fillMaxWidth().testTag("prayer-profile-host"),
                    label = { Text(uiText("Tên chủ lễ (người khấn)", "Host name")) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.addressInput,
                    onValueChange = actions.onAddress,
                    modifier = Modifier.fillMaxWidth().testTag("prayer-profile-address"),
                    label = { Text(uiText("Địa chỉ (xã/phường, quận/huyện, tỉnh/thành)", "Address")) },
                    maxLines = 3
                )
                Text(
                    uiText(
                        "Thông tin chỉ lưu trên thiết bị, không gửi qua mạng. Để trống cả hai nếu không muốn xưng danh.",
                        "Stored only on this device and never sent over the network. Leave both blank to omit identification."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.profileError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = actions.onSaveProfile,
                modifier = Modifier.testTag("prayer-profile-save")
            ) { Text(uiText("Lưu", "Save")) }
        },
        dismissButton = {
            TextButton(
                onClick = actions.onCloseProfile,
                modifier = Modifier.testTag("prayer-profile-cancel")
            ) { Text(uiText("Hủy", "Cancel")) }
        }
    )
}

@Composable
internal fun TodayPrayerCard(matches: List<Prayer>, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth().testTag("today-prayers"),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                uiText("Văn khấn", "Prayers"),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge
            )
            if (matches.isNotEmpty()) {
                Text(
                    uiText(
                        "Dịp phù hợp ngày đang chọn: ${matches.take(2).joinToString(", ") { it.occasion.title }}",
                        "Matching occasion for the selected date: ${matches.take(2).joinToString(", ") { it.occasion.title }}"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.primary
                )
            } else {
                Text(
                    uiText(
                        "Xem 8 bài văn khấn cổ truyền, tự điền ngày âm và năm Can Chi.",
                        "Browse 8 traditional Vietnamese prayers with lunar date and Can Chi filled in."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
            Button(
                onClick = onOpen,
                modifier = Modifier.fillMaxWidth().testTag("today-prayers-open")
            ) { Text(uiText("Mở văn khấn", "Open prayers")) }
        }
    }
}
