package com.welikewatermelon.maebsi.ui.day

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.welikewatermelon.maebsi.R
import com.welikewatermelon.maebsi.ui.theme.Dimens
import com.welikewatermelon.maebsi.ui.theme.Motion
import com.welikewatermelon.maebsi.ui.theme.rememberIsMotionReduced
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.sin

const val OUTFIT_STAGE_TAG = "outfitStage"

/**
 * 옷을 옆으로 밀어 날짜를 넘기는 자리
 *
 * @param isDropping 스타일을 막 바꿔서 새 옷이 떨어져야 하는지
 */
@Composable
fun OutfitStage(
    state: DayUiState,
    isDropping: Boolean,
    onMove: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier.clipToBounds().testTag(OUTFIT_STAGE_TAG).moveActions(state, onMove),
        contentAlignment = Alignment.Center,
    ) {
        val size = StageSize.of(maxWidth, maxHeight)
        val scroll = rememberStageScroll(state.selectedDate)
        val currentState by rememberUpdatedState(state)
        val currentOnMove by rememberUpdatedState(onMove)
        val scope = rememberCoroutineScope()
        val spacing = with(LocalDensity.current) { size.spacing.toPx() }
        Box(
            Modifier
                .matchParentSize()
                .pointerInput(spacing) { detectSwipe(scroll, scope, spacing, { currentState }, { currentOnMove(it) }) }
                .pointerInput(Unit) { detectEdgeTap { currentOnMove(it) } },
        )
        StageOutfits(state, scroll, size, isDropping)
    }
}

/** 무대가 보고 있는 날. 날짜와 날짜 사이의 자리도 있어서 손가락을 따라 움직일 수 있다. */
private class StageScroll(
    private val origin: LocalDate,
) {
    private val animatable = Animatable(0f)

    fun distanceTo(date: LocalDate): Float = daysTo(date) - animatable.value

    suspend fun drag(
        from: LocalDate,
        days: Float,
    ) = animatable.snapTo(daysTo(from) + days)

    suspend fun settle(date: LocalDate) {
        // 캘린더에서 고르거나 "오늘로"를 눌러 멀리 갈 때는 사이의 빈 날을 지나지 않는다.
        if (abs(distanceTo(date)) > 2) animatable.snapTo(daysTo(date))
        animatable.animateTo(daysTo(date), Motion.Swipe)
    }

    private fun daysTo(date: LocalDate): Float = ChronoUnit.DAYS.between(origin, date).toFloat()
}

@Composable
private fun rememberStageScroll(selectedDate: LocalDate): StageScroll {
    val scroll = remember { StageScroll(origin = selectedDate) }
    LaunchedEffect(selectedDate) { scroll.settle(selectedDate) }
    return scroll
}

private suspend fun PointerInputScope.detectSwipe(
    scroll: StageScroll,
    scope: CoroutineScope,
    spacing: Float,
    getState: () -> DayUiState,
    onMove: (Int) -> Unit,
) {
    var width = 0f

    fun settle() {
        scope.launch { scroll.settle(getState().selectedDate) }
    }
    detectHorizontalDragGestures(
        onDragStart = { width = 0f },
        onDragEnd = {
            val direction = if (width > 0) -1 else 1
            val isFar = abs(width) >= Dimens.SwipeThreshold.toPx()
            if (isFar && getState().canMove(direction)) onMove(direction) else settle()
        },
        onDragCancel = ::settle,
    ) { change, amount ->
        change.consume()
        width += amount
        // 갈 수 없는 쪽으로는 조금만 끌려온다.
        val resistance = if (getState().canMove(if (width > 0) -1 else 1)) 1f else 0.25f
        val days = (-width * resistance / spacing).coerceIn(-1f, 1f)
        scope.launch { scroll.drag(from = getState().selectedDate, days = days) }
    }
}

private suspend fun PointerInputScope.detectEdgeTap(onMove: (Int) -> Unit) =
    detectTapGestures { offset ->
        val edge = size.width * Dimens.EDGE_TAP_RATIO
        if (offset.x < edge) onMove(-1)
        if (offset.x > size.width - edge) onMove(1)
    }

/** 화면을 읽어 주는 기능에서는 밀기 대신 동작 목록에서 고른다. */
@Composable
private fun Modifier.moveActions(
    state: DayUiState,
    onMove: (Int) -> Unit,
): Modifier {
    val labels = mapOf(-1 to stringResource(R.string.previous_day), 1 to stringResource(R.string.next_day))
    return semantics {
        customActions =
            labels.filterKeys(state::canMove).map { (days, label) ->
                CustomAccessibilityAction(label) {
                    onMove(days)
                    true
                }
            }
    }
}

@Composable
private fun StageOutfits(
    state: DayUiState,
    scroll: StageScroll,
    size: StageSize,
    isDropping: Boolean,
) {
    val isMotionReduced = rememberIsMotionReduced()
    val seconds by rememberFloatingSeconds(isRunning = !isMotionReduced)
    val tilt by rememberTilt(isRunning = !isMotionReduced)
    // 고른 날을 맨 나중에 그려서 옆 옷 위에 오게 한다.
    state.stageDates.sortedBy { it == state.selectedDate }.forEach { date ->
        key(date) {
            val day = state.dayAt(date)
            val hasPhoto = (day as? DayState.Loaded)?.recommendation?.image != null
            val isSelected = date == state.selectedDate
            StageOutfit(
                day = day,
                isDropping = isDropping && isSelected,
                modifier =
                    Modifier
                        .size(if (hasPhoto) size.photo.width else size.listWidth, size.photo.height)
                        .graphicsLayer {
                            val pose = StagePose(scroll.distanceTo(date))
                            translationX = pose.position * size.spacing.toPx()
                            scaleX = pose.scale
                            scaleY = pose.scale
                            rotationZ = pose.degrees
                            alpha = if (hasPhoto) pose.alpha else pose.listAlpha
                            // 사진 대신 색과 이름을 보여주는 날은 읽기 쉽게 가만히 둔다.
                            if (hasPhoto) {
                                val focus = pose.focus
                                translationY = sin(seconds * Motion.FLOAT_SPEED) * Motion.FloatHeight.toPx() * focus
                                rotationZ += sin(seconds * Motion.SWAY_SPEED) * Motion.SWAY_DEGREES * focus
                                rotationY = tilt.x * Motion.HORIZONTAL_TILT_DEGREES * focus
                                rotationX = -tilt.y * Motion.VERTICAL_TILT_DEGREES * focus
                            }
                        }.then(if (isSelected) Modifier else Modifier.clearAndSetSemantics {}),
            )
        }
    }
}
