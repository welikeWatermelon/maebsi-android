package com.welikewatermelon.maebsi.model

import com.welikewatermelon.maebsi.ui.calendar.weeks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class DateTest {
    @Test
    fun `요일을 붙여 읽는다`() {
        assertEquals("12월 24일 목", LocalDate.of(2026, 12, 24).shortName)
        assertEquals("12월 27일 일요일", LocalDate.of(2026, 12, 27).spokenName)
    }

    @Test
    fun `달력은 일요일부터 시작하고 모든 줄이 7칸이다`() {
        // 2026년 12월 1일은 화요일이다.
        val weeks = YearMonth.of(2026, 12).weeks()
        assertEquals(listOf(null, null, LocalDate.of(2026, 12, 1)), weeks.first().take(3))
        assertTrue(weeks.all { it.size == 7 })
        assertEquals(31, weeks.flatten().filterNotNull().size)
    }

    // 실제로 2026년 12월 9일이 그믐, 12월 24일이 보름이었다.
    @Test
    fun `보름과 그믐을 알아본다`() {
        val fullMoon = MoonPhase.on(LocalDate.of(2026, 12, 24))
        val newMoon = MoonPhase.on(LocalDate.of(2026, 12, 9))
        assertTrue(fullMoon.isFull)
        assertTrue(fullMoon.terminator < -0.98)
        assertFalse(newMoon.isFull)
        assertTrue(newMoon.terminator > 0.98)
    }

    @Test
    fun `보름이 지나면 왼쪽이 밝다`() {
        assertFalse(MoonPhase.on(LocalDate.of(2026, 12, 16)).isWaning)
        assertTrue(MoonPhase.on(LocalDate.of(2026, 12, 30)).isWaning)
    }
}
