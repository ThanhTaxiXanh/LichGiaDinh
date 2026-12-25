package vn.lichgiadinh.calendar.prayers

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.lichgiadinh.engine.LunarDate
import vn.lichgiadinh.engine.SolarTerms
import vn.lichgiadinh.engine.VietnameseCalendar

class PrayerEngineTest {
    @Test
    fun libraryProvidesEightCompletePrayersWithKnownPlaceholders() {
        assertEquals(8, PrayerLibrary.prayers.size)
        assertEquals(8, PrayerLibrary.prayers.map { it.id }.toSet().size)
        assertEquals(PrayerOccasion.entries.toSet(), PrayerLibrary.prayers.map { it.occasion }.toSet())
        PrayerLibrary.prayers.forEach { prayer ->
            assertTrue(prayer.title.isNotBlank())
            assertTrue(prayer.summary.isNotBlank())
            assertTrue(prayer.source.isNotBlank())
            assertTrue(prayer.offerings.isNotEmpty())
            assertTrue(prayer.homage.isNotEmpty())
            assertTrue(prayer.body.isNotEmpty())
            assertEquals(emptySet<String>(), PrayerEngine.unknownPlaceholders(prayer))
            assertNotNull(PrayerLibrary.byId(prayer.id))
        }
        assertEquals(
            listOf(
                "gia-tien-mung-1-ram",
                "ngay-gio",
                "ong-cong-ong-tao",
                "giao-thua-ngoai-troi",
                "mung-1-tet",
                "ram-thang-gieng",
                "ram-thang-bay",
                "thanh-minh"
            ),
            PrayerLibrary.prayers.map { it.id }
        )
    }

    @Test
    fun searchMatchesTitlesContentAndIsAccentInsensitive() {
        assertEquals(8, PrayerEngine.search("").size)
        assertEquals(8, PrayerEngine.search("   ").size)
        val tao = PrayerEngine.search("ông táo")
        assertEquals(listOf("ong-cong-ong-tao"), tao.map { it.id })
        assertEquals(listOf("ong-cong-ong-tao"), PrayerEngine.search("ong cong").map { it.id })
        assertEquals(listOf("ong-cong-ong-tao"), PrayerEngine.search("ca chep").map { it.id })
        assertEquals(listOf("ram-thang-bay"), PrayerEngine.search("vu lan").map { it.id })
        assertEquals(listOf("ram-thang-bay"), PrayerEngine.search("ram thang bay").map { it.id })
        assertEquals(listOf("thanh-minh"), PrayerEngine.search("thanh minh").map { it.id })
        assertEquals(listOf("ngay-gio"), PrayerEngine.search("van khan ngay gio").map { it.id })
        assertEquals(listOf("gia-tien-mung-1-ram"), PrayerEngine.search("gia tien mung 1").map { it.id })
        assertTrue(PrayerEngine.search("khong co bai nay").isEmpty())
    }

    @Test
    fun occasionMatchingFollowsLunarCalendarAndSolarTerms() {
        val tet = VietnameseCalendar.lunarToSolar(LunarDate(2025, 1, 1))
        assertEquals(LocalDate.of(2025, 1, 29), tet)
        assertTrue(PrayerEngine.matches(PrayerOccasion.MUNG_1_TET, tet))
        assertTrue(PrayerEngine.matches(PrayerOccasion.GIA_TIEN_MUNG_1_RAM, tet))
        assertFalse(PrayerEngine.matches(PrayerOccasion.RAM_THANG_GIENG, tet))
        assertEquals(PrayerOccasion.MUNG_1_TET, PrayerEngine.matchingPrayers(tet).first().occasion)

        val lastLength = VietnameseCalendar.lunarMonth(2024, 12).length
        val giaoThua = VietnameseCalendar.lunarToSolar(LunarDate(2024, 12, lastLength))
        assertEquals(tet.minusDays(1), giaoThua)
        assertTrue(PrayerEngine.matches(PrayerOccasion.GIAO_THUA, giaoThua))
        assertFalse(PrayerEngine.matches(PrayerOccasion.GIAO_THUA, giaoThua.minusDays(1)))
        assertFalse(PrayerEngine.matches(PrayerOccasion.MUNG_1_TET, giaoThua))
        assertTrue(PrayerEngine.matches(PrayerOccasion.GIAO_THUA, tet.minusDays(1)))

        val ramGieng = VietnameseCalendar.lunarToSolar(LunarDate(2025, 1, 15))
        assertEquals(LocalDate.of(2025, 2, 12), ramGieng)
        assertTrue(PrayerEngine.matches(PrayerOccasion.RAM_THANG_GIENG, ramGieng))
        assertTrue(PrayerEngine.matches(PrayerOccasion.GIA_TIEN_MUNG_1_RAM, ramGieng))
        assertEquals(PrayerOccasion.RAM_THANG_GIENG, PrayerEngine.matchingPrayers(ramGieng).first().occasion)

        val ramBay = VietnameseCalendar.lunarToSolar(LunarDate(2025, 7, 15))
        assertTrue(PrayerEngine.matches(PrayerOccasion.RAM_THANG_BAY, ramBay))
        assertFalse(PrayerEngine.matches(PrayerOccasion.RAM_THANG_GIENG, ramBay))

        val taoQuan = VietnameseCalendar.lunarToSolar(LunarDate(2025, 12, 23))
        assertTrue(PrayerEngine.matches(PrayerOccasion.ONG_CONG_ONG_TAO, taoQuan))
        assertFalse(PrayerEngine.matches(PrayerOccasion.ONG_CONG_ONG_TAO, taoQuan.plusDays(1)))

        assertFalse(PrayerEngine.matches(PrayerOccasion.NGAY_GIO, ramGieng))
        assertTrue(PrayerEngine.matchingOccasions(LocalDate.of(1899, 12, 31)).isEmpty())

        val thanhMinh = (1..15).map { LocalDate.of(2025, 4, it) }
            .first { SolarTerms.changeOn(it)?.after == "Thanh minh" }
        assertTrue(PrayerEngine.matches(PrayerOccasion.THANH_MINH, thanhMinh))
        assertTrue(PrayerEngine.matches(PrayerOccasion.THANH_MINH, thanhMinh.plusDays(1)))
        assertFalse(PrayerEngine.matches(PrayerOccasion.THANH_MINH, thanhMinh.minusDays(1)))
        assertFalse(PrayerEngine.matches(PrayerOccasion.THANH_MINH, LocalDate.of(2025, 5, 15)))
    }

    @Test
    fun personalizationFillsLunarDateCanChiYearAndIdentity() {
        val date = LocalDate.of(2025, 2, 12)
        val prayer = PrayerLibrary.byId("ram-thang-gieng")!!
        val profile = PrayerProfile(
            hostName = "Nguyễn Văn A",
            address = "Thôn 1, xã B, huyện C, tỉnh D"
        )
        val personalized = PrayerEngine.personalize(prayer, date, profile)
        assertEquals(LunarDate(2025, 1, 15), personalized.lunar)
        assertEquals("Ất Tỵ", personalized.canChiYear)
        assertEquals(listOf("Khai lễ", "Người khấn", "Nội dung khấn"), personalized.sections.map { it.title })
        val body = personalized.sections.flatMap { it.paragraphs }.joinToString("\n")
        assertTrue(body.contains("Con là Nguyễn Văn A, ngụ tại Thôn 1, xã B, huyện C, tỉnh D."))
        assertTrue(body.contains("Hôm nay là ngày 15 tháng 1 năm Ất Tỵ, tức ngày 12 tháng 2 năm 2025."))
        assertTrue(body.contains("Nam mô A Di Đà Phật (3 lần)."))
        assertTrue(personalized.fullText.contains("Văn khấn Rằm tháng Giêng"))
        assertTrue(personalized.fullText.contains("năm Ất Tỵ"))
        assertTrue(personalized.fullText.contains("Nguồn:"))
        assertFalse(personalized.fullText.contains("{{"))
        assertTrue(personalized.sections.flatMap { it.paragraphs }.none { it.contains("{{") })
    }

    @Test
    fun missingProfileDataOmitsIdentityWithoutLeavingPlaceholders() {
        val date = LocalDate.of(2025, 1, 29)
        val prayer = PrayerLibrary.byId("mung-1-tet")!!
        val empty = PrayerEngine.personalize(prayer, date, PrayerProfile())
        val emptyText = empty.sections.flatMap { it.paragraphs }.joinToString("\n")
        assertFalse(emptyText.contains("Con là"))
        assertFalse(emptyText.contains("ngụ tại"))
        assertFalse(emptyText.contains("{{"))
        assertTrue(emptyText.contains("Nam mô A Di Đà Phật (3 lần)."))
        assertTrue(emptyText.contains("Hôm nay là ngày 1 tháng 1 năm Ất Tỵ, tức ngày 29 tháng 1 năm 2025."))

        val nameOnly = PrayerEngine.personalize(
            prayer, date, PrayerProfile(hostName = "  Trần B  ", address = "   ")
        )
        val nameText = nameOnly.sections.flatMap { it.paragraphs }.joinToString("\n")
        assertTrue(nameText.contains("Con là Trần B."))
        assertFalse(nameText.contains("ngụ tại"))
        assertFalse(nameText.contains("{{"))

        val addressOnly = PrayerEngine.personalize(
            prayer, date, PrayerProfile(hostName = "", address = "Xã X, huyện Y")
        )
        val addressText = addressOnly.sections.flatMap { it.paragraphs }.joinToString("\n")
        assertTrue(addressText.contains("Con ngụ tại Xã X, huyện Y."))
        assertFalse(addressText.contains("Con là"))
        assertFalse(addressText.contains("{{"))
    }

    @Test
    fun personalizationHandlesLeapMonthAndOutOfRangeDates() {
        val leapDate = VietnameseCalendar.lunarToSolar(LunarDate(2025, 6, 15, true))
        val prayer = PrayerLibrary.byId("gia-tien-mung-1-ram")!!
        val leap = PrayerEngine.personalize(prayer, leapDate, PrayerProfile())
        assertTrue(leap.lunar.leap)
        val leapText = leap.sections.flatMap { it.paragraphs }.joinToString("\n")
        assertTrue(leapText.contains("ngày 15 tháng 6 nhuận năm Ất Tỵ"))
        assertFalse(leap.fullText.contains("{{"))

        val early = PrayerEngine.personalize(prayer, LocalDate.of(1899, 1, 1), PrayerProfile())
        assertEquals(LocalDate.of(1900, 1, 1), early.date)
        val late = PrayerEngine.personalize(prayer, LocalDate.of(2200, 1, 1), PrayerProfile())
        assertEquals(LocalDate.of(2100, 12, 31), late.date)
    }
}
