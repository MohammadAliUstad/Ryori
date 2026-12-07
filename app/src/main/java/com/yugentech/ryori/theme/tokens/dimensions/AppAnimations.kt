package com.yugentech.ryori.theme.tokens.dimensions

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

object AppAnimations {
    object Durations {
        const val Rapid = 100
        const val Smooth = 250
        const val Emphasized = 400
    }

    object Easings {
        val EmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
        val Decelerate: Easing = CubicBezierEasing(0.0f, 0.0f, 0.2f, 1.0f)
        val Accelerate: Easing = CubicBezierEasing(0.4f, 0.0f, 1.0f, 1.0f)
    }

    object Transitions {
        @OptIn(ExperimentalMaterial3ExpressiveApi::class)
        @Composable
        fun rememberExpressiveFadeThrough(): () -> ContentTransform {
            val motionScheme = MaterialTheme.motionScheme
            return remember(motionScheme) {
                val fadeOutSpec = motionScheme.fastEffectsSpec<Float>()
                val fadeInSpec = motionScheme.defaultEffectsSpec<Float>()
                val growSpec = motionScheme.defaultSpatialSpec<Float>()
                val transition: () -> ContentTransform = {
                    (fadeIn(fadeInSpec) + scaleIn(growSpec, initialScale = 0.92f)) togetherWith
                            fadeOut(fadeOutSpec)
                }
                transition
            }
        }
    }
}
