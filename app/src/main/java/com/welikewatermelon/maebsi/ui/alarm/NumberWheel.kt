package com.welikewatermelon.maebsi.ui.alarm

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.welikewatermelon.maebsi.ui.theme.AppTypography
import com.welikewatermelon.maebsi.ui.theme.Dimens
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val Fade =
    Brush.verticalGradient(0f to Color.Transparent, 0.36f to Color.Black, 0.64f to Color.Black, 1f to Color.Transparent)

/**
 * 위아래로 굴려서 고르는 숫자
 *
 * @param initial 처음에 가운데 놓이는 숫자. 그 뒤로는 굴린 자리가 기준이다.
 */
@Composable
fun NumberWheel(
    label: String,
    numbers: List<Int>,
    initial: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    digits: Int = 1,
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = numbers.indexOf(initial).coerceAtLeast(0))
    val haptic = LocalHapticFeedback.current
    val currentOnSelect by rememberUpdatedState(onSelect)
    LaunchedEffect(listState) {
        snapshotFlow { listState.centeredIndex() }.drop(1).collect {
            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            currentOnSelect(numbers[it])
        }
    }
    LazyColumn(
        modifier =
            modifier
                .width(64.dp)
                .height(Dimens.WheelHeight)
                .fadeEdges()
                .wheelSemantics(label, numbers, digits, listState),
        state = listState,
        contentPadding = PaddingValues(vertical = (Dimens.WheelHeight - Dimens.WheelRowHeight) / 2),
        flingBehavior = rememberSnapFlingBehavior(listState),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(numbers) {
            Box(Modifier.height(Dimens.WheelRowHeight), contentAlignment = Alignment.Center) {
                Text(it.toText(digits), style = AppTypography.WheelNumber)
            }
        }
    }
}

/** 첫 줄이 절반 넘게 지나갔으면 다음 줄이 가운데에 더 가깝다. */
private fun LazyListState.centeredIndex(): Int {
    val rowHeight = layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: return firstVisibleItemIndex
    val isPastHalf = firstVisibleItemScrollOffset > rowHeight / 2
    return (firstVisibleItemIndex + if (isPastHalf) 1 else 0).coerceAtMost(layoutInfo.totalItemsCount - 1)
}

private fun Modifier.fadeEdges(): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithContent {
            drawContent()
            drawRect(Fade, blendMode = BlendMode.DstIn)
        }

/** 화면을 읽어 주는 기능에서는 볼륨처럼 올리고 내리는 조절기로 읽힌다. */
@Composable
private fun Modifier.wheelSemantics(
    label: String,
    numbers: List<Int>,
    digits: Int,
    listState: LazyListState,
): Modifier {
    val scope = rememberCoroutineScope()
    val lastIndex = numbers.lastIndex
    return clearAndSetSemantics {
        val index = listState.centeredIndex()
        contentDescription = label
        stateDescription = numbers[index].toText(digits)
        progressBarRangeInfo =
            ProgressBarRangeInfo(index.toFloat(), 0f..lastIndex.toFloat(), steps = lastIndex - 1)
        setProgress { target ->
            scope.launch { listState.animateScrollToItem(target.roundToInt().coerceIn(0, lastIndex)) }
            true
        }
    }
}

private fun Int.toText(digits: Int): String = toString().padStart(digits, '0')
