package com.yugentech.ryori.ui.main.mainScreen.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private const val SCRIM_STEPS = 16

fun smoothScrimBrush(color: Color, topAlpha: Float = 0.9f): Brush =
    Brush.verticalGradient(
        colorStops = Array(SCRIM_STEPS + 1) { i ->
            val t = i / SCRIM_STEPS.toFloat()
            val eased = t * t * (3f - 2f * t)
            t to color.copy(alpha = topAlpha * (1f - eased))
        }
    )

fun smoothBottomScrimBrush(color: Color, bottomAlpha: Float = 0.9f): Brush =
    Brush.verticalGradient(
        colorStops = Array(SCRIM_STEPS + 1) { i ->
            val t = i / SCRIM_STEPS.toFloat()
            val eased = t * t * (3f - 2f * t)
            t to color.copy(alpha = bottomAlpha * eased)
        }
    )

@Composable
fun rememberSmoothScrimBrush(color: Color, topAlpha: Float = 0.9f): Brush =
    remember(color, topAlpha) { smoothScrimBrush(color, topAlpha) }
