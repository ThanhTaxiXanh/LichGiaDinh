package vn.lichgiadinh.astrology

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.lichgiadinh.engine.LunarDate
import vn.lichgiadinh.engine.VietnameseCalendar

class AstrologyTest {
    private val today = LocalDate.of(2026, 12, 25)

    @Test fun solarBirthNearTetFollowsVietnameseLunarYearBoundary() {
        val eve = LocalDate.of(2025, 1, 28)
        val tet = LocalDate.of(2025, 1, 29)
        val before = AstrologyEngine.read(BirthInput.Solar(eve), tet)
        assertNotNull(before)
        assertEquals(2024, before!!.birthLunarYear)
        assertEquals("Giáp Thìn", before.canChi)
        assertEquals("Rồng", before.zodiac)
        assertEquals("Hỏa", before.napAmElement)
        assertEquals("Phú Đăng Hỏa", before.napAmName)
        assertEquals(0, before.solarAge)
        assertEquals(2, before.lunarAge)

        val onTet = AstrologyEngine.read(BirthInput.Solar(tet), tet)
        assertNotNull(onTet)
        assertEquals(2025, onTet!!.birthLunarYear)
        assertEquals("Ất Tỵ", onTet.canChi)
        assertEquals("Rắn", onTet.zodiac)
        assertEquals(1, onTet.lunarAge)
        assertEquals(0, onTet.solarAge)
        assertFalse(onTet.solarAgeIsEstimate)
    }

    @Test fun solarAgeAndLunarAgeAreDistinct() {
        val birth = LocalDate.of(2024, 2, 10)
        val dayBeforeSolarBirthday = LocalDate.of(2025, 2, 9)
        val reading = AstrologyEngine.read(BirthInput.Solar(birth), dayBeforeSolarBirthday)!!
        assertEquals(0, reading.solarAge)
        assertEquals(2, reading.lunarAge)
        assertFalse(reading.solarAgeIsEstimate)

        val onSolarBirthday = AstrologyEngine.read(BirthInput.Solar(birth), LocalDate.of(2025, 2, 10))!!
        assertEquals(1, onSolarBirthday.solarAge)
        assertEquals(2, onSolarBirthday.lunarAge)
    }

    @Test fun lunarYearInputComputesLunarAgeAndMarksSolarAgeEstimate() {
        val reading = AstrologyEngine.read(BirthInput.LunarYear(1990), today)!!
        val currentLunarYear = VietnameseCalendar.solarToLunar(today).year
        assertEquals(currentLunarYear - 1990 + 1, reading.lunarAge)
        assertEquals(2026 - 1990, reading.solarAge)
        assertTrue(reading.solarAgeIsEstimate)
        assertEquals("Canh Ngọ", reading.canChi)
        assertEquals("Ngựa", reading.zodiac)
        assertEquals("Thổ", reading.napAmElement)
        assertEquals("Lộ Bàng Thổ", reading.napAmName)
    }

    @Test fun canChiZodiacAndNapAmMatchKnownYears() {
        val readings = mapOf(
            1984 to Triple("Giáp Tý", "Chuột", "Kim"),
            2023 to Triple("Quý Mão", "Mèo", "Kim"),
            2025 to Triple("Ất Tỵ", "Rắn", "Hỏa"),
            2026 to Triple("Bính Ngọ", "Ngựa", "Thủy")
        )
        readings.forEach { (year, expected) ->
            val reading = AstrologyEngine.read(BirthInput.LunarYear(year), today)!!
            assertEquals(expected.first, reading.canChi)
            assertEquals(expected.second, reading.zodiac)
            assertEquals(expected.third, reading.napAmElement)
        }
        assertEquals("Kim", AstrologyEngine.read(BirthInput.LunarYear(1984), today)!!.napAmElement)
        assertEquals("Hải Trung Kim", AstrologyEngine.read(BirthInput.LunarYear(1984), today)!!.napAmName)
        assertEquals("Phú Đăng Hỏa", AstrologyEngine.read(BirthInput.LunarYear(2025), today)!!.napAmName)
        assertEquals("Thiên Hà Thủy", AstrologyEngine.read(BirthInput.LunarYear(2026), today)!!.napAmName)
    }

    @Test fun tamHopLucHopAndTuongXungUseStandardTables() {
        val rat = AstrologyEngine.read(BirthInput.LunarYear(1984), today)!!
        assertEquals(listOf("Thân (Khỉ)", "Thìn (Rồng)"), rat.tamHop)
        assertEquals("Sửu (Trâu)", rat.lucHop)
        assertEquals("Ngọ (Ngựa)", rat.tuongXung)

        val snake = AstrologyEngine.read(BirthInput.LunarYear(2025), today)!!
        assertEquals(listOf("Dậu (Gà)", "Sửu (Trâu)"), snake.tamHop)
        assertEquals("Thân (Khỉ)", snake.lucHop)
        assertEquals("Hợi (Lợn)", snake.tuongXung)
    }

    @Test fun everyBranchHasDistinctPartnersAcrossACycle() {
        for (year in 1984..1995) {
            val reading = AstrologyEngine.read(BirthInput.LunarYear(year), today)!!
            assertEquals(2, reading.tamHop.size)
            assertEquals(2, reading.tamHop.toSet().size)
            assertFalse(reading.tamHop.contains("${reading.earthlyBranch} (${reading.zodiac})"))
            assertFalse(reading.lucHop.contains("${reading.earthlyBranch} (${reading.zodiac})"))
            assertFalse(reading.tuongXung.contains("${reading.earthlyBranch} (${reading.zodiac})"))
        }
    }

    @Test fun validationRejectsBadDatesAndLunarYears() {
        assertNotNull(AstrologyEngine.validateSolarBirth(today.plusDays(1), today))
        assertNotNull(AstrologyEngine.validateSolarBirth(LocalDate.of(1899, 12, 31), today))
        assertNull(AstrologyEngine.validateSolarBirth(LocalDate.of(2000, 2, 29), today))
        assertNull(AstrologyEngine.read(BirthInput.Solar(today.plusDays(1)), today))

        val currentLunarYear = VietnameseCalendar.solarToLunar(today).year
        assertNotNull(AstrologyEngine.validateLunarYear(null, today))
        assertNotNull(AstrologyEngine.validateLunarYear(1899, today))
        assertNotNull(AstrologyEngine.validateLunarYear(currentLunarYear + 1, today))
        assertNull(AstrologyEngine.validateLunarYear(2000, today))
        assertNull(AstrologyEngine.validateLunarYear(currentLunarYear, today))
        assertNull(AstrologyEngine.read(BirthInput.LunarYear(1899), today))
    }

    @Test fun lunarDateForSolarBirthIsRetainedForDisplay() {
        val date = LocalDate.of(2025, 1, 29)
        val reading = AstrologyEngine.read(BirthInput.Solar(date), today)!!
        assertEquals(LunarDate(2025, 1, 1, false), reading.birthLunarDate)
        assertNull(AstrologyEngine.read(BirthInput.LunarYear(2025), today)!!.birthLunarDate)
    }

    private data class Triple(val first: String, val second: String, val third: String)
}
