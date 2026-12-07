package com.yugentech.ryori.ui.config.appearanceScreen.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.yugentech.ryori.theme.SLOW_FADE_MS

const val SELECTION_FADE_MS = 280

@Composable
fun rememberSelectionBorderStroke(
    isSelected: Boolean,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedColor: Color = MaterialTheme.colorScheme.outlineVariant,
    selectedWidth: Dp = 2.5.dp,
    unselectedWidth: Dp = 1.dp
): BorderStroke {
    val restingColor = if (unselectedWidth == 0.dp) selectedColor.copy(alpha = 0f) else unselectedColor
    val fade by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(SELECTION_FADE_MS, easing = FastOutSlowInEasing),
        label = "selectionOutlineFade"
    )
    return BorderStroke(
        width = lerp(unselectedWidth, selectedWidth, fade).coerceAtLeast(0.dp),
        color = lerp(restingColor, selectedColor, fade)
    )
}

@Composable
fun Modifier.selectionOutline(
    isSelected: Boolean,
    shape: Shape,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedColor: Color = MaterialTheme.colorScheme.outlineVariant,
    selectedWidth: Dp = 2.5.dp,
    unselectedWidth: Dp = 1.dp
): Modifier = this.border(
    border = rememberSelectionBorderStroke(
        isSelected = isSelected,
        selectedColor = selectedColor,
        unselectedColor = unselectedColor,
        selectedWidth = selectedWidth,
        unselectedWidth = unselectedWidth
    ),
    shape = shape
)

private fun <T> selectionCrossfadeSpec() = tween<T>(SLOW_FADE_MS, easing = FastOutSlowInEasing)

@Composable
fun Modifier.crossfadeSelectionOutline(
    isSelected: Boolean,
    shape: Shape,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedColor: Color = MaterialTheme.colorScheme.outlineVariant,
    selectedWidth: Dp = 2.5.dp,
    unselectedWidth: Dp = 1.dp
): Modifier {
    val fade by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = selectionCrossfadeSpec(),
        label = "selectionOutlineCrossfade"
    )
    val resting = if (unselectedWidth > 0.dp) this.border(unselectedWidth, unselectedColor, shape) else this
    return if (fade > 0f) {
        resting.border(selectedWidth, selectedColor.copy(alpha = selectedColor.alpha * fade), shape)
    } else {
        resting
    }
}
