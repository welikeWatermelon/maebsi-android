package com.welikewatermelon.maebsi.ui.calendar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.welikewatermelon.maebsi.model.MoonPhase
import com.welikewatermelon.maebsi.ui.theme.AppColors
import kotlin.math.abs

/** 달 얼룩의 자리(가운데 기준)와 반지름 */
private val CRATERS = listOf(Triple(-6, -6, 4f), Triple(5, 3, 5.5f), Triple(-5, 9, 2.6f), Triple(8, -9, 2.4f))

@Composable
fun MoonIcon(
    phase: MoonPhase,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(38.dp)) {
        drawCircle(AppColors.MoonShadow)
        scale(scaleX = if (phase.isWaning) -1f else 1f, scaleY = 1f) {
            drawPath(litSide(size.width / 2, phase.terminator.toFloat()), AppColors.MoonLight)
        }
        CRATERS.forEach { (x, y, radius) ->
            drawCircle(AppColors.MoonCrater, radius.dp.toPx(), center + Offset(x.dp.toPx(), y.dp.toPx()))
        }
    }
}

/** 오른쪽 가장자리를 따라 내려갔다가 밝은 쪽 경계를 따라 올라온다. */
private fun litSide(
    radius: Float,
    terminator: Float,
): Path {
    val boundaryWidth = radius * abs(terminator)
    val boundary = Rect(radius - boundaryWidth, 0f, radius + boundaryWidth, radius * 2)
    return Path().apply {
        arcTo(
            Rect(0f, 0f, radius * 2, radius * 2),
            startAngleDegrees = -90f,
            sweepAngleDegrees = 180f,
            forceMoveTo = true,
        )
        // 초승달이면 경계가 오른쪽으로, 보름에 가까우면 왼쪽으로 볼록하다.
        arcTo(
            boundary,
            startAngleDegrees = 90f,
            sweepAngleDegrees =
                if (terminator >
                    0
                ) {
                    -180f
                } else {
                    180f
                },
            forceMoveTo = false,
        )
        close()
    }
}
