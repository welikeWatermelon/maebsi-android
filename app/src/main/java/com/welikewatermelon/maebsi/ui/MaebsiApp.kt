package com.welikewatermelon.maebsi.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.welikewatermelon.maebsi.AppContainer
import com.welikewatermelon.maebsi.ui.alarm.AlarmSheet
import com.welikewatermelon.maebsi.ui.alarm.AlarmViewModel
import com.welikewatermelon.maebsi.ui.calendar.CalendarScreen
import com.welikewatermelon.maebsi.ui.calendar.CalendarViewModel
import com.welikewatermelon.maebsi.ui.day.DayActions
import com.welikewatermelon.maebsi.ui.day.DayScreen
import com.welikewatermelon.maebsi.ui.day.DayUiState
import com.welikewatermelon.maebsi.ui.day.DayViewModel
import com.welikewatermelon.maebsi.ui.theme.AppColors
import com.welikewatermelon.maebsi.ui.theme.MaebsiTheme
import java.time.LocalDate

/** 메인 화면과 캘린더를 오가고, 알림 창을 띄운다. */
@Composable
fun MaebsiApp(container: AppContainer) {
    val dayViewModel =
        viewModel { DayViewModel(container.recommendationRepository, container.settingsRepository) }
    val dayState by dayViewModel.uiState.collectAsStateWithLifecycle()
    var isCalendarOpen by rememberSaveable { mutableStateOf(false) }
    var isAlarmOpen by rememberSaveable { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_START) { dayViewModel.refresh() }
    MaebsiTheme {
        Surface(Modifier.fillMaxSize(), color = AppColors.Background) {
            if (isCalendarOpen) {
                CalendarRoute(
                    container = container,
                    dayState = dayState,
                    onSelectDate = {
                        dayViewModel.select(it)
                        isCalendarOpen = false
                    },
                    onClose = { isCalendarOpen = false },
                )
            } else {
                DayScreen(
                    state = dayState,
                    actions =
                        DayActions(
                            onMove = dayViewModel::move,
                            onGoToday = { dayViewModel.select(dayState.today) },
                            onSelectCategory = dayViewModel::selectCategory,
                            onRetry = dayViewModel::retry,
                            onOpenAlarm = { isAlarmOpen = true },
                            onOpenCalendar = { isCalendarOpen = true },
                        ),
                    modifier = Modifier.safeDrawingPadding(),
                )
            }
        }
        if (isAlarmOpen) AlarmRoute(container, onDismiss = { isAlarmOpen = false })
    }
}

@Composable
private fun CalendarRoute(
    container: AppContainer,
    dayState: DayUiState,
    onSelectDate: (LocalDate) -> Unit,
    onClose: () -> Unit,
) {
    val (today, _, category) = dayState
    // 스타일이나 오늘이 바뀌면 새로 받는다.
    val viewModel =
        viewModel(key = "calendar-$category-$today") {
            CalendarViewModel(container.recommendationRepository, category, today)
        }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(onBack = onClose)
    CalendarScreen(
        state = state,
        onSelectContent = viewModel::selectContent,
        onLoadNextMonth = viewModel::loadNextMonth,
        onSelectDate = onSelectDate,
        onClose = onClose,
        modifier = Modifier.safeDrawingPadding(),
    )
}

@Composable
private fun AlarmRoute(
    container: AppContainer,
    onDismiss: () -> Unit,
) {
    val viewModel = viewModel { AlarmViewModel(container.settingsRepository) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    state?.let { AlarmSheet(it, viewModel, onDismiss) }
}
