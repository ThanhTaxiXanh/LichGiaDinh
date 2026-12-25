package vn.lichgiadinh.calendar

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import java.time.LocalDate
import kotlinx.coroutines.launch
import vn.lichgiadinh.calendar.events.EventActions
import vn.lichgiadinh.calendar.events.EventViewModel
import vn.lichgiadinh.calendar.events.EventsScreen
import vn.lichgiadinh.calendar.events.UpcomingEventsSection
import vn.lichgiadinh.calendar.prayers.Prayer
import vn.lichgiadinh.calendar.prayers.PrayerActions
import vn.lichgiadinh.calendar.prayers.PrayerEngine
import vn.lichgiadinh.calendar.prayers.PrayerScreen
import vn.lichgiadinh.calendar.prayers.PrayerViewModel
import vn.lichgiadinh.calendar.prayers.TodayPrayerCard
import vn.lichgiadinh.calendar.settings.AppLanguage
import vn.lichgiadinh.calendar.settings.LocalAppLanguage
import vn.lichgiadinh.calendar.settings.SettingsActions
import vn.lichgiadinh.calendar.settings.SettingsScreen
import vn.lichgiadinh.calendar.settings.SettingsViewModel
import vn.lichgiadinh.calendar.settings.uiText
import vn.lichgiadinh.calendar.updates.UpdateActions
import vn.lichgiadinh.calendar.updates.UpdateViewModel
import vn.lichgiadinh.calendar.weather.WeatherGlyph
import vn.lichgiadinh.calendar.weather.WeatherScreen
import vn.lichgiadinh.calendar.weather.WeatherSummaryCard
import vn.lichgiadinh.calendar.weather.WeatherUiState
import vn.lichgiadinh.calendar.weather.WeatherViewModel

@Composable
fun CalendarApp(
    model: CalendarViewModel,
    weatherModel: WeatherViewModel,
    eventModel: EventViewModel,
    settingsModel: SettingsViewModel,
    prayerModel: PrayerViewModel,
    updateModel: UpdateViewModel
) {
    val state by model.state.collectAsStateWithLifecycle()
    val weather by weatherModel.state.collectAsStateWithLifecycle()
    val events by eventModel.state.collectAsStateWithLifecycle()
    val settings by settingsModel.state.collectAsStateWithLifecycle()
    val prayer by prayerModel.state.collectAsStateWithLifecycle()
    val update by updateModel.state.collectAsStateWithLifecycle()
    val eventActions = remember(eventModel) {
        EventActions(
            onAdd = eventModel::openNew,
            onSelectTab = eventModel::selectTab,
            onOpenDetail = eventModel::openDetail,
            onCloseDetail = eventModel::closeDetail,
            onEdit = eventModel::openEdit,
            onDelete = eventModel::delete,
            onCloseEditor = eventModel::closeEditor,
            onTitle = eventModel::setTitle,
            onNote = eventModel::setNote,
            onCalendar = eventModel::setCalendar,
            onYear = eventModel::setYear,
            onMonth = eventModel::setMonth,
            onDay = eventModel::setDay,
            onLeap = eventModel::setLeap,
            onRepeat = eventModel::setRepeat,
            onReminderChoice = eventModel::setReminderChoice,
            onCustomReminderDays = eventModel::setCustomReminderDays,
            onUseToday = eventModel::useToday,
            onSave = eventModel::save
        )
    }
    val settingsActions = remember(settingsModel) {
        SettingsActions(
            onTime = settingsModel::setTime,
            onFirstDay = settingsModel::setFirstDay,
            onFullMoon = settingsModel::setFullMoon,
            onNewYearEve = settingsModel::setNewYearEve,
            onPalette = settingsModel::setPalette,
            onThemeMode = settingsModel::setThemeMode,
            onLunarMonthStyle = settingsModel::setLunarMonthStyle,
            onWeekStart = settingsModel::setWeekStart,
            onTimezone = settingsModel::setTimezone,
            onLanguage = settingsModel::setLanguage,
            onStartTab = settingsModel::setStartTab,
            onSaveSolarBirth = settingsModel::saveSolarBirth,
            onSaveLunarBirthYear = settingsModel::saveLunarBirthYear
        )
    }
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "today"
    val inMonth = route == "month"
    CalendarTheme(
        mode = settings.appSettings.themeMode,
        palette = settings.appSettings.palette
    ) {
        CompositionLocalProvider(LocalAppLanguage provides settings.appSettings.language) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
                val wide = maxWidth >= 680.dp
                val switch: (String) -> Unit = { target ->
                    if (route != target) {
                        nav.navigate(target) {
                            popUpTo("today") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
                val prayerActions = PrayerActions(
                    onBack = { switch("today") },
                    onQuery = prayerModel::setQuery,
                    onStepDate = prayerModel::stepDate,
                    onToday = prayerModel::returnToday,
                    onOpenDetail = prayerModel::openDetail,
                    onCloseDetail = prayerModel::closeDetail,
                    onOpenProfile = prayerModel::openProfile,
                    onCloseProfile = prayerModel::closeProfile,
                    onHostName = prayerModel::setHostName,
                    onAddress = prayerModel::setAddress,
                    onSaveProfile = prayerModel::saveProfile
                )
                val updateActions = UpdateActions(
                    onCheck = updateModel::check,
                    onDownload = updateModel::downloadAndInstall,
                    onInstall = updateModel::installDownloaded,
                    onAutoUpdate = updateModel::setAutoUpdate
                )
                Row(Modifier.fillMaxSize()) {
                    if (wide) {
                        NavigationRail(windowInsets = WindowInsets(0, 0, 0, 0)) {
                            NavigationRailItem(
                                route == "today" || route == "prayers",
                                { switch("today") },
                                { Icon(Icons.Default.Home, null) },
                                modifier = Modifier.testTag("nav-today"),
                                label = { Text(uiText("Hôm nay", "Today")) }
                            )
                            NavigationRailItem(
                                route == "month",
                                { switch("month") },
                                { Icon(Icons.Default.DateRange, null) },
                                modifier = Modifier.testTag("nav-month"),
                                label = { Text(uiText("Lịch", "Calendar")) }
                            )
                            NavigationRailItem(
                                route == "weather",
                                { switch("weather") },
                                { WeatherGlyph(2, true, 24.dp) },
                                modifier = Modifier.testTag("nav-weather"),
                                label = { Text(uiText("Thời tiết", "Weather")) }
                            )
                            NavigationRailItem(
                                route == "events",
                                { switch("events") },
                                { Icon(Icons.Default.List, null) },
                                modifier = Modifier.testTag("nav-events"),
                                label = { Text(uiText("Sự kiện", "Events")) }
                            )
                            NavigationRailItem(
                                route == "settings",
                                { switch("settings") },
                                { Icon(Icons.Default.Settings, null) },
                                modifier = Modifier.testTag("nav-settings"),
                                label = { Text(uiText("Cài đặt", "Settings")) }
                            )
                        }
                    }
                    Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                        val page = state.page
                        val displayed = androidx.compose.runtime.rememberUpdatedState(page)
                        val startRoute = remember(settings.loading) {
                            if (settings.loading) "today" else settings.appSettings.startTab.route
                        }
                        Box(Modifier.weight(1f).widthIn(max = 680.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            when {
                                state.loadFailed -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Không tính được ngày đã chọn.")
                                    Button(onClick = model::show) { Text("Thử lại") }
                                    TextButton(onClick = model::returnToday) { Text("Về hôm nay") }
                                }
                                page == null || settings.loading -> CircularProgressIndicator()
                                else -> NavHost(nav, startDestination = startRoute, modifier = Modifier.fillMaxSize()) {
                                    composable("today") {
                                        displayed.value?.let { page ->
                                            val prayerMatches = remember(page.selected) {
                                                PrayerEngine.matchingPrayers(page.selected)
                                            }
                                            CalendarScreen(
                                                page,
                                                false,
                                                model::select,
                                                model::step,
                                                weather,
                                                prayerMatches,
                                                { switch("weather") },
                                                {
                                                    prayerModel.open(page.selected)
                                                    switch("prayers")
                                                }
                                            )
                                        }
                                    }
                                    composable("month") {
                                        displayed.value?.let {
                                            CalendarScreen(
                                                it,
                                                true,
                                                model::select,
                                                model::step,
                                                weather,
                                                emptyList(),
                                                { switch("weather") },
                                                {}
                                            )
                                        }
                                    }
                                    composable("weather") {
                                        WeatherScreen(
                                            weather,
                                            weatherModel::refresh,
                                            weatherModel::search,
                                            weatherModel::useCurrentLocation,
                                            weatherModel::locationDenied
                                        )
                                    }
                                    composable("events") {
                                        EventsScreen(
                                            events,
                                            eventActions,
                                            lunarMonthStyle = settings.appSettings.lunarMonthStyle
                                        )
                                    }
                                    composable("prayers") {
                                        PrayerScreen(prayer, prayerActions)
                                    }
                                    composable("settings") {
                                        SettingsScreen(settings, settingsActions, update, updateActions)
                                    }
                                }
                            }
                        }
                        if (state.fallback || state.saveFailed || state.eventsFailed) {
                            Text(
                                when {
                                    state.fallback -> "Đang dùng danh mục ngày lễ đóng gói."
                                    state.saveFailed -> "Chưa lưu được ngày chọn trên máy."
                                    else -> "Chưa đọc được sự kiện cá nhân trên máy."
                                },
                                style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(8.dp)
                            )
                        }
                        if (!wide && page != null && !state.loadFailed) {
                            NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0), containerColor = MaterialTheme.colorScheme.surface) {
                                NavigationBarItem(
                                    route == "today" || route == "prayers",
                                    { switch("today") },
                                    { Icon(Icons.Default.Home, null) },
                                    modifier = Modifier.testTag("nav-today"),
                                    label = { Text(uiText("Hôm nay", "Today")) }
                                )
                                NavigationBarItem(
                                    route == "month",
                                    { switch("month") },
                                    { Icon(Icons.Default.DateRange, null) },
                                    modifier = Modifier.testTag("nav-month"),
                                    label = { Text(uiText("Lịch", "Calendar")) }
                                )
                                NavigationBarItem(
                                    route == "weather",
                                    { switch("weather") },
                                    { WeatherGlyph(2, true, 24.dp) },
                                    modifier = Modifier.testTag("nav-weather"),
                                    label = { Text(uiText("Thời tiết", "Weather")) }
                                )
                                NavigationBarItem(
                                    route == "events",
                                    { switch("events") },
                                    { Icon(Icons.Default.List, null) },
                                    modifier = Modifier.testTag("nav-events"),
                                    label = { Text(uiText("Sự kiện", "Events")) }
                                )
                                NavigationBarItem(
                                    route == "settings",
                                    { switch("settings") },
                                    { Icon(Icons.Default.Settings, null) },
                                    modifier = Modifier.testTag("nav-settings"),
                                    label = { Text(uiText("Cài đặt", "Settings")) }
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

@Composable
private fun CalendarScreen(
    page: CalendarPage,
    month: Boolean,
    select: (LocalDate) -> Unit,
    step: (Long) -> Unit,
    weather: WeatherUiState,
    prayerMatches: List<Prayer>,
    openWeather: () -> Unit,
    openPrayers: () -> Unit
) {
    val swipe = if (month) Modifier else Modifier.pointerInput(page.selected) {
        var distance = 0f
        detectHorizontalDragGestures(
            onDragStart = { distance = 0f },
            onHorizontalDrag = { change, amount -> change.consume(); distance += amount },
            onDragEnd = {
                if (distance < -56.dp.toPx()) step(1)
                if (distance > 56.dp.toPx()) step(-1)
            }
        )
    }
    val scroll = rememberScrollState()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize().then(swipe).verticalScroll(scroll).padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (month) "Lịch tháng" else "Lịch Gia Đình", Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            if (page.selected != page.today) {
                FilledTonalButton(onClick = { select(page.today) }, modifier = Modifier.widthIn(max = 150.dp)) { Text("Hôm nay") }
            }
        }
        if (month) MonthGrid(page, select) else DateCard(page, step)
        if (!month) WeatherSummaryCard(weather, openWeather)
        if (!month) HourSchedule(page.almanac)
        Details(page.details, month, if (month) null else page.almanac)
        if (!month) TodayPrayerCard(prayerMatches, openPrayers)
        if (!month) {
            UpcomingEventsSection(
                page.upcomingEvents,
                from = page.selected,
                live = page.selected == page.today
            ) { date ->
                select(date)
                scope.launch { scroll.scrollTo(0) }
            }
        }
        if (!month) OccasionList(page.almanac) { date ->
            select(date)
            scope.launch { scroll.scrollTo(0) }
        }
    }
}

@Composable
internal fun Arrows(previous: (() -> Unit)?, next: (() -> Unit)?, month: Boolean, center: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(enabled = previous != null, onClick = { previous?.invoke() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, if (month) "Tháng trước" else "Ngày trước")
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { center() }
        IconButton(enabled = next != null, onClick = { next?.invoke() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, if (month) "Tháng sau" else "Ngày sau")
        }
    }
}

@Composable
private fun DateCard(page: CalendarPage, step: (Long) -> Unit) {
    val day = page.details
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        color = colors.primary, contentColor = colors.onPrimary, shadowElevation = 3.dp) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(day.weekday, style = MaterialTheme.typography.titleLarge)
            Arrows(
                if (day.solar > firstDay) ({ step(-1) }) else null,
                if (day.solar < lastDay) ({ step(1) }) else null, false
            ) {
                BoxWithConstraints {
                    val size = with(LocalDensity.current) { (maxWidth * 0.72f).toSp().value.coerceAtMost(100f).sp }
                    Text(day.solar.dayOfMonth.toString(), style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = size, lineHeight = size * 1.18f, fontWeight = FontWeight.Bold
                    ))
                }
            }
            Text(day.monthTitle, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            HorizontalDivider(Modifier.padding(16.dp), color = colors.onPrimary.copy(alpha = .32f))
            Text("Âm lịch", color = colors.onPrimary.copy(alpha = .85f), style = MaterialTheme.typography.labelLarge)
            Text(day.lunarTitle, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun Details(day: DayDetails, month: Boolean, almanac: Almanac?) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (month) {
            Text(day.solarTitle, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Text("Âm lịch: ${day.lunarTitle}", color = colors.primary, style = MaterialTheme.typography.titleMedium)
        }
        if (day.labels.isNotEmpty()) {
            day.labels.forEach { Text(it, color = colors.primary, style = MaterialTheme.typography.titleMedium) }
        } else if (month) Text("Không có ngày lễ hoặc sự kiện trong ngày.", color = colors.onSurfaceVariant)
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (almanac == null) "Can Chi" else "Can Chi và tiết khí", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                val rows = if (almanac == null) day.canChi else day.canChi + listOf(
                    "Tiết khí" to almanac.term,
                    "Tuổi hợp" to almanac.relations.compatible.joinToString(", "),
                    "Tuổi xung" to almanac.relations.conflicting
                )
                rows.forEach { (label, name) ->
                    Row(Modifier.fillMaxWidth()) {
                        Text(label, Modifier.weight(1f), color = colors.onSurfaceVariant)
                        Text(name, Modifier.weight(1.6f), textAlign = TextAlign.End, fontWeight = FontWeight.Medium)
                    }
                }
                almanac?.transition?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = colors.primary) }
                if (almanac != null) {
                    Text("Tuổi theo tam hợp và lục xung của chi ngày.", style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant)
                }
                HorizontalDivider(color = colors.surfaceVariant)
                Text("Tháng ${day.lunar.month}${if (day.lunar.leap) " nhuận" else ""} âm lịch có ${day.lunarMonth.length} ngày.",
                    style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        }
    }
}
