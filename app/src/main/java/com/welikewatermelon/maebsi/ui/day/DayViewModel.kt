package com.welikewatermelon.maebsi.ui.day

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.welikewatermelon.maebsi.data.RecommendationRepository
import com.welikewatermelon.maebsi.data.SettingsRepository
import com.welikewatermelon.maebsi.model.OutfitCategory
import com.welikewatermelon.maebsi.model.SEOUL
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.Clock
import java.time.LocalDate

class DayViewModel(
    private val recommendationRepository: RecommendationRepository,
    private val settingsRepository: SettingsRepository,
    private val clock: Clock = Clock.system(SEOUL),
) : ViewModel() {
    private val _uiState = MutableStateFlow(DayUiState(today = LocalDate.now(clock)))
    val uiState: StateFlow<DayUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    /** 앱을 켜거나 돌아왔을 때. 날이 바뀌었거나 새벽에 오늘 추천이 바뀌었을 수 있다. */
    fun refresh() {
        restartLoading {
            val category = settingsRepository.settings.first().category
            val today = LocalDate.now(clock)
            _uiState.update {
                it.copy(
                    today = today,
                    selectedDate = if (it.isToday) today else it.selectedDate,
                    category = category,
                )
            }
            reload(DayKey(today, category))
            loadAroundSelected()
            OutfitCategory.entries.filter { it != category }.forEach { reload(DayKey(today, it)) }
        }
    }

    fun move(days: Int) {
        val state = uiState.value
        if (state.canMove(days)) select(state.selectedDate.plusDays(days.toLong()))
    }

    fun select(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = minOf(date, it.today)) }
        restartLoading(::loadAroundSelected)
    }

    fun selectCategory(category: OutfitCategory) {
        _uiState.update { it.copy(category = category) }
        viewModelScope.launch { settingsRepository.setCategory(category) }
        restartLoading(::loadAroundSelected)
    }

    fun retry() {
        val state = uiState.value
        setDay(DayKey(state.selectedDate, state.category), DayState.Loading)
        restartLoading(::loadAroundSelected)
    }

    /** 날짜나 스타일을 바꾸면 이전 요청은 필요 없다. */
    private fun restartLoading(load: suspend () -> Unit) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch { load() }
    }

    /** 고른 날을 먼저, 그다음 앞뒤 하루를 받는다. */
    private suspend fun loadAroundSelected() {
        val state = uiState.value
        listOf(0L, -1L, 1L)
            .map(state.selectedDate::plusDays)
            .filter { it <= state.today }
            .map { DayKey(it, state.category) }
            .filter { state.days[it] !is DayState.Loaded && state.days[it] != DayState.Missing }
            .forEach { reload(it) }
    }

    private suspend fun reload(key: DayKey) {
        val newDay = fetchDay(key)
        // 이미 보여주던 옷은 새로 받기에 실패해도 그대로 둔다.
        if (newDay == DayState.Failed && uiState.value.days[key] is DayState.Loaded) return
        setDay(key, newDay)
    }

    private suspend fun fetchDay(key: DayKey): DayState =
        try {
            recommendationRepository
                .getRecommendation(key.date, key.category)
                ?.let(DayState::Loaded)
                ?: DayState.Missing
        } catch (_: IOException) {
            DayState.Failed
        }

    private fun setDay(
        key: DayKey,
        day: DayState,
    ) = _uiState.update { it.copy(days = it.days + (key to day)) }
}
