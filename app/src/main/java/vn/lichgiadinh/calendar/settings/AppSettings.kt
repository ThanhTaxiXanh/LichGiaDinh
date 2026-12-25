package vn.lichgiadinh.calendar.settings

import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import vn.lichgiadinh.calendar.AppPalette
import vn.lichgiadinh.calendar.AppThemeMode
import vn.lichgiadinh.calendar.notifications.VIETNAM_ZONE

enum class LunarMonthStyle(val label: String) {
    NUMBER("Số (tháng 1)"),
    TRADITIONAL("Truyền thống (tháng Giêng)")
}

enum class WeekStart(val label: String) {
    MONDAY("Thứ Hai"),
    SUNDAY("Chủ nhật")
}

enum class CalendarTimezone(val id: String, val label: String) {
    VIETNAM("Asia/Ho_Chi_Minh", "Asia/Ho_Chi_Minh (UTC+7)"),
    SYSTEM("system", "Theo thiết bị")
}

enum class AppLanguage(val label: String) {
    VIETNAMESE("Tiếng Việt"),
    ENGLISH("English")
}

enum class StartTab(val route: String, val label: String) {
    TODAY("today", "Hôm nay"),
    CALENDAR("month", "Lịch"),
    WEATHER("weather", "Thời tiết"),
    EVENTS("events", "Sự kiện")
}

data class AppSettings(
    val palette: AppPalette = AppPalette.XANH_NGOC,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val lunarMonthStyle: LunarMonthStyle = LunarMonthStyle.NUMBER,
    val weekStart: WeekStart = WeekStart.MONDAY,
    val timezone: CalendarTimezone = CalendarTimezone.VIETNAM,
    val language: AppLanguage = AppLanguage.VIETNAMESE,
    val startTab: StartTab = StartTab.TODAY,
    val autoUpdate: Boolean = false
) {
    fun zoneId(): ZoneId =
        if (timezone == CalendarTimezone.SYSTEM) ZoneId.systemDefault() else ZoneId.of(timezone.id)
}

fun lunarMonthName(month: Int, style: LunarMonthStyle): String {
    if (style == LunarMonthStyle.NUMBER) return month.toString()
    return when (month) {
        1 -> "Giêng"
        2 -> "Hai"
        3 -> "Ba"
        4 -> "Tư"
        5 -> "Năm"
        6 -> "Sáu"
        7 -> "Bảy"
        8 -> "Tám"
        9 -> "Chín"
        10 -> "Mười"
        11 -> "Mười một"
        12 -> "Chạp"
        else -> month.toString()
    }
}

class ZoneAwareClock(initialZone: ZoneId = VIETNAM_ZONE) : Clock() {
    @Volatile
    private var currentZone: ZoneId = initialZone

    fun setZone(zone: ZoneId) {
        currentZone = zone
    }

    override fun getZone(): ZoneId = currentZone

    override fun withZone(zone: ZoneId): Clock = Clock.system(zone)

    override fun instant(): Instant = Instant.now()

    override fun millis(): Long = System.currentTimeMillis()
}
