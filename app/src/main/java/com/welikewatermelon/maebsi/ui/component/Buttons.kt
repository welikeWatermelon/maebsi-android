package com.welikewatermelon.maebsi.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.welikewatermelon.maebsi.ui.theme.AppTypography
import com.welikewatermelon.maebsi.ui.theme.Dimens

@Composable
fun AppIconButton(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier.size(Dimens.ButtonSize)) {
        Icon(painterResource(icon), contentDescription = description)
    }
}

/** 검은 바탕의 알약 모양 버튼 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 54.dp),
        contentPadding = PaddingValues(horizontal = 30.dp),
    ) {
        Text(text, style = AppTypography.Button)
    }
}
