package vn.lichgiadinh.calendar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
internal fun MonthGrid(page: CalendarPage, select: (LocalDate) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().background(colors.surface).padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Arrows(
            page.previousMonth?.let { date -> { select(date) } },
            page.nextMonth?.let { date -> { select(date) } }, true
        ) {
            Text(page.details.monthTitle, style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val scroll = rememberScrollState()
            val cellWidth = maxOf(48.dp, maxWidth / 7, 30.dp * LocalDensity.current.fontScale)
            val widthPx = with(LocalDensity.current) { cellWidth.toPx() }
            val viewport = constraints.maxWidth
            LaunchedEffect(page.selected, widthPx, viewport) {
                val center = (page.selected.dayOfWeek.value - .5f) * widthPx
                scroll.scrollTo((center - viewport / 2).toInt().coerceAtLeast(0))
            }
            Column(Modifier.horizontalScroll(scroll), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row {
                    page.weekdayLabels.forEachIndexed { index, name ->
                        Text(name, Modifier.width(cellWidth), style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            color = if (index == page.sundayIndex) colors.error else colors.onSurfaceVariant)
                    }
                }
                page.weeks.forEach { week ->
                    Row {
                        week.forEach { day ->
                            Box(Modifier.width(cellWidth)) {
                                if (day != null) DayCell(day, day.solar == page.selected, day.solar == page.today, select)
                            }
                        }
                    }
                }
            }
        }
        Text("Số nhỏ: ngày âm  ·  Viền: hôm nay", style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 16.dp), color = colors.onSurfaceVariant)
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth()) {
                LegendMark("Mùng 1", 0, colors.primary)
                LegendMark("Rằm", 1, colors.primary)
            }
            Row(Modifier.fillMaxWidth()) {
                LegendMark("Ngày lễ", 2, colors.error)
                LegendMark("Sự kiện", 3, colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun RowScope.LegendMark(label: String, kind: Int, color: Color) {
    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        Mark(kind, color)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DayCell(day: DayDetails, chosen: Boolean, today: Boolean, select: (LocalDate) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    val description = if (today) "Hôm nay, ${day.description}" else day.description
    val dayColor = when {
        chosen -> colors.onPrimary
        day.solar.dayOfWeek.value == 7 -> colors.error
        else -> colors.onSurface
    }
    val moonColor = if (chosen) colors.onPrimary else colors.primary
    Column(
        Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .selectable(chosen, role = Role.Button, onClick = { select(day.solar) })
            .clearAndSetSemantics { contentDescription = description }
            .padding(horizontal = 1.dp).clip(shape)
            .background(if (chosen) colors.primary else Color.Transparent)
            .then(if (today) Modifier.padding(2.dp).border(2.dp, moonColor, shape) else Modifier.padding(2.dp))
            .padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(day.solar.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium,
            fontWeight = if (today || chosen) FontWeight.Bold else FontWeight.Medium, color = dayColor)
        Text(day.lunar.day.toString(), style = MaterialTheme.typography.labelMedium,
            color = if (day.moon != null) moonColor else if (chosen) colors.onPrimary else colors.onSurfaceVariant)
        Row(Modifier.height(10.dp)) {
            if (day.moon != null) Mark(if (day.lunar.day == 1) 0 else 1, moonColor)
            if (day.occasions.isNotEmpty()) Mark(2, if (chosen) colors.onPrimary else colors.error)
            if (day.eventOccurrences.isNotEmpty()) {
                Mark(3, if (chosen) colors.onPrimary else colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Mark(kind: Int, color: Color) {
    Canvas(Modifier.size(width = 14.dp, height = 10.dp)) {
        when (kind) {
            0 -> drawCircle(color, 3.dp.toPx(), style = Stroke(1.4.dp.toPx()))
            1 -> drawCircle(color, 3.dp.toPx())
            2 -> drawLine(color, Offset(3.dp.toPx(), center.y), Offset(11.dp.toPx(), center.y), 3.dp.toPx())
            else -> {
                val path = Path().apply {
                    moveTo(center.x, 1.dp.toPx())
                    lineTo(12.dp.toPx(), center.y)
                    lineTo(center.x, 9.dp.toPx())
                    lineTo(2.dp.toPx(), center.y)
                    close()
                }
                drawPath(path, color)
            }
        }
    }
}
