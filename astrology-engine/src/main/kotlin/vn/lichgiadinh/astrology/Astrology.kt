package vn.lichgiadinh.astrology

import java.time.LocalDate
import java.time.Period
import vn.lichgiadinh.engine.LunarDate
import vn.lichgiadinh.engine.VietnameseCalendar

sealed interface BirthInput {
    data class Solar(val date: LocalDate) : BirthInput
    data class LunarYear(val year: Int) : BirthInput
}

data class BirthReading(
    val input: BirthInput,
    val birthLunarYear: Int,
    val birthLunarDate: LunarDate?,
    val solarAge: Int,
    val solarAgeIsEstimate: Boolean,
    val lunarAge: Int,
    val canChi: String,
    val heavenlyStem: String,
    val earthlyBranch: String,
    val zodiac: String,
    val napAmElement: String,
    val napAmName: String,
    val tamHop: List<String>,
    val lucHop: String,
    val tuongXung: String
)

object AstrologyEngine {
    private val stems = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    private val branches = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
    private val animals = listOf("Chuột", "Trâu", "Hổ", "Mèo", "Rồng", "Rắn", "Ngựa", "Dê", "Khỉ", "Gà", "Chó", "Lợn")

    // Standard 60-year nạp âm table: each pair of consecutive Can Chi shares one entry.
    private val napAmNames = listOf(
        "Hải Trung Kim", "Lư Trung Hỏa", "Đại Lâm Mộc", "Lộ Bàng Thổ", "Kiếm Phong Kim",
        "Sơn Đầu Hỏa", "Giản Hạ Thủy", "Thành Đầu Thổ", "Bạch Lạp Kim", "Dương Liễu Mộc",
        "Tuyền Trung Thủy", "Ốc Thượng Thổ", "Tích Lịch Hỏa", "Tùng Bách Mộc", "Trường Lưu Thủy",
        "Sa Trung Kim", "Sơn Hạ Hỏa", "Bình Địa Mộc", "Bích Thượng Thổ", "Kim Bạch Kim",
        "Phú Đăng Hỏa", "Thiên Hà Thủy", "Đại Dịch Thổ", "Thoa Xuyến Kim", "Tang Đố Mộc",
        "Đại Khê Thủy", "Sa Trung Thổ", "Thiên Thượng Hỏa", "Thạch Lựu Mộc", "Đại Hải Thủy"
    )
    private val napAmElements = listOf(
        "Kim", "Hỏa", "Mộc", "Thổ", "Kim",
        "Hỏa", "Thủy", "Thổ", "Kim", "Mộc",
        "Thủy", "Thổ", "Hỏa", "Mộc", "Thủy",
        "Kim", "Hỏa", "Mộc", "Thổ", "Kim",
        "Hỏa", "Thủy", "Thổ", "Kim", "Mộc",
        "Thủy", "Thổ", "Hỏa", "Mộc", "Thủy"
    )

    private val tamHopGroups = listOf(
        listOf(8, 0, 4),   // Thân – Tý – Thìn
        listOf(2, 6, 10),  // Dần – Ngọ – Tuất
        listOf(11, 3, 7),  // Hợi – Mão – Mùi
        listOf(5, 9, 1)    // Tỵ – Dậu – Sửu
    )

    private val lucHopPartner = mapOf(
        0 to 1, 1 to 0,
        2 to 11, 11 to 2,
        3 to 10, 10 to 3,
        4 to 9, 9 to 4,
        5 to 8, 8 to 5,
        6 to 7, 7 to 6
    )

    fun validateSolarBirth(date: LocalDate, today: LocalDate): String? {
        val first = LocalDate.of(1900, 1, 1)
        val last = LocalDate.of(2100, 12, 31)
        if (date < first) return "Ngày sinh phải từ năm 1900 trở đi."
        if (date > today) return "Ngày sinh không được ở tương lai."
        if (date > last || today > last) return "Ngày sinh vượt phạm vi lịch 1900–2100."
        return null
    }

    fun validateLunarYear(year: Int?, today: LocalDate): String? {
        if (year == null) return "Nhập năm sinh âm bằng số."
        if (today.year !in 1900..2100) return "Ngày hiện tại vượt phạm vi lịch 1900–2100."
        val currentLunarYear = VietnameseCalendar.solarToLunar(today).year
        if (year !in 1900..currentLunarYear) {
            return "Năm sinh âm phải từ 1900 đến $currentLunarYear."
        }
        return null
    }

    fun read(input: BirthInput, today: LocalDate): BirthReading? {
        return when (input) {
            is BirthInput.Solar -> {
                if (validateSolarBirth(input.date, today) != null) return null
                val lunarDate = VietnameseCalendar.solarToLunar(input.date)
                buildReading(
                    input = input,
                    birthLunarYear = lunarDate.year,
                    birthLunarDate = lunarDate,
                    solarAge = Period.between(input.date, today).years,
                    solarAgeIsEstimate = false,
                    today = today
                )
            }
            is BirthInput.LunarYear -> {
                if (validateLunarYear(input.year, today) != null) return null
                buildReading(
                    input = input,
                    birthLunarYear = input.year,
                    birthLunarDate = null,
                    solarAge = maxOf(0, today.year - input.year),
                    solarAgeIsEstimate = true,
                    today = today
                )
            }
        }
    }

    private fun buildReading(
        input: BirthInput,
        birthLunarYear: Int,
        birthLunarDate: LunarDate?,
        solarAge: Int,
        solarAgeIsEstimate: Boolean,
        today: LocalDate
    ): BirthReading {
        val currentLunarYear = VietnameseCalendar.solarToLunar(today).year
        val lunarAge = maxOf(1, currentLunarYear - birthLunarYear + 1)
        val stemIndex = Math.floorMod(birthLunarYear + 6, 10)
        val branchIndex = Math.floorMod(birthLunarYear + 8, 12)
        val cycleIndex = Math.floorMod(birthLunarYear - 4, 60)
        val pairIndex = cycleIndex / 2
        val group = tamHopGroups.first { branchIndex in it }
        val tamHop = group.filter { it != branchIndex }.map(::branchLabel)
        val lucHop = branchLabel(lucHopPartner.getValue(branchIndex))
        val tuongXung = branchLabel((branchIndex + 6) % 12)
        return BirthReading(
            input = input,
            birthLunarYear = birthLunarYear,
            birthLunarDate = birthLunarDate,
            solarAge = solarAge,
            solarAgeIsEstimate = solarAgeIsEstimate,
            lunarAge = lunarAge,
            canChi = "${stems[stemIndex]} ${branches[branchIndex]}",
            heavenlyStem = stems[stemIndex],
            earthlyBranch = branches[branchIndex],
            zodiac = animals[branchIndex],
            napAmElement = napAmElements[pairIndex],
            napAmName = napAmNames[pairIndex],
            tamHop = tamHop,
            lucHop = lucHop,
            tuongXung = tuongXung
        )
    }

    private fun branchLabel(index: Int): String = "${branches[index]} (${animals[index]})"
}
