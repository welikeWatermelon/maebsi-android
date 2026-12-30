package com.welikewatermelon.maebsi.ui.day

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.welikewatermelon.maebsi.ui.theme.Dimens
import kotlin.math.abs

/**
 * 옷 한 벌이 놓이는 모양. 가운데에서 멀수록 작고 흐리다.
 *
 * @property position 가운데에서 떨어진 정도. 0은 고른 날, -1은 전날, 1은 다음 날.
 */
data class StagePose(
    val position: Float,
) {
    private val distance = abs(position).coerceAtMost(1f)

    val scale: Float
        get() = 1 - 0.3f * distance

    val alpha: Float
        get() = (1 - 0.58f * distance - (abs(position) - 1).coerceAtLeast(0f)).coerceAtLeast(0f)

    /** 글자는 옆에 걸쳐 보이면 지저분해서 가운데를 벗어나면 바로 사라진다. */
    val listAlpha: Float
        get() = (1 - 2 * distance).coerceAtLeast(0f)

    val degrees: Float
        get() = 5 * position

    /** 가운데에 있을수록 1에 가깝다. 떠다니고 기우는 세기에 쓴다. */
    val focus: Float
        get() = 1 - distance
}

/**
 * 화면 크기에 맞춘 옷 사진 크기와 옆 옷까지의 거리
 *
 * @property listWidth 사진이 없는 날 색과 이름 목록의 너비
 */
data class StageSize(
    val photo: DpSize,
    val spacing: Dp,
    val listWidth: Dp,
) {
    companion object {
        fun of(
            width: Dp,
            height: Dp,
        ): StageSize {
            val photoHeight =
                min(height - 16.dp, (width - 42.dp) / Dimens.PHOTO_ASPECT_RATIO).coerceAtLeast(0.dp)
            val photoWidth = photoHeight * Dimens.PHOTO_ASPECT_RATIO
            return StageSize(
                photo = DpSize(photoWidth, photoHeight),
                // 시안의 두 크기(사진 348에 250, 276에 222)를 지나는 값
                spacing = 115.dp + photoWidth * 0.389f,
                listWidth = (width - Dimens.Margin * 2).coerceAtLeast(0.dp),
            )
        }
    }
}
