package vn.lichgiadinh.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
internal fun HourSchedule(info: Almanac) {
    val colors = MaterialTheme.colorScheme
    val font = MaterialTheme.typography
    Surface(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Giờ hoàng đạo", style = font.titleLarge, modifier = Modifier.semantics { heading() })
            if (info.current != null) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${info.clock} · Giờ ${info.current.branch} · ${info.current.status}",
                        style = font.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Hoàng đạo tiếp theo: ${info.nextLabel}", style = font.bodyMedium, color = colors.primary)
                }
            }
            Text(info.scheduleNote, style = font.bodySmall, color = colors.onSurfaceVariant)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = (maxWidth / (94.dp * LocalDensity.current.fontScale)).toInt().coerceIn(1, 4)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    info.hours.chunked(columns).forEach { group ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            group.forEach { hour ->
                                val active = hour == info.current
                                val background = when {
                                    active -> colors.primary
                                    hour.auspicious -> colors.primaryContainer
                                    else -> colors.background
                                }
                                val ink = when {
                                    active -> colors.onPrimary
                                    hour.auspicious -> colors.onPrimaryContainer
                                    else -> colors.onSurfaceVariant
                                }
                                Column(
                                    Modifier.weight(1f).background(background, RoundedCornerShape(10.dp))
                                        .semantics(mergeDescendants = true) {}.padding(horizontal = 6.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(hour.branch, color = ink, style = font.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(hour.range, color = ink, style = font.labelMedium)
                                    Text(hour.status, color = ink, style = font.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
            Text("Giờ Việt Nam (UTC+7) · Theo lịch dân gian", style = font.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
internal fun OccasionList(info: Almanac, select: (LocalDate) -> Unit) {
    var opened by rememberSaveable(info.date.toEpochDay()) { mutableStateOf<Long?>(null) }
    val colors = MaterialTheme.colorScheme
    val font = MaterialTheme.typography
    Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Dịp sắp tới", style = font.titleLarge, modifier = Modifier.semantics { heading() })
        if (!info.live) Text("Tính từ ngày đang xem", style = font.bodySmall, color = colors.onSurfaceVariant)
        if (info.occasions.isEmpty()) Text("Không còn dịp nào trong phạm vi lịch.", color = colors.onSurfaceVariant)
        info.occasions.forEachIndexed { index, event ->
            if (index > 0) HorizontalDivider(color = colors.surfaceVariant)
            Row(Modifier.fillMaxWidth().clickable(onClickLabel = "Xem chi tiết") { opened = event.day.solar.toEpochDay() }
                .padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(event.title, style = font.titleMedium)
                    Text(event.date, color = colors.onSurfaceVariant, style = font.bodyMedium)
                }
                Text(event.countdown, style = font.labelLarge, color = colors.primary, modifier = Modifier.widthIn(max = 106.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = colors.primary, modifier = Modifier.padding(start = 6.dp).size(18.dp))
            }
        }
    }
    info.occasions.find { it.day.solar.toEpochDay() == opened }?.let { event ->
        AlertDialog(
            onDismissRequest = { opened = null },
            title = { Text(event.title) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(event.day.solarTitle)
                    Text("Âm lịch: ${event.day.lunarTitle}")
                    Text(event.day.canChi.joinToString(" · ") { (label, value) -> "$label $value" })
                    Text(event.countdown, color = colors.primary)
                }
            },
            confirmButton = {
                TextButton(onClick = { opened = null; select(event.day.solar) }) { Text("Xem ngày") }
            },
            dismissButton = { TextButton(onClick = { opened = null }) { Text("Đóng") } }
        )
    }
}
