package vn.lichgiadinh.calendar.prayers

import java.time.LocalDate
import vn.lichgiadinh.engine.LunarDate

enum class PrayerOccasion(val title: String, val rule: String) {
    GIA_TIEN_MUNG_1_RAM(
        "Gia tiên mùng 1 và rằm",
        "Ngày mùng 1 hoặc ngày rằm (15) âm lịch hằng tháng"
    ),
    NGAY_GIO(
        "Ngày giỗ",
        "Ngày giỗ âm lịch của người thân (tự chọn ngày phù hợp)"
    ),
    ONG_CONG_ONG_TAO(
        "Ông Công Ông Táo",
        "Ngày 23 tháng Chạp âm lịch"
    ),
    GIAO_THUA(
        "Giao thừa ngoài trời",
        "Ngày cuối cùng của năm âm lịch, đêm giao thừa"
    ),
    MUNG_1_TET(
        "Mùng 1 Tết",
        "Ngày mùng 1 tháng Giêng âm lịch"
    ),
    RAM_THANG_GIENG(
        "Rằm tháng Giêng",
        "Ngày rằm (15) tháng Giêng âm lịch"
    ),
    RAM_THANG_BAY(
        "Rằm tháng Bảy",
        "Ngày rằm (15) tháng Bảy âm lịch (lễ Vu Lan)"
    ),
    THANH_MINH(
        "Tiết Thanh minh",
        "Trong tiết Thanh minh, thường từ đầu đến giữa tháng 4 dương lịch"
    )
}

data class Prayer(
    val id: String,
    val title: String,
    val occasion: PrayerOccasion,
    val summary: String,
    val source: String,
    val offerings: List<String>,
    val homage: List<String>,
    val body: List<String>,
    val note: String? = null
)

data class PrayerProfile(
    val hostName: String = "",
    val address: String = ""
)

data class FilledSection(
    val title: String,
    val paragraphs: List<String>
)

data class PersonalizedPrayer(
    val prayer: Prayer,
    val date: LocalDate,
    val lunar: LunarDate,
    val canChiYear: String,
    val sections: List<FilledSection>,
    val fullText: String
)
