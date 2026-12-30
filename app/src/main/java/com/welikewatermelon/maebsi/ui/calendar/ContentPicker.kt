package com.welikewatermelon.maebsi.ui.calendar

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.welikewatermelon.maebsi.ui.theme.AppColors
import com.welikewatermelon.maebsi.ui.theme.AppTypography
import com.welikewatermelon.maebsi.ui.theme.Motion

private val Width = 240.dp
private val Height = 52.dp
private val Inset = 4.dp
private val ThumbWidth = (Width - Inset * 2) / CalendarContent.entries.size

/** 옷, 해, 달 중 하나를 고르는 알약 모양 버튼. 흰 바탕이 고른 쪽으로 옮겨 간다. */
@Composable
fun ContentPicker(
    selected: CalendarContent,
    onSelect: (CalendarContent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbX by animateDpAsState(
        targetValue = ThumbWidth * selected.ordinal,
        animationSpec = tween(Motion.PICKER_MILLIS, easing = Motion.PickerEasing),
    )
    Box(modifier.size(Width, Height).background(AppColors.ControlBackground, CircleShape).padding(Inset)) {
        Box(
            Modifier
                .offset { IntOffset(thumbX.roundToPx(), 0) }
                .size(ThumbWidth, Height - Inset * 2)
                .shadow(2.dp, CircleShape)
                .background(AppColors.Background, CircleShape),
        )
        Row(Modifier.selectableGroup()) {
            CalendarContent.entries.forEach { content ->
                val isSelected = content == selected
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = isSelected,
                                // 흰 바탕이 옮겨 가는 것으로 충분해서 물결은 넣지 않는다.
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.RadioButton,
                                onClick = { onSelect(content) },
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        content.label,
                        style = AppTypography.Button,
                        color = if (isSelected) AppColors.Text else AppColors.SecondaryText,
                    )
                }
            }
        }
    }
}
