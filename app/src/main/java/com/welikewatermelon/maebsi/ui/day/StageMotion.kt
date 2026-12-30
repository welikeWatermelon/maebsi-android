package com.welikewatermelon.maebsi.ui.day

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.getSystemService
import androidx.lifecycle.compose.LifecycleResumeEffect

/** 떠다니는 움직임에 쓰는 시계. 초 단위로 흐른다. */
@Composable
fun rememberFloatingSeconds(isRunning: Boolean): State<Float> =
    produceState(initialValue = 0f, isRunning) {
        var start = -1L
        while (isRunning) {
            withInfiniteAnimationFrameMillis { millis ->
                if (start < 0) start = millis
                value = (millis - start) / 1000f
            }
        }
    }

/** 폰이 기운 정도. 똑바로 들고 있으면 0, 한쪽 끝까지 기울이면 -1이나 1. */
@Composable
fun rememberTilt(isRunning: Boolean): State<Offset> {
    val context = LocalContext.current
    val tilt = remember { mutableStateOf(Offset.Zero) }
    LifecycleResumeEffect(context, isRunning) {
        val listener = TiltListener { tilt.value = lerpTilt(from = tilt.value, to = it) }
        if (isRunning) listener.start(context)
        onPauseOrDispose { listener.stop(context) }
    }
    return tilt
}

private class TiltListener(
    private val onTilt: (Offset) -> Unit,
) : SensorEventListener {
    fun start(context: Context) {
        val manager = context.getSystemService<SensorManager>() ?: return
        // 기울기 센서가 없는 폰에서는 옷이 기울지 않을 뿐이다.
        val sensor = manager.getDefaultSensor(Sensor.TYPE_GRAVITY) ?: return
        manager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
    }

    fun stop(context: Context) {
        context.getSystemService<SensorManager>()?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val (x, y) = event.values
        // 사람은 보통 폰을 45도쯤 세워 든다. 그 자세를 0으로 친다.
        val horizontal = -x / SensorManager.GRAVITY_EARTH
        val vertical = UPRIGHT_GRAVITY - y / SensorManager.GRAVITY_EARTH
        onTilt(Offset(horizontal.coerceIn(-1f, 1f), vertical.coerceIn(-1f, 1f)))
    }

    override fun onAccuracyChanged(
        sensor: Sensor,
        accuracy: Int,
    ) = Unit
}

private const val UPRIGHT_GRAVITY = 0.7f
private const val TILT_SMOOTHING = 0.1f

/** 손떨림이 그대로 보이지 않게 천천히 따라간다. */
private fun lerpTilt(
    from: Offset,
    to: Offset,
): Offset = from + (to - from) * TILT_SMOOTHING
