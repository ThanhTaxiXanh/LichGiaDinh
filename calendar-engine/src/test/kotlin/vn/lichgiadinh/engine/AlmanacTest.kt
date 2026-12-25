package vn.lichgiadinh.engine

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.*
import org.junit.Test

class AlmanacTest {
    // 10 Feb 2024 was Giáp Thìn. Four days earlier was a Tý day.
    private val ty = LocalDate.of(2024, 2, 6)

    @Test fun allDayPairsFollowTraditionalTable() {
        val rows = listOf(
            "Tý Sửu Mão Ngọ Thân Dậu", "Dần Mão Tỵ Thân Tuất Hợi",
            "Tý Sửu Thìn Tỵ Mùi Tuất", "Tý Dần Mão Ngọ Mùi Dậu",
            "Dần Thìn Tỵ Thân Dậu Hợi", "Sửu Thìn Ngọ Mùi Tuất Hợi"
        )
        repeat(12) { i ->
            val hours = AuspiciousHours.forDate(ty.plusDays(i.toLong()))
            assertEquals(12, hours.map { it.branch }.distinct().size)
            assertEquals(rows[i % 6], hours.filter { it.auspicious }.joinToString(" ") { it.branch })
            hours.forEach { slot ->
                assertEquals(slot, AuspiciousHours.currentHour(slot.start))
                assertEquals(slot, AuspiciousHours.currentHour(slot.end.minusNanos(1)))
                assertNotEquals(slot, AuspiciousHours.currentHour(slot.end))
                val next = AuspiciousHours.nextAuspicious(slot.start)
                assertTrue(next.auspicious && next.start > slot.start)
            }
        }
    }

    @Test fun lateTyUsesNextTableButMidnightDoesNotSplitTheSlot() {
        val before = ty.atTime(22, 59)
        val late = ty.atTime(23, 0)
        assertEquals("Hợi", AuspiciousHours.currentHour(before).branch)
        assertEquals("Tý", AuspiciousHours.currentHour(late).branch)
        assertFalse(AuspiciousHours.currentHour(late).auspicious)
        assertEquals(AuspiciousHours.currentHour(late), AuspiciousHours.currentHour(ty.plusDays(1).atStartOfDay()))
        assertEquals(ty.plusDays(1).atTime(3, 0), AuspiciousHours.nextAuspicious(before).start)
        assertEquals(ty.atTime(23, 0).minusDays(1), AuspiciousHours.nextAuspicious(ty.minusDays(1).atTime(22, 59)).start)
        assertEquals(ty.atTime(1, 0), AuspiciousHours.nextAuspicious(ty.atStartOfDay()).start)
    }

    @Test fun relationsUseTamHopAndLucXung() {
        val rat = AuspiciousHours.relations(ty)
        assertEquals(setOf("Thìn", "Thân"), rat.compatible.toSet())
        assertEquals("Ngọ", rat.conflicting)
        val dragon = AuspiciousHours.relations(ty.plusDays(4))
        assertEquals(setOf("Thân", "Tý"), dragon.compatible.toSet())
        assertEquals("Tuất", dragon.conflicting)
    }

    @Test fun all2025TermsMatchIndependentVietnameseTimesWithinTwentyMinutes() {
        val rows = checkNotNull(javaClass.getResourceAsStream("/terms2025.csv"))
            .bufferedReader().use { it.readLines() }
        assertEquals(24, rows.size)
        for (row in rows) {
            val (iso, name) = row.split(',')
            val expected = LocalDateTime.parse(iso)
            val change = checkNotNull(SolarTerms.changeOn(expected.toLocalDate())) { row }
            assertEquals(row, name, change.after)
            assertTrue("$row: ${change.time}", Duration.between(expected, change.time).abs() <= Duration.ofMinutes(20))
            assertEquals(change.before, SolarTerms.at(change.time.minusMinutes(1)))
            assertEquals(change.after, SolarTerms.at(change.time))
        }
        assertNull(SolarTerms.changeOn(LocalDate.of(2025, 3, 21)))
        assertEquals("Đông chí", SolarTerms.at(LocalDateTime.of(2026, 1, 1, 0, 0)))
    }
}
