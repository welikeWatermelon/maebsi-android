package com.welikewatermelon.maebsi.ui.day

import com.welikewatermelon.maebsi.model.OutfitCategory
import com.welikewatermelon.maebsi.model.Recommendation
import java.time.LocalDate

sealed interface DayState {
    data object Loading : DayState

    data class Loaded(
        val recommendation: Recommendation,
    ) : DayState

    /** 추천이 없는 날. 오늘이면 아직 준비 중이라는 뜻이다. */
    data object Missing : DayState

    data object Failed : DayState
}

data class DayKey(
    val date: LocalDate,
    val category: OutfitCategory,
)

/** 고른 날과 앞뒤 하루의 추천을 들고 있어서 넘길 때 끊기지 않는다. */
data class DayUiState(
    val today: LocalDate,
    val selectedDate: LocalDate = today,
    val category: OutfitCategory = OutfitCategory.MINIMAL,
    val days: Map<DayKey, DayState> = emptyMap(),
) {
    val isToday: Boolean
        get() = selectedDate == today

    val selectedDay: DayState
        get() = dayAt(selectedDate)

    /** 화면에 올려 두는 날. 이틀 앞뒤까지 두면 넘기는 동안 새 옷이 갑자기 나타나지 않는다. */
    val stageDates: List<LocalDate>
        get() = (-2L..2L).map(selectedDate::plusDays).filter { it <= today }

    fun dayAt(date: LocalDate): DayState = days[DayKey(date, category)] ?: DayState.Loading

    /** 오늘보다 뒤이거나 기록이 없는 날로는 갈 수 없다. */
    fun canMove(days: Int): Boolean {
        val target = selectedDate.plusDays(days.toLong())
        return target <= today && dayAt(target) != DayState.Missing
    }
}
