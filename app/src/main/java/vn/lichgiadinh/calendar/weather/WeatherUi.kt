package vn.lichgiadinh.calendar.weather

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val hourFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
private val updateFormat = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy", Locale.ROOT)
private val shortDateFormat = DateTimeFormatter.ofPattern("dd/MM", Locale.ROOT)
private val vietnamZone: ZoneId = ZoneId.of("Asia/Ho_Chi_Minh")

private fun lastUpdatedLabel(snapshot: WeatherSnapshot): String {
    val moment = Instant.ofEpochMilli(snapshot.fetchedAtMillis).atZone(vietnamZone).format(updateFormat)
    return "Cập nhật lúc $moment"
}

private fun weekdayName(date: LocalDate): String = when (date.dayOfWeek.value) {
    1 -> "Thứ Hai"
    2 -> "Thứ Ba"
    3 -> "Thứ Tư"
    4 -> "Thứ Năm"
    5 -> "Thứ Sáu"
    6 -> "Thứ Bảy"
    else -> "Chủ nhật"
}

@Composable
internal fun WeatherSummaryCard(state: WeatherUiState, openWeather: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val snapshot = state.snapshot
    Surface(
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Thời tiết",
                    Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = openWeather) { Text("Mở thời tiết") }
            }
            if (snapshot == null) {
                Text(
                    when {
                        state.loading || state.refreshing || state.searching || state.locating ->
                            "Đang tải dữ liệu thời tiết…"
                        else ->
                            "Chưa có dữ liệu thời tiết. Nhập địa điểm hoặc dùng vị trí trong tab Thời tiết."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                state.message?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = colors.error)
                }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    WeatherGlyph(snapshot.current.weatherCode, snapshot.current.isDay, 58.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            snapshot.place.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            weatherDescription(snapshot.current.weatherCode),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        formatTemperature(snapshot.current.temperature),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                val today = snapshot.today
                Text(
                    if (today == null) {
                        "Chưa có dự báo nhiệt độ cao/thấp."
                    } else {
                        "Cao ${formatTemperature(today.tempMax)} · Thấp ${formatTemperature(today.tempMin)}"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                val air = snapshot.air
                Text(
                    if (air == null) "AQI: Chưa có dữ liệu" else "AQI ${air.aqi} · ${air.category}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (air == null) colors.onSurfaceVariant else colors.primary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    buildString {
                        append(lastUpdatedLabel(snapshot))
                        if (state.offline) append(" · Ngoại tuyến")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                if (state.cacheWarning) {
                    Text(
                        "Đã tải thời tiết nhưng chưa lưu được vào máy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }
                state.message?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = colors.error)
                }
            }
        }
    }
}

@Composable
internal fun WeatherScreen(
    state: WeatherUiState,
    onRefresh: () -> Unit,
    onSearch: (String) -> Unit,
    onUseLocation: () -> Unit,
    onLocationDenied: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) onUseLocation() else onLocationDenied()
    }
    val busy = state.busy
    val scroll = rememberScrollState()
    val snapshot = state.snapshot
    val progressLabel = when {
        state.searching -> "Đang tìm địa điểm…"
        state.locating -> "Đang lấy vị trí…"
        else -> "Đang tải thời tiết…"
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(scroll).padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Thời tiết",
                Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(onClick = onRefresh, enabled = !busy && snapshot != null) {
                Icon(Icons.Default.Refresh, contentDescription = "Làm mới")
            }
        }
        Surface(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 1.dp
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().testTag("weather-search"),
                    label = { Text("Tìm địa điểm") },
                    placeholder = { Text("Ví dụ: Hà Nội") },
                    singleLine = true,
                    enabled = !state.searching && !state.locating,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { if (!busy) onSearch(query) })
                )
                Button(
                    onClick = { if (!busy) onSearch(query) },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Tìm") }
                FilledTonalButton(
                    onClick = {
                        if (hasLocationPermission(context)) {
                            onUseLocation()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (state.locating) "Đang lấy vị trí…" else "Dùng vị trí của tôi") }
                state.searchError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = colors.error)
                }
                state.locationHint?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = colors.error)
                }
                Text(
                    "Ứng dụng chỉ dùng vị trí khi bạn bấm nút và chỉ gửi tọa độ địa điểm cần xem thời tiết.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
        if (state.loading) {
            Row(
                Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("Đang đọc dữ liệu đã lưu…", style = MaterialTheme.typography.bodyMedium)
            }
        }
        state.message?.let { message ->
            Surface(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceVariant
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(message, style = MaterialTheme.typography.bodyMedium, color = colors.error)
                    if (snapshot != null && !state.refreshing) {
                        TextButton(onClick = onRefresh) { Text("Thử lại") }
                    }
                }
            }
        }
        if (!state.loading && (state.refreshing || state.searching || state.locating)) {
            if (snapshot == null) {
                Row(
                    Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(progressLabel, style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LinearProgressIndicator(Modifier.padding(horizontal = 16.dp).fillMaxWidth())
            }
        }
        if (snapshot == null && !state.loading && !state.refreshing && !state.searching && !state.locating) {
            Surface(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Chưa có dữ liệu thời tiết", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Nhập tên địa điểm hoặc dùng vị trí của bạn để bắt đầu. Ứng dụng không hiển thị dữ liệu thời tiết giả.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
        if (snapshot != null) {
            CurrentWeatherCard(snapshot, state.cacheWarning)
            HourlySection(snapshot)
            DailySection(snapshot)
            Text(
                "Nguồn thời tiết: Open-Meteo (CC BY 4.0). Chất lượng không khí: Open-Meteo / CAMS ENSEMBLE. " +
                    "Múi giờ dữ liệu: ${snapshot.timezone}.",
                Modifier.padding(horizontal = 18.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CurrentWeatherCard(snapshot: WeatherSnapshot, cacheWarning: Boolean) {
    val colors = MaterialTheme.colorScheme
    val current = snapshot.current
    Surface(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                snapshot.place.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                WeatherGlyph(current.weatherCode, current.isDay, 72.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        formatTemperatureC(current.temperature),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(weatherDescription(current.weatherCode), style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Cảm giác như ${current.apparentTemperature?.let(::formatTemperatureC) ?: "—"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            val today = snapshot.today
            Text(
                if (today == null) {
                    "Chưa có dự báo nhiệt độ cao/thấp."
                } else {
                    "Cao ${formatTemperatureC(today.tempMax)} · Thấp ${formatTemperatureC(today.tempMin)}"
                },
                style = MaterialTheme.typography.bodyLarge
            )
            val metrics = listOf(
                "Độ ẩm" to (current.humidity?.let { "$it%" } ?: "—"),
                "Gió" to (current.windSpeed?.let { "${it.roundToInt()} km/h" } ?: "—"),
                "UV" to (current.uvIndex?.let(::formatOneDecimal) ?: "—"),
                "AQI" to (snapshot.air?.let { "${it.aqi} · ${it.category}" } ?: "Chưa có dữ liệu")
            )
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = if (maxWidth < 340.dp || LocalDensity.current.fontScale >= 1.5f) 1 else 2
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    metrics.chunked(columns).forEach { row ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { (label, value) ->
                                MetricTile(label, value, Modifier.weight(1f))
                            }
                            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            Text(
                lastUpdatedLabel(snapshot),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
            if (cacheWarning) {
                Text(
                    "Đã tải dữ liệu nhưng chưa lưu được vào máy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error
                )
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun HourlySection(snapshot: WeatherSnapshot) {
    val hours = snapshot.upcomingHours()
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Dự báo theo giờ",
            Modifier.padding(horizontal = 18.dp).semantics { heading() },
            style = MaterialTheme.typography.titleLarge
        )
        if (hours.isEmpty()) {
            Text(
                "Không có dự báo theo giờ cho địa điểm này.",
                Modifier.padding(horizontal = 18.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(
                Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(hours, key = { it.time.toString() }) { hour ->
                    HourTile(hour)
                }
            }
        }
    }
}

@Composable
private fun HourTile(hour: WeatherHour) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surface,
        shadowElevation = 1.dp
    ) {
        Column(
            Modifier.widthIn(min = 72.dp).padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                hour.time.format(hourFormat),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant
            )
            WeatherGlyph(hour.weatherCode, null, 28.dp)
            Text(
                formatTemperature(hour.temperature),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            hour.precipitationProbability?.let {
                Text("Mưa $it%", style = MaterialTheme.typography.labelMedium, color = colors.primary)
            }
        }
    }
}

@Composable
private fun DailySection(snapshot: WeatherSnapshot) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Dự báo nhiều ngày",
            Modifier.padding(horizontal = 18.dp).semantics { heading() },
            style = MaterialTheme.typography.titleLarge
        )
        if (snapshot.days.isEmpty()) {
            Text(
                "Không có dự báo nhiều ngày cho địa điểm này.",
                Modifier.padding(horizontal = 18.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        } else {
            Surface(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    snapshot.days.forEachIndexed { index, day ->
                        if (index > 0) HorizontalDivider(color = colors.surfaceVariant)
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    dayLabel(day, snapshot),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    weatherDescription(day.weatherCode),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            WeatherGlyph(day.weatherCode, null, 30.dp)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text(
                                    "${formatTemperature(day.tempMax)} / ${formatTemperature(day.tempMin)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.End
                                )
                                day.uvMax?.let {
                                    Text(
                                        "UV ${formatOneDecimal(it)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun dayLabel(day: WeatherDay, snapshot: WeatherSnapshot): String {
    val currentDate = snapshot.current.time?.toLocalDate()
    return if (day.date == currentDate) {
        "Hôm nay"
    } else {
        "${weekdayName(day.date)}, ${day.date.format(shortDateFormat)}"
    }
}

@Composable
internal fun WeatherGlyph(code: Int, isDay: Boolean?, size: Dp, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val sunColor = Color(0xFFE8A33A)
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        if (s <= 0f) return@Canvas
        when (weatherGlyphKind(code)) {
            WeatherGlyphKind.SUN -> drawSun(Offset(s * .5f, s * .5f), s * .21f, sunColor, s * .07f)
            WeatherGlyphKind.PARTLY_CLOUDY -> {
                drawSun(Offset(s * .68f, s * .30f), s * .13f, sunColor, s * .05f)
                drawCloud(Offset(s * .45f, s * .60f), s * .62f, muted)
            }
            WeatherGlyphKind.CLOUD -> drawCloud(Offset(s * .5f, s * .5f), s * .78f, muted)
            WeatherGlyphKind.FOG -> {
                drawCloud(Offset(s * .5f, s * .36f), s * .72f, muted)
                drawLine(muted, Offset(s * .2f, s * .70f), Offset(s * .8f, s * .70f), s * .06f, StrokeCap.Round)
                drawLine(muted, Offset(s * .28f, s * .84f), Offset(s * .72f, s * .84f), s * .06f, StrokeCap.Round)
            }
            WeatherGlyphKind.RAIN -> {
                drawCloud(Offset(s * .5f, s * .38f), s * .72f, muted)
                drawLine(primary, Offset(s * .32f, s * .68f), Offset(s * .28f, s * .80f), s * .055f, StrokeCap.Round)
                drawLine(primary, Offset(s * .5f, s * .68f), Offset(s * .46f, s * .80f), s * .055f, StrokeCap.Round)
                drawLine(primary, Offset(s * .68f, s * .68f), Offset(s * .64f, s * .80f), s * .055f, StrokeCap.Round)
            }
            WeatherGlyphKind.SNOW -> {
                drawCloud(Offset(s * .5f, s * .38f), s * .72f, muted)
                drawCircle(primary, s * .036f, Offset(s * .32f, s * .72f))
                drawCircle(primary, s * .036f, Offset(s * .5f, s * .80f))
                drawCircle(primary, s * .036f, Offset(s * .68f, s * .72f))
            }
            WeatherGlyphKind.STORM -> {
                drawCloud(Offset(s * .5f, s * .37f), s * .72f, muted)
                val bolt = Path().apply {
                    moveTo(s * .55f, s * .58f)
                    lineTo(s * .43f, s * .77f)
                    lineTo(s * .52f, s * .77f)
                    lineTo(s * .45f, s * .94f)
                    lineTo(s * .65f, s * .70f)
                    lineTo(s * .55f, s * .70f)
                    close()
                }
                drawPath(bolt, sunColor)
            }
            WeatherGlyphKind.UNKNOWN -> drawCloud(Offset(s * .5f, s * .5f), s * .68f, muted)
        }
    }
}

private fun DrawScope.drawSun(center: Offset, radius: Float, color: Color, stroke: Float) {
    drawCircle(color, radius, center)
    for (index in 0 until 8) {
        val angle = Math.toRadians((index * 45).toDouble())
        val dx = cos(angle).toFloat()
        val dy = sin(angle).toFloat()
        val start = Offset(center.x + dx * radius * 1.45f, center.y + dy * radius * 1.45f)
        val end = Offset(center.x + dx * radius * 1.95f, center.y + dy * radius * 1.95f)
        drawLine(color, start, end, stroke, StrokeCap.Round)
    }
}

private fun DrawScope.drawCloud(center: Offset, span: Float, color: Color) {
    drawCircle(color, span * .20f, Offset(center.x - span * .18f, center.y + span * .04f))
    drawCircle(color, span * .28f, Offset(center.x, center.y - span * .08f))
    drawCircle(color, span * .19f, Offset(center.x + span * .22f, center.y + span * .04f))
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - span * .30f, center.y + span * .04f),
        size = Size(span * .60f, span * .22f),
        cornerRadius = CornerRadius(span * .11f)
    )
}
