package com.welikewatermelon.maebsi.ui.theme

import androidx.compose.ui.unit.dp

object Dimens {
    val Margin = 20.dp
    val CalendarMargin = 14.dp

    /** 아이콘 버튼과 스타일 글자가 놓이는 줄 */
    val ButtonSize = 48.dp
    val FooterMargin = 10.dp

    /** 화면 높이가 이보다 낮으면 여백을 줄인다. */
    val ShortScreenHeight = 700.dp
    const val PHOTO_ASPECT_RATIO = 3f / 4

    /** 이보다 많이 밀어야 날짜가 넘어간다. */
    val SwipeThreshold = 50.dp

    /** 화면 양끝의 이만큼을 누르면 날짜가 넘어간다. */
    const val EDGE_TAP_RATIO = 0.14f
    val CalendarCellHeight = 88.dp
    val WheelHeight = 200.dp
    val WheelRowHeight = 52.dp
    val SheetCorner = 30.dp

    /** 한 화면에 다 보여야 하는 구성이라 글자는 여기까지만 키운다. */
    const val MAX_FONT_SCALE = 1.15f
}
