package com.welikewatermelon.maebsi.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.welikewatermelon.maebsi.ui.theme.AppColors
import com.welikewatermelon.maebsi.ui.theme.toColor

/** 옷 사진이 없는 날 보여주는 옷 색. 흰 옷도 보이게 테두리를 두른다. */
@Composable
fun OutfitColorDot(
    color: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .size(size)
            .background(color.toColor(), CircleShape)
            .border(1.dp, AppColors.Outline, CircleShape),
    )
}
