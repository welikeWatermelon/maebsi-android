package com.welikewatermelon.maebsi.ui.calendar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.welikewatermelon.maebsi.model.Precipitation
import com.welikewatermelon.maebsi.model.Sky
import com.welikewatermelon.maebsi.ui.theme.AppColors

/** 그날 낮 날씨. 맑으면 해, 흐리면 해와 구름, 비나 눈이 오면 구름 아래에 그린다. */
@Composable
fun SunIcon(
    sky: Sky,
    precipitation: Precipitation,
    modifier: Modifier = Modifier,
) {
    val isWet = precipitation != Precipitation.NONE
    Canvas(modifier.size(width = 46.dp, height = 44.dp)) {
        when {
            isWet -> {
                drawHiddenSun()
                drawCloud(isWet = true)
                if (precipitation == Precipitation.RAIN) drawRain() else drawSnow()
            }

            sky != Sky.CLEAR -> {
                drawHiddenSun()
                drawCloud(isWet = false)
            }

            else -> {
                drawCircle(AppColors.Sun, radius = 14.dp.toPx(), center = at(23f, 21f))
            }
        }
    }
}

private fun DrawScope.at(
    x: Float,
    y: Float,
) = Offset(x.dp.toPx(), y.dp.toPx())

/** 구름 뒤의 작은 해 */
private fun DrawScope.drawHiddenSun() = drawCircle(AppColors.Sun, radius = 9.dp.toPx(), center = at(31f, 15f))

private fun DrawScope.drawCloud(isWet: Boolean) {
    val color = if (isWet) AppColors.RainCloud else AppColors.Cloud
    drawCircle(color, radius = 8.dp.toPx(), center = at(16f, 25f))
    drawCircle(color, radius = 10.dp.toPx(), center = at(26f, 21f))
    drawCircle(color, radius = 7.dp.toPx(), center = at(35f, 26f))
    drawRoundRect(color, at(12f, 25f), Size(27.dp.toPx(), 8.dp.toPx()), CornerRadius(4.dp.toPx()))
}

private fun DrawScope.drawRain() =
    listOf(18f, 26f, 34f).forEach { x ->
        drawLine(AppColors.Rain, at(x, 36.5f), at(x - 1.5f, 40.5f), 2.4.dp.toPx(), StrokeCap.Round)
    }

private fun DrawScope.drawSnow() =
    listOf(at(17f, 38.5f), at(25f, 40.5f), at(33f, 38.5f)).forEach {
        drawCircle(AppColors.Snow, radius = 2.dp.toPx(), center = it)
    }
