package vn.lichgiadinh.calendar.widget

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import vn.lichgiadinh.calendar.DayDetails
import vn.lichgiadinh.calendar.Holiday
import vn.lichgiadinh.calendar.events.Event
import vn.lichgiadinh.calendar.events.EventEngine
import vn.lichgiadinh.calendar.firstDay
import vn.lichgiadinh.calendar.lastDay
import vn.lichgiadinh.calendar.settings.LunarMonthStyle
import vn.lichgiadinh.calendar.settings.lunarMonthName
import vn.lichgiadinh.engine.CanChi

enum class WidgetSize { SMALL, MEDIUM, LARGE }

data class WidgetEventLine(
    val title: String,
    val dateLabel: String
)

data class WidgetSnapshot(
    val today: LocalDate,
    val weekday: String,
    val solarDate: String,
    val lunarDate: String,
    val lunarCompact: String,
    val canChiDay: String,
    val canChiMonth: String,
    val canChiYear: String,
    val occasions: List<String>,
    val upcomingEvents: List<WidgetEventLine>
) {
    val fullCanChi: String
        get() = "Ngày $canChiDay · Tháng $canChiMonth · Năm $canChiYear"
}

data class WidgetTexts(
    val weekday: String,
    val solarDate: String,
    val lunarDate: String,
    val canChi: String,
    val occasion: String?,
    val eventsTitle: String?,
    val events: List<String>,
    val emptyEvents: String?
)

object CalendarWidgetEngine {
    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ROOT)

    fun formatDate(date: LocalDate): String = date.format(dateFormatter)

    fun sizeFor(minWidthDp: Int, minHeightDp: Int): WidgetSize {
        val width = if (minWidthDp > 0) minWidthDp else 250
        val height = if (minHeightDp > 0) minHeightDp else 140
        return when {
            width < 180 || height < 110 -> WidgetSize.SMALL
            width >= 250 && height >= 160 -> WidgetSize.LARGE
            else -> WidgetSize.MEDIUM
        }
    }

    fun build(
        today: LocalDate,
        holidays: List<Holiday>,
        events: List<Event>,
        lunarMonthStyle: LunarMonthStyle = LunarMonthStyle.NUMBER,
        maxEvents: Int = 3
    ): WidgetSnapshot {
        val safeToday = today.coerceIn(firstDay, lastDay)
        val details = DayDetails(safeToday, holidays, emptyList(), lunarMonthStyle)
        val lunar = details.lunar
        val yearCanChi = CanChi.year(lunar.year)
        val monthLabel = lunarMonthName(lunar.month, lunarMonthStyle)
        val lunarDate = "Ngày ${lunar.day} tháng $monthLabel" +
            "${if (lunar.leap) " nhuận" else ""} năm $yearCanChi"
        val lunarCompact = "${lunar.day}/${lunar.month}" +
            "${if (lunar.leap) " nhuận" else ""} $yearCanChi"
        val upcoming = EventEngine.upcomingEvents(events, safeToday, maxEvents.coerceAtLeast(0))
            .map { WidgetEventLine(it.event.title, formatDate(it.date)) }
        return WidgetSnapshot(
            today = safeToday,
            weekday = details.weekday,
            solarDate = formatDate(safeToday),
            lunarDate = lunarDate,
            lunarCompact = lunarCompact,
            canChiDay = CanChi.day(safeToday),
            canChiMonth = CanChi.month(lunar),
            canChiYear = yearCanChi,
            occasions = details.labels,
            upcomingEvents = upcoming
        )
    }

    fun texts(snapshot: WidgetSnapshot, size: WidgetSize): WidgetTexts {
        val compact = size == WidgetSize.SMALL
        val eventLimit = when (size) {
            WidgetSize.SMALL -> 0
            WidgetSize.MEDIUM -> 1
            WidgetSize.LARGE -> 3
        }
        val events = snapshot.upcomingEvents.take(eventLimit)
            .map { "${it.dateLabel} · ${it.title}" }
        val occasion = if (compact || snapshot.occasions.isEmpty()) {
            null
        } else {
            "Dịp: ${snapshot.occasions.joinToString(" · ")}"
        }
        return WidgetTexts(
            weekday = snapshot.weekday,
            solarDate = snapshot.solarDate,
            lunarDate = if (compact) "Âm lịch: ${snapshot.lunarCompact}" else "Âm lịch: ${snapshot.lunarDate}",
            canChi = if (compact) "Can Chi: ${snapshot.canChiDay}" else "Can Chi: ${snapshot.fullCanChi}",
            occasion = occasion,
            eventsTitle = if (compact) null else "Sự kiện sắp tới",
            events = events,
            emptyEvents = if (compact || events.isNotEmpty()) null else "Chưa có sự kiện sắp tới"
        )
    }
}
