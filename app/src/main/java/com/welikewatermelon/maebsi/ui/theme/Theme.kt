package com.welikewatermelon.maebsi.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private val ColorScheme =
    lightColorScheme(
        primary = AppColors.Text,
        onPrimary = AppColors.Background,
        background = AppColors.Background,
        onBackground = AppColors.Text,
        surface = AppColors.Background,
        onSurface = AppColors.Text,
    )

@Composable
fun MaebsiTheme(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val fontScale = density.fontScale.coerceAtMost(Dimens.MAX_FONT_SCALE)
    MaterialTheme(colorScheme = ColorScheme) {
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, fontScale),
            LocalContentColor provides AppColors.Text,
            LocalTextStyle provides AppTypography.Body,
            content = content,
        )
    }
}
