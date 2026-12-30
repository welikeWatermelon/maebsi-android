package com.welikewatermelon.maebsi.ui.alarm

import com.welikewatermelon.maebsi.model.Alarm
import com.welikewatermelon.maebsi.testing.MainDispatcherRule
import com.welikewatermelon.maebsi.testing.SettingsRule
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AlarmViewModelTest {
    @get:Rule(order = 0)
    val mainDispatcher = MainDispatcherRule()

    @get:Rule(order = 1)
    val settings = SettingsRule()

    private val viewModel by lazy { AlarmViewModel(settings.repository) }

    private fun state() = runBlocking { viewModel.uiState.filterNotNull().first() }

    @Test
    fun `처음에는 꺼져 있고 7시다`() {
        assertEquals(Alarm(isOn = false, hour = 7, minute = 0), state().settings.alarm)
    }

    @Test
    fun `켜고 고른 시각이 저장된다`() {
        viewModel.turnOn(isAllowed = true)
        viewModel.setHour(11)
        viewModel.setMinute(5)
        assertEquals(Alarm(isOn = true, hour = 11, minute = 5), state().settings.alarm)
        assertEquals("11:05", state().settings.alarm.timeText)
    }

    @Test
    fun `폰에서 막혀 있으면 켜지지 않고 알려준다`() {
        viewModel.turnOn(isAllowed = false)
        assertTrue(state().isBlocked)
        assertFalse(state().settings.alarm.isOn)
    }

    @Test
    fun `고를 수 있는 시각은 6시부터 11시 55분까지 5분 단위다`() {
        assertEquals(listOf(6, 7, 8, 9, 10, 11), Alarm.HOURS)
        assertEquals(12, Alarm.MINUTES.size)
        assertEquals(55, Alarm.MINUTES.last())
    }
}
