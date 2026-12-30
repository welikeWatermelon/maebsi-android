package com.welikewatermelon.maebsi.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.welikewatermelon.maebsi.data.RecommendationRepository
import com.welikewatermelon.maebsi.model.DayRecord
import com.welikewatermelon.maebsi.model.OutfitCategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth

/** 날짜 칸에 보여줄 것 */
enum class CalendarContent(
    val label: String,
) {
    OUTFIT("옷"),
    SUN("해"),
    MOON("달"),
}

data class MonthSection(
    val month: YearMonth,
    val records: Map<LocalDate, DayRecord>,
)

data class CalendarUiState(
    val today: LocalDate,
    val content: CalendarContent = CalendarContent.OUTFIT,
    val sections: List<MonthSection> = emptyList(),
    val hasFailed: Boolean = false,
    /** 더 오래된 기록이 없다. */
    val isFinished: Boolean = false,
)

class CalendarViewModel(
    private val repository: RecommendationRepository,
    private val category: OutfitCategory,
    today: LocalDate,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CalendarUiState(today))
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun selectContent(content: CalendarContent) = _uiState.update { it.copy(content = content) }

    /** 다음으로 오래된 달을 받는다. 이번 달부터 시작하고, 기록이 없는 지난달이 나오면 끝이다. */
    fun loadNextMonth() {
        val state = uiState.value
        if (state.isFinished || loadJob?.isActive == true) return
        val month =
            state.sections
                .lastOrNull()
                ?.month
                ?.minusMonths(1) ?: YearMonth.from(state.today)
        loadJob =
            viewModelScope.launch {
                try {
                    append(month, repository.getRecords(month, category))
                } catch (_: IOException) {
                    _uiState.update { it.copy(hasFailed = true) }
                }
            }
    }

    private fun append(
        month: YearMonth,
        records: List<DayRecord>,
    ) = _uiState.update {
        if (records.isEmpty() && it.sections.isNotEmpty()) {
            it.copy(isFinished = true, hasFailed = false)
        } else {
            it.copy(
                sections = it.sections + MonthSection(month, records.associateBy(DayRecord::date)),
                hasFailed = false,
            )
        }
    }
}
