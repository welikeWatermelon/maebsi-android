package com.welikewatermelon.maebsi.ui.theme

import androidx.compose.ui.graphics.Color

// 값은 디자인팀의 확정 시안에서 왔다. 앱은 밝은 모양으로 고정이라 어두운 색은 없다.
object AppColors {
    val Background = Color.White
    val Text = Color.Black
    val SecondaryText = Color(0xFF5F5F5F)
    val CaptionText = Color(0xFF737373)

    /** 고르지 않은 스타일, 기록이 없는 날, 꺼진 스위치 */
    val Disabled = Color(0xFF949494)
    val ControlBackground = Color(0xFFF2F3F5)
    val Scrim = Color.Black.copy(alpha = 0.4f)
    val Outline = Color.Black.copy(alpha = 0.08f)
    val Sun = Color(0xFFFF9A2E)
    val Cloud = Color(0xFFDDE3EB)
    val RainCloud = Color(0xFFB9C4D2)
    val Rain = Color(0xFF2E62E0)
    val Snow = Color(0xFF8FA0B5)
    val MoonLight = Color(0xFFF1E8D2)
    val MoonShadow = Color(0xFF2B2F37)
    val MoonCrater = Color.Black.copy(alpha = 0.09f)
}

private val HEX_COLOR = Regex("#[0-9A-Fa-f]{6}")
private const val OPAQUE = 0xFF000000

/** 서버가 준 옷 색. 예: #28324A. 읽을 수 없는 값이면 회색. */
fun String.toColor(): Color = if (HEX_COLOR.matches(this)) Color(drop(1).toLong(radix = 16) or OPAQUE) else Color.Gray
