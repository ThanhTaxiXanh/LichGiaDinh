package vn.lichgiadinh.calendar.prayers

import java.text.Normalizer
import java.time.LocalDate
import java.util.Locale
import vn.lichgiadinh.engine.CanChi
import vn.lichgiadinh.engine.LunarDate
import vn.lichgiadinh.engine.SolarTerms
import vn.lichgiadinh.engine.VietnameseCalendar

object PrayerEngine {
    val firstDay: LocalDate = LocalDate.of(1900, 1, 1)
    val lastDay: LocalDate = LocalDate.of(2100, 12, 31)

    private val knownPlaceholders = setOf(
        "lunarDate", "solarDate", "canChiYear", "identity", "hostName", "address"
    )
    private val placeholderRegex = Regex("\\{\\{([a-zA-Z]+)}}")

    private val occasionPriority = listOf(
        PrayerOccasion.GIAO_THUA,
        PrayerOccasion.MUNG_1_TET,
        PrayerOccasion.ONG_CONG_ONG_TAO,
        PrayerOccasion.RAM_THANG_GIENG,
        PrayerOccasion.RAM_THANG_BAY,
        PrayerOccasion.THANH_MINH,
        PrayerOccasion.GIA_TIEN_MUNG_1_RAM,
        PrayerOccasion.NGAY_GIO
    )

    internal fun placeholdersIn(text: String): Set<String> =
        placeholderRegex.findAll(text).map { it.groupValues[1] }.toSet()

    internal fun unknownPlaceholders(prayer: Prayer): Set<String> {
        val texts = prayer.homage + prayer.body + listOfNotNull(prayer.note)
        return texts.flatMap(::placeholdersIn).filter { it !in knownPlaceholders }.toSet()
    }

    fun matchingOccasions(date: LocalDate): List<PrayerOccasion> {
        if (date < firstDay || date > lastDay) return emptyList()
        return occasionPriority.filter { matches(it, date) }
    }

    fun matchingPrayers(date: LocalDate): List<Prayer> {
        val occasions = matchingOccasions(date)
        if (occasions.isEmpty()) return emptyList()
        return occasions.mapNotNull { occasion ->
            PrayerLibrary.prayers.firstOrNull { it.occasion == occasion }
        }
    }

    fun matches(occasion: PrayerOccasion, date: LocalDate): Boolean {
        if (date < firstDay || date > lastDay) return false
        if (occasion == PrayerOccasion.THANH_MINH) {
            return SolarTerms.at(date.atTime(23, 59)) == "Thanh minh"
        }
        val lunar = runCatching { VietnameseCalendar.solarToLunar(date) }.getOrNull() ?: return false
        return when (occasion) {
            PrayerOccasion.GIA_TIEN_MUNG_1_RAM -> lunar.day == 1 || lunar.day == 15
            PrayerOccasion.NGAY_GIO -> false
            PrayerOccasion.ONG_CONG_ONG_TAO ->
                lunar.month == 12 && !lunar.leap && lunar.day == 23
            PrayerOccasion.GIAO_THUA -> isLastLunarDay(lunar)
            PrayerOccasion.MUNG_1_TET ->
                lunar.month == 1 && !lunar.leap && lunar.day == 1
            PrayerOccasion.RAM_THANG_GIENG ->
                lunar.month == 1 && !lunar.leap && lunar.day == 15
            PrayerOccasion.RAM_THANG_BAY ->
                lunar.month == 7 && !lunar.leap && lunar.day == 15
            PrayerOccasion.THANH_MINH -> false
        }
    }

    private fun isLastLunarDay(lunar: LunarDate): Boolean {
        val leapMonth = runCatching { VietnameseCalendar.leapMonth(lunar.year) }.getOrNull()
        val isLeap = leapMonth == 12
        val info = runCatching { VietnameseCalendar.lunarMonth(lunar.year, 12, isLeap) }.getOrNull()
            ?: return false
        return lunar.month == 12 && lunar.leap == isLeap && lunar.day == info.length
    }

    fun normalize(text: String): String {
        val lower = text.lowercase(Locale.ROOT).replace('đ', 'd')
        val decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{M}+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun search(query: String): List<Prayer> {
        val tokens = normalize(query).split(' ').filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return PrayerLibrary.prayers
        return PrayerLibrary.prayers.filter { prayer ->
            val haystack = searchableText(prayer)
            tokens.all { it in haystack }
        }
    }

    private fun searchableText(prayer: Prayer): String = buildString {
        append(prayer.title).append(' ')
        append(prayer.occasion.title).append(' ')
        append(prayer.occasion.rule).append(' ')
        append(prayer.summary).append(' ')
        append(prayer.source).append(' ')
        prayer.offerings.forEach { append(it).append(' ') }
        prayer.homage.forEach { append(it).append(' ') }
        prayer.body.forEach { append(it).append(' ') }
        prayer.note?.let { append(it) }
    }.let(::normalize)

    fun lunarDateText(lunar: LunarDate, canChiYear: String): String =
        "ngày ${lunar.day} tháng ${lunar.month}${if (lunar.leap) " nhuận" else ""} năm $canChiYear"

    fun solarDateText(date: LocalDate): String =
        "ngày ${date.dayOfMonth} tháng ${date.monthValue} năm ${date.year}"

    fun personalDate(date: LocalDate): LocalDate = date.coerceIn(firstDay, lastDay)

    fun personalize(prayer: Prayer, date: LocalDate, profile: PrayerProfile): PersonalizedPrayer {
        val safeDate = personalDate(date)
        val lunar = VietnameseCalendar.solarToLunar(safeDate)
        val canChiYear = CanChi.year(lunar.year)
        val hostName = profile.hostName.trim()
        val address = profile.address.trim()
        val identity = when {
            hostName.isNotEmpty() && address.isNotEmpty() -> "Con là $hostName, ngụ tại $address."
            hostName.isNotEmpty() -> "Con là $hostName."
            address.isNotEmpty() -> "Con ngụ tại $address."
            else -> ""
        }
        fun fill(text: String): String = text
            .replace("{{lunarDate}}", lunarDateText(lunar, canChiYear))
            .replace("{{solarDate}}", solarDateText(safeDate))
            .replace("{{canChiYear}}", canChiYear)
            .replace("{{identity}}", identity)
            .replace("{{hostName}}", hostName)
            .replace("{{address}}", address)
            .trim()

        val opening = listOf("Nam mô A Di Đà Phật (3 lần).") + prayer.homage.map(::fill)
        val people = listOf(
            fill("{{identity}}"),
            fill("Hôm nay là {{lunarDate}}, tức {{solarDate}}.")
        ).filter { it.isNotBlank() }
        val body = prayer.body.map(::fill).filter { it.isNotBlank() }
        val sections = listOf(
            FilledSection("Khai lễ", opening),
            FilledSection("Người khấn", people),
            FilledSection("Nội dung khấn", body)
        ).filter { it.paragraphs.isNotEmpty() }
        val fullText = buildString {
            append(prayer.title).append('\n')
            append(lunarDateText(lunar, canChiYear)).append(" · ")
                .append(solarDateText(safeDate)).append("\n\n")
            sections.forEach { section ->
                append(section.title).append('\n')
                section.paragraphs.forEach { append(it).append('\n') }
                append('\n')
            }
            append("Nguồn: ").append(prayer.source)
        }.trim()
        return PersonalizedPrayer(
            prayer = prayer,
            date = safeDate,
            lunar = lunar,
            canChiYear = canChiYear,
            sections = sections,
            fullText = fullText
        )
    }
}
