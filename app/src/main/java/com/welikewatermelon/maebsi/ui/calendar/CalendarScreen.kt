package com.welikewatermelon.maebsi.ui.calendar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.welikewatermelon.maebsi.R
import com.welikewatermelon.maebsi.model.WEEKDAY_NAMES
import com.welikewatermelon.maebsi.model.weekdayIndex
import com.welikewatermelon.maebsi.ui.component.AppIconButton
import com.welikewatermelon.maebsi.ui.component.StatusMessage
import com.welikewatermelon.maebsi.ui.theme.AppColors
import com.welikewatermelon.maebsi.ui.theme.AppTypography
import com.welikewatermelon.maebsi.ui.theme.Dimens
import com.welikewatermelon.maebsi.ui.theme.Motion
import java.time.LocalDate
import java.time.YearMonth

/** 지난 옷차림. 날짜마다 옷, 해, 달 중 하나를 보여준다. */
@Composable
fun CalendarScreen(
    state: CalendarUiState,
    onSelectContent: (CalendarContent) -> Unit,
    onLoadNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        Column(Modifier.padding(top = 6.dp)) {
            CalendarHeader(state.content, onClose)
            WeekdayRow()
            if (state.sections.isEmpty() && state.hasFailed) {
                StatusMessage(
                    stringResource(R.string.calendar_failed_title),
                    stringResource(R.string.failed_detail),
                    Modifier.weight(1f),
                    onRetry = onLoadNextMonth,
                )
            } else {
                Months(state, onLoadNextMonth, onSelectDate)
            }
        }
        ContentPicker(
            selected = state.content,
            onSelect = onSelectContent,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
        )
    }
}

@Composable
private fun CalendarHeader(
    content: CalendarContent,
    onClose: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(start = Dimens.Margin, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.calendar_title, content.label),
            modifier = Modifier.semantics { heading() },
            style = AppTypography.CalendarTitle,
        )
        Spacer(Modifier.weight(1f))
        AppIconButton(R.drawable.ic_close, stringResource(R.string.close_calendar), onClose)
    }
}

@Composable
private fun WeekdayRow() {
    Row(
        Modifier
            .padding(horizontal = Dimens.CalendarMargin, vertical = 6.dp)
            // 날짜마다 요일까지 읽어 주므로 여기서는 읽지 않는다.
            .clearAndSetSemantics {},
    ) {
        WEEKDAY_NAMES.forEach {
            Text(
                it,
                modifier = Modifier.weight(1f),
                style = AppTypography.DayNumber,
                color = AppColors.CaptionText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Months(
    state: CalendarUiState,
    onLoadNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
) {
    if (state.sections.isEmpty()) {
        LaunchedEffect(Unit) { onLoadNextMonth() }
        return
    }
    // 마지막 줄이 아래 버튼에 가리지 않게 한다.
    val padding = PaddingValues(start = Dimens.CalendarMargin, end = Dimens.CalendarMargin, bottom = 84.dp)
    LazyColumn(contentPadding = padding) {
        state.sections.forEach { monthItems(it, state, onSelectDate) }
        if (!state.isFinished) {
            // 이 자리가 보이면 지난달을 이어서 받는다.
            item(key = "next") {
                LaunchedEffect(state.sections.size) { onLoadNextMonth() }
                Spacer(Modifier.height(1.dp))
            }
        }
    }
}

private fun LazyListScope.monthItems(
    section: MonthSection,
    state: CalendarUiState,
    onSelectDate: (LocalDate) -> Unit,
) {
    item(key = section.month.toString()) { MonthTitle(section.month, thisYear = state.today.year) }
    itemsIndexed(section.month.weeks(), key = { index, _ -> "${section.month}-$index" }) { row, week ->
        Row(Modifier.padding(bottom = 8.dp)) {
            week.forEachIndexed { column, date ->
                Box(Modifier.weight(1f)) {
                    if (date != null) {
                        DayCell(
                            date = date,
                            record = section.records[date],
                            isToday = date == state.today,
                            content = state.content,
                            popDelayMillis =
                                row * Motion.POP_ROW_DELAY_MILLIS + column * Motion.POP_COLUMN_DELAY_MILLIS,
                            onClick = { onSelectDate(date) },
                        )
                    }
                }
            }
        }
    }
    item(key = "${section.month}-end") { Spacer(Modifier.height(14.dp)) }
}

@Composable
private fun MonthTitle(
    month: YearMonth,
    thisYear: Int,
) {
    Text(
        if (month.year == thisYear) {
            stringResource(R.string.month_title, month.monthValue)
        } else {
            stringResource(R.string.year_month_title, month.year, month.monthValue)
        },
        modifier = Modifier.padding(start = 6.dp, top = 8.dp, bottom = 8.dp).semantics { heading() },
        style = AppTypography.Section,
    )
}

/** 일요일부터 시작하는 주로 나눈다. 이 달이 아닌 칸은 null. */
fun YearMonth.weeks(): List<List<LocalDate?>> {
    val blanks = List<LocalDate?>(atDay(1).weekdayIndex) { null }
    val dates = (1..lengthOfMonth()).map(::atDay)
    val daysInWeek = WEEKDAY_NAMES.size
    return (blanks + dates).chunked(daysInWeek).map { week -> List(daysInWeek) { week.getOrNull(it) } }
}
