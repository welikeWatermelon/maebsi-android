package com.welikewatermelon.maebsi.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.welikewatermelon.maebsi.R
import com.welikewatermelon.maebsi.ui.theme.AppColors
import com.welikewatermelon.maebsi.ui.theme.AppTypography
import com.welikewatermelon.maebsi.ui.theme.Dimens

/** 보여줄 옷이 없을 때 그 자리에 놓는 안내 */
@Composable
fun StatusMessage(
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = Dimens.Margin),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
    ) {
        Text(title, style = AppTypography.MessageTitle)
        Text(detail, style = AppTypography.MessageDetail, color = AppColors.SecondaryText)
        if (onRetry != null) {
            PrimaryButton(stringResource(R.string.retry), onRetry, Modifier.padding(top = 16.dp))
        }
    }
}
