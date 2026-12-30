package com.welikewatermelon.maebsi.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

object Motion {
    val Swipe = spring<Float>(stiffness = 300f)

    /** 스타일을 바꾸면 새 옷이 위에서 떨어진다. */
    val Drop = tween<Float>(durationMillis = 600, easing = CubicBezierEasing(0.2f, 1.15f, 0.3f, 1.02f))
    val DropHeight = 120.dp
    const val DROP_DEGREES = 7f

    /** 가운데 옷이 떠다니는 폭과 빠르기 */
    val FloatHeight = 5.dp
    const val FLOAT_SPEED = 1.4f
    const val SWAY_DEGREES = 0.7f
    const val SWAY_SPEED = 0.9f

    /** 폰을 끝까지 기울였을 때 옷이 도는 각도 */
    const val HORIZONTAL_TILT_DEGREES = 10f
    const val VERTICAL_TILT_DEGREES = 7f

    /** 캘린더 칸이 차례로 튀어나온다. */
    const val POP_START_SCALE = 0.2f
    const val POP_COLUMN_DELAY_MILLIS = 14
    const val POP_ROW_DELAY_MILLIS = 34
    private val PopEasing = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.25f)

    fun pop(delayMillis: Int) = tween<Float>(durationMillis = 400, delayMillis = delayMillis, easing = PopEasing)

    val PickerEasing = CubicBezierEasing(0.3f, 1.3f, 0.5f, 1f)
    const val PICKER_MILLIS = 320
}

/** 폰 설정에서 애니메이션을 껐는지. 켜 두면 옷이 떠다니거나 떨어지지 않는다. */
@Composable
fun rememberIsMotionReduced(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}
