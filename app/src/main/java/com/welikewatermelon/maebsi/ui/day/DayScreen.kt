package com.welikewatermelon.maebsi.ui.day

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.welikewatermelon.maebsi.R
import com.welikewatermelon.maebsi.model.OutfitCategory
import com.welikewatermelon.maebsi.model.itemNames
import com.welikewatermelon.maebsi.model.shortName
import com.welikewatermelon.maebsi.model.sourceLine
import com.welikewatermelon.maebsi.model.weatherLine
import com.welikewatermelon.maebsi.ui.component.AppIconButton
import com.welikewatermelon.maebsi.ui.component.StatusMessage
import com.welikewatermelon.maebsi.ui.theme.AppColors
import com.welikewatermelon.maebsi.ui.theme.AppTypography
import com.welikewatermelon.maebsi.ui.theme.Dimens

/** 메인 화면. 옷 한 벌을 크게 보여주고, 옆으로 밀어 날짜를 넘긴다. */
@Composable
fun DayScreen(
    state: DayUiState,
    actions: DayActions,
    modifier: Modifier = Modifier,
) {
    var isDropping by remember { mutableStateOf(false) }
    val main = @Composable { mainModifier: Modifier ->
        DayMain(
            state = state,
            isDropping = isDropping,
            onMove = {
                isDropping = false
                actions.onMove(it)
            },
            onRetry = actions.onRetry,
            modifier = mainModifier,
        )
    }
    val footer = @Composable {
        DayFooter(
            category = state.category,
            onSelectCategory = {
                isDropping = true
                actions.onSelectCategory(it)
            },
            onOpenAlarm = actions.onOpenAlarm,
            onOpenCalendar = actions.onOpenCalendar,
        )
        SourceLine(state.selectedDay)
    }
    BoxWithConstraints(modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            WideDayLayout(state, actions.onGoToday, main, footer)
        } else {
            TallDayLayout(state, actions.onGoToday, isShort = maxHeight < Dimens.ShortScreenHeight, main, footer)
        }
    }
}

@Composable
private fun TallDayLayout(
    state: DayUiState,
    onGoToday: () -> Unit,
    isShort: Boolean,
    main: @Composable (Modifier) -> Unit,
    footer: @Composable () -> Unit,
) {
    Column(Modifier.padding(top = if (isShort) 6.dp else 10.dp)) {
        DayHeader(state, onGoToday)
        main(Modifier.weight(1f).padding(top = if (isShort) 4.dp else 16.dp))
        DayDescription(
            state,
            Modifier.padding(top = if (isShort) 6.dp else 14.dp, bottom = if (isShort) 20.dp else 48.dp),
        )
        footer()
    }
}

/** 폰을 가로로 돌렸을 때. 옷은 왼쪽, 글은 오른쪽에 둔다. */
@Composable
private fun WideDayLayout(
    state: DayUiState,
    onGoToday: () -> Unit,
    main: @Composable (Modifier) -> Unit,
    footer: @Composable () -> Unit,
) {
    Row {
        main(Modifier.weight(1f).fillMaxHeight())
        Column(Modifier.weight(1f).padding(top = 10.dp)) {
            DayHeader(state, onGoToday)
            DayDescription(state, Modifier.weight(1f).padding(top = 14.dp))
            footer()
        }
    }
}

/** 메인 화면에서 할 수 있는 일 */
class DayActions(
    val onMove: (Int) -> Unit,
    val onGoToday: () -> Unit,
    val onSelectCategory: (OutfitCategory) -> Unit,
    val onRetry: () -> Unit,
    val onOpenAlarm: () -> Unit,
    val onOpenCalendar: () -> Unit,
)

@Composable
private fun DayHeader(
    state: DayUiState,
    onGoToday: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(start = Dimens.Margin, end = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (state.isToday) stringResource(R.string.today) else state.selectedDate.shortName,
            modifier = Modifier.semantics { heading() },
            style = AppTypography.Date,
        )
        if (!state.isToday) {
            Text(
                stringResource(R.string.go_today),
                modifier =
                    Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(role = Role.Button, onClick = onGoToday)
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                style = AppTypography.Link,
                textDecoration = TextDecoration.Underline,
            )
        }
    }
}

/** 옷이 놓이는 자리. 보여줄 옷이 없으면 까닭을 알려준다. */
@Composable
private fun DayMain(
    state: DayUiState,
    isDropping: Boolean,
    onMove: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state.selectedDay) {
        DayState.Loading, is DayState.Loaded -> {
            OutfitStage(state, isDropping, onMove, modifier.fillMaxWidth())
        }

        DayState.Missing -> {
            if (state.isToday) {
                StatusMessage(
                    stringResource(R.string.preparing_title),
                    stringResource(R.string.preparing_detail),
                    modifier,
                )
            } else {
                StatusMessage(stringResource(R.string.missing_title), stringResource(R.string.missing_detail), modifier)
            }
        }

        DayState.Failed -> {
            StatusMessage(
                stringResource(R.string.failed_title),
                stringResource(R.string.failed_detail),
                modifier,
                onRetry = onRetry,
            )
        }
    }
}

/** 옷 이름과 기온 */
@Composable
private fun DayDescription(
    state: DayUiState,
    modifier: Modifier = Modifier,
) {
    val recommendation = (state.selectedDay as? DayState.Loaded)?.recommendation
    val itemText =
        when {
            recommendation == null -> ""
            recommendation.image != null -> recommendation.itemNames
            state.isToday -> stringResource(R.string.no_photo_today)
            else -> stringResource(R.string.no_photo_past)
        }
    Column(modifier.padding(horizontal = Dimens.Margin), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            itemText,
            style = AppTypography.ItemNames,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(recommendation?.weatherLine.orEmpty(), color = AppColors.SecondaryText)
    }
}

@Composable
private fun DayFooter(
    category: OutfitCategory,
    onSelectCategory: (OutfitCategory) -> Unit,
    onOpenAlarm: () -> Unit,
    onOpenCalendar: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = Dimens.FooterMargin)) {
        Row(Modifier.selectableGroup()) {
            OutfitCategory.entries.forEach {
                CategoryButton(it, isSelected = it == category, onClick = { onSelectCategory(it) })
            }
        }
        Spacer(Modifier.weight(1f))
        AppIconButton(R.drawable.ic_bell, stringResource(R.string.open_alarm), onOpenAlarm)
        AppIconButton(R.drawable.ic_calendar, stringResource(R.string.open_calendar), onOpenCalendar)
    }
}

@Composable
private fun CategoryButton(
    category: OutfitCategory,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .height(Dimens.ButtonSize)
                .clip(MaterialTheme.shapes.medium)
                .selectable(isSelected, role = Role.RadioButton, onClick = onClick)
                .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            category.label,
            style = AppTypography.Section,
            color = if (isSelected) AppColors.Text else AppColors.Disabled,
        )
    }
}

@Composable
private fun SourceLine(day: DayState) {
    Text(
        (day as? DayState.Loaded)?.recommendation?.sourceLine ?: stringResource(R.string.source_default),
        modifier = Modifier.padding(start = Dimens.Margin, top = 8.dp, bottom = 12.dp),
        style = AppTypography.Caption,
        color = AppColors.CaptionText,
    )
}
