package com.welikewatermelon.maebsi.ui.day

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.welikewatermelon.maebsi.R
import com.welikewatermelon.maebsi.model.OutfitImage
import com.welikewatermelon.maebsi.model.OutfitItem
import com.welikewatermelon.maebsi.model.Recommendation
import com.welikewatermelon.maebsi.model.itemNames
import com.welikewatermelon.maebsi.model.spokenName
import com.welikewatermelon.maebsi.ui.component.OutfitColorDot
import com.welikewatermelon.maebsi.ui.theme.AppTypography
import com.welikewatermelon.maebsi.ui.theme.Motion
import com.welikewatermelon.maebsi.ui.theme.rememberIsMotionReduced

@Composable
fun StageOutfit(
    day: DayState,
    isDropping: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        val recommendation = (day as? DayState.Loaded)?.recommendation ?: return@Box
        val image = recommendation.image
        if (image == null) {
            OutfitColorList(recommendation.outfit.items, Modifier.dropIn(isDropping, isReady = true))
        } else {
            OutfitPhoto(image, recommendation.description(), isDropping)
        }
    }
}

@Composable
private fun Recommendation.description(): String =
    stringResource(R.string.outfit_description, date.spokenName, itemNames)

@Composable
private fun OutfitPhoto(
    image: OutfitImage,
    description: String,
    isDropping: Boolean,
) {
    // 스타일을 바꾸면 새 사진이 처음부터 다시 떨어지게 주소마다 따로 기억한다.
    var isReady by remember(image.url) { mutableStateOf(false) }
    AsyncImage(
        model = image.url,
        contentDescription = description,
        modifier = Modifier.fillMaxSize().dropIn(isDropping, isReady),
        onSuccess = { isReady = true },
    )
}

/** 사진이 없는 날. 옷마다 색 동그라미와 이름을 보여준다. */
@Composable
private fun OutfitColorList(
    items: List<OutfitItem>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(26.dp, Alignment.CenterVertically),
    ) {
        items.forEach { item ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutfitColorDot(item.color, size = 52.dp)
                Text(
                    item.name,
                    style = AppTypography.ColorItem,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** 새 옷이 위에서 기울어 떨어진다. [isReady]가 될 때까지는 위에서 기다린다. */
@Composable
private fun Modifier.dropIn(
    isDropping: Boolean,
    isReady: Boolean,
): Modifier {
    val isMotionReduced = rememberIsMotionReduced()
    val progress = remember(isReady) { Animatable(if (isReady && !isDropping) 1f else 0f) }
    LaunchedEffect(progress) {
        if (isReady) progress.animateTo(1f, Motion.Drop)
    }
    return graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        if (isDropping && !isMotionReduced) {
            translationY = (progress.value - 1) * Motion.DropHeight.toPx()
            rotationZ = (progress.value - 1) * Motion.DROP_DEGREES
        }
    }
}
