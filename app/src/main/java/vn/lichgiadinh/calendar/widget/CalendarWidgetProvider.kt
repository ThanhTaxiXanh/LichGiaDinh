package vn.lichgiadinh.calendar.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.toArgb
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import vn.lichgiadinh.calendar.AppThemeMode
import vn.lichgiadinh.calendar.CalendarApplication
import vn.lichgiadinh.calendar.MainActivity
import vn.lichgiadinh.calendar.R
import vn.lichgiadinh.calendar.bundledHolidays
import vn.lichgiadinh.calendar.settings.AppSettings

const val ACTION_OPEN_DAY = "vn.lichgiadinh.calendar.action.OPEN_DAY"
const val EXTRA_DAY_EPOCH = "vn.lichgiadinh.calendar.extra.DAY_EPOCH"
const val ACTION_REFRESH = "vn.lichgiadinh.calendar.action.REFRESH_WIDGET"
private const val REQUEST_MIDNIGHT = 4200

interface WidgetUpdater {
    fun refresh()

    companion object {
        val NoOp: WidgetUpdater = object : WidgetUpdater {
            override fun refresh() = Unit
        }
    }
}

class AndroidWidgetUpdater(context: Context) : WidgetUpdater {
    private val appContext = context.applicationContext

    override fun refresh() {
        val manager = AppWidgetManager.getInstance(appContext) ?: return
        val ids = manager.getAppWidgetIds(
            ComponentName(appContext, CalendarWidgetProvider::class.java)
        )
        if (ids.isEmpty()) return
        runCatching {
            appContext.sendBroadcast(
                Intent(appContext, CalendarWidgetProvider::class.java)
                    .setAction(ACTION_REFRESH)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            )
        }
    }
}

class CalendarWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        runAsync(context, appWidgetManager, appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        runAsync(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val manager = AppWidgetManager.getInstance(context) ?: return
        val remaining = manager.getAppWidgetIds(
            ComponentName(context, CalendarWidgetProvider::class.java)
        )
        if (remaining.isEmpty()) cancelMidnight(context)
    }

    override fun onDisabled(context: Context) {
        cancelMidnight(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_REFRESH,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                val manager = AppWidgetManager.getInstance(context) ?: return
                val ids = manager.getAppWidgetIds(
                    ComponentName(context, CalendarWidgetProvider::class.java)
                )
                if (ids.isEmpty()) return
                runAsync(context, manager, ids)
            }
            else -> super.onReceive(context, intent)
        }
    }

    private fun runAsync(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgets(context, manager, ids)
            } finally {
                pending?.finish()
            }
        }
    }
}

internal suspend fun updateWidgets(
    context: Context,
    manager: AppWidgetManager,
    ids: IntArray
) {
    val app = context.applicationContext as? CalendarApplication
    val settings = runCatching { app?.appSettingsStore?.current() }
        .getOrNull() ?: AppSettings()
    val zone = runCatching { settings.zoneId() }.getOrDefault(ZoneId.systemDefault())
    val today = LocalDate.now(zone)
    val holidays = runCatching { app?.repository?.holidays() }
        .getOrNull() ?: bundledHolidays
    val events = runCatching { app?.eventRepository?.all() }
        .getOrNull() ?: emptyList()
    val snapshot = CalendarWidgetEngine.build(
        today = today,
        holidays = holidays,
        events = events,
        lunarMonthStyle = settings.lunarMonthStyle
    )
    ids.forEach { widgetId ->
        val options = runCatching { manager.getAppWidgetOptions(widgetId) }.getOrNull()
        val minWidth = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) ?: 0
        val minHeight = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT) ?: 0
        val size = CalendarWidgetEngine.sizeFor(minWidth, minHeight)
        val views = renderWidget(context, widgetId, snapshot, settings, size)
        runCatching { manager.updateAppWidget(widgetId, views) }
    }
    scheduleMidnight(context, zone)
}

internal fun renderWidget(
    context: Context,
    widgetId: Int,
    snapshot: WidgetSnapshot,
    settings: AppSettings,
    size: WidgetSize
): RemoteViews {
    val dark = when (settings.themeMode) {
        AppThemeMode.SYSTEM ->
            (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val palette = settings.palette
    val primary = (if (dark) palette.darkPrimary else palette.lightPrimary).toArgb()
    val onSurface = if (dark) 0xFFE3EEEB.toInt() else 0xFF132D29.toInt()
    val onSurfaceVariant = if (dark) 0xFFB7CBC5.toInt() else 0xFF405852.toInt()
    val texts = CalendarWidgetEngine.texts(snapshot, size)
    val views = RemoteViews(context.packageName, R.layout.widget_calendar)
    views.setInt(
        R.id.widget_root,
        "setBackgroundResource",
        if (dark) R.drawable.widget_background_dark else R.drawable.widget_background_light
    )
    views.setTextViewText(R.id.widget_weekday, texts.weekday)
    views.setTextColor(R.id.widget_weekday, primary)
    views.setTextViewText(R.id.widget_solar, texts.solarDate)
    views.setTextColor(R.id.widget_solar, onSurface)
    views.setTextViewText(R.id.widget_lunar, texts.lunarDate)
    views.setTextColor(R.id.widget_lunar, primary)
    views.setTextViewText(R.id.widget_canchi, texts.canChi)
    views.setTextColor(R.id.widget_canchi, onSurfaceVariant)
    if (texts.occasion != null) {
        views.setViewVisibility(R.id.widget_occasion, View.VISIBLE)
        views.setTextViewText(R.id.widget_occasion, texts.occasion)
        views.setTextColor(R.id.widget_occasion, primary)
    } else {
        views.setViewVisibility(R.id.widget_occasion, View.GONE)
    }
    if (texts.eventsTitle != null) {
        views.setViewVisibility(R.id.widget_events_title, View.VISIBLE)
        views.setTextViewText(R.id.widget_events_title, texts.eventsTitle)
        views.setTextColor(R.id.widget_events_title, onSurface)
    } else {
        views.setViewVisibility(R.id.widget_events_title, View.GONE)
    }
    val eventViews = listOf(R.id.widget_event_1, R.id.widget_event_2, R.id.widget_event_3)
    eventViews.forEachIndexed { index, viewId ->
        val line = texts.events.getOrNull(index)
        if (line != null) {
            views.setViewVisibility(viewId, View.VISIBLE)
            views.setTextViewText(viewId, line)
            views.setTextColor(viewId, onSurfaceVariant)
        } else {
            views.setViewVisibility(viewId, View.GONE)
        }
    }
    if (texts.emptyEvents != null) {
        views.setViewVisibility(R.id.widget_events_empty, View.VISIBLE)
        views.setTextViewText(R.id.widget_events_empty, texts.emptyEvents)
        views.setTextColor(R.id.widget_events_empty, onSurfaceVariant)
    } else {
        views.setViewVisibility(R.id.widget_events_empty, View.GONE)
    }
    views.setOnClickPendingIntent(
        R.id.widget_root,
        widgetOpenPendingIntent(context, widgetId, snapshot.today)
    )
    return views
}

internal fun widgetOpenIntent(context: Context, date: LocalDate): Intent =
    Intent(context, MainActivity::class.java).apply {
        action = ACTION_OPEN_DAY
        putExtra(EXTRA_DAY_EPOCH, date.toEpochDay())
        addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }

internal fun widgetOpenPendingIntent(
    context: Context,
    widgetId: Int,
    date: LocalDate
): PendingIntent = PendingIntent.getActivity(
    context,
    widgetId,
    widgetOpenIntent(context, date),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)

internal fun nextMidnightMillis(
    zone: ZoneId,
    now: ZonedDateTime = ZonedDateTime.now(zone)
): Long = now.toLocalDate().plusDays(1)
    .atStartOfDay(zone)
    .plusSeconds(30)
    .toInstant()
    .toEpochMilli()

internal fun scheduleMidnight(context: Context, zone: ZoneId) {
    val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
    val pending = PendingIntent.getBroadcast(
        context,
        REQUEST_MIDNIGHT,
        Intent(context, CalendarWidgetProvider::class.java).setAction(ACTION_REFRESH),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    runCatching {
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextMidnightMillis(zone),
            pending
        )
    }
}

internal fun cancelMidnight(context: Context) {
    val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
    val pending = PendingIntent.getBroadcast(
        context,
        REQUEST_MIDNIGHT,
        Intent(context, CalendarWidgetProvider::class.java).setAction(ACTION_REFRESH),
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    ) ?: return
    alarmManager.cancel(pending)
    pending.cancel()
}
