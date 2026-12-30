package com.welikewatermelon.maebsi.ui.calendar

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.welikewatermelon.maebsi.R
import com.welikewatermelon.maebsi.model.DayRecord
import com.welikewatermelon.maebsi.model.MoonPhase
import com.welikewatermelon.maebsi.model.spokenName
import com.welikewatermelon.maebsi.model.toTemperatureText
import com.welikewatermelon.maebsi.ui.component.OutfitColorDot
import com.welikewatermelon.maebsi.ui.theme.AppColors
import com.welikewatermelon.maebsi.ui.theme.AppTypography
import com.welikewatermelon.maebsi.ui.theme.Dimens
import com.welikewatermelon.maebsi.ui.theme.Motion
import java.time.LocalDate

/** @param record 기록이 없는 날은 null. 누를 수 없다. */
@Composable
fun DayCell(
    date: LocalDate,
    record: DayRecord?,
    isToday: Boolean,
    content: CalendarContent,
    popDelayMillis: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = dayDescription(date, record, content)
    Box(
        modifier
            .clip(
                MaterialTheme.shapes.medium,
            ).clickable(enabled = record != null, role = Role.Button, onClick = onClick),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(Dimens.CalendarCellHeight)
                    .clearAndSetSemantics { contentDescription = description },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DayNumber(date.dayOfMonth, isToday, hasRecord = record != null)
            if (record != null) {
                // 보여줄 것을 바꾸면 다시 튀어나오게 한다.
                key(content) {
                    Column(Modifier.popIn(popDelayMillis), horizontalAlignment = Alignment.CenterHorizontally) {
                        when (content) {
                            CalendarContent.OUTFIT -> OutfitContent(record)
                            CalendarContent.SUN -> SunContent(record)
                            CalendarContent.MOON -> MoonContent(MoonPhase.on(date))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun dayDescription(
    date: LocalDate,
    record: DayRecord?,
    content: CalendarContent,
): String =
    when {
        record == null -> {
            stringResource(R.string.day_without_record, date.spokenName)
        }

        content == CalendarContent.SUN -> {
            stringResource(
                R.string.day_with_weather,
                date.spokenName,
                record.temperature.toTemperatureText(),
                record.weatherName,
            )
        }

        else -> {
            date.spokenName
        }
    }

@Composable
private fun DayNumber(
    day: Int,
    isToday: Boolean,
    hasRecord: Boolean,
) {
    val color =
        when {
            isToday -> AppColors.Background
            hasRecord -> AppColors.Text
            else -> AppColors.Disabled
        }
    Box(
        modifier =
            Modifier
                .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                .background(if (isToday) AppColors.Text else Color.Transparent, CircleShape)
                .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            day.toString(),
            style = if (isToday) AppTypography.TodayNumber else AppTypography.DayNumber,
            color = color,
        )
    }
}

@Composable
private fun OutfitContent(record: DayRecord) {
    if (record.thumbnailUrl != null) {
        AsyncImage(
            model = record.thumbnailUrl,
            contentDescription = null,
            modifier = Modifier.padding(top = 2.dp).size(width = 48.dp, height = 64.dp),
        )
    } else {
        Column(Modifier.padding(top = 5.dp), verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
            record.colors.forEach { OutfitColorDot(it, size = 10.dp) }
        }
    }
}

@Composable
private fun SunContent(record: DayRecord) {
    SunIcon(record.sky, record.precipitation, Modifier.padding(top = 5.dp))
    Text(record.temperature.toTemperatureText(), style = AppTypography.Caption)
}

@Composable
private fun MoonContent(phase: MoonPhase) {
    MoonIcon(phase, Modifier.padding(top = 6.dp))
    if (phase.isFull) Text(stringResource(R.string.full_moon), style = AppTypography.Caption)
}

@Composable
private fun Modifier.popIn(delayMillis: Int): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, Motion.pop(delayMillis)) }
    return graphicsLayer {
        val scale = Motion.POP_START_SCALE + (1 - Motion.POP_START_SCALE) * progress.value
        scaleX = scale
        scaleY = scale
        alpha = progress.value.coerceIn(0f, 1f)
    }
}
