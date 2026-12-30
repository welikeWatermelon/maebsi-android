package com.welikewatermelon.maebsi.ui.alarm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.welikewatermelon.maebsi.data.SettingsRepository
import com.welikewatermelon.maebsi.model.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AlarmUiState(
    val settings: Settings,
    /** 알림을 켜려 했지만 폰 설정에서 막혀 있다. */
    val isBlocked: Boolean,
)

class AlarmViewModel(
    private val repository: SettingsRepository,
) : ViewModel() {
    private val isBlocked = MutableStateFlow(false)

    /** 저장된 값을 읽기 전에는 null */
    val uiState: StateFlow<AlarmUiState?> =
        combine(repository.settings, isBlocked, ::AlarmUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), initialValue = null)

    /** @param isAllowed 이 폰에서 알림을 보내도 되는지 */
    fun turnOn(isAllowed: Boolean) {
        isBlocked.value = !isAllowed
        setOn(isAllowed)
    }

    fun turnOff() {
        isBlocked.value = false
        setOn(false)
    }

    fun setHour(hour: Int) {
        viewModelScope.launch { repository.updateAlarm { it.copy(hour = hour) } }
    }

    fun setMinute(minute: Int) {
        viewModelScope.launch { repository.updateAlarm { it.copy(minute = minute) } }
    }

    private fun setOn(isOn: Boolean) {
        viewModelScope.launch { repository.updateAlarm { it.copy(isOn = isOn) } }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
