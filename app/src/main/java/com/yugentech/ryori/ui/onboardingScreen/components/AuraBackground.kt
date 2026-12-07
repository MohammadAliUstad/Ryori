package com.yugentech.ryori.ui.onboardingScreen.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

private val LocalPaperScheme = staticCompositionLocalOf<ColorScheme?> { null }

@Composable
fun AuraTheme(content: @Composable () -> Unit) {
    val original = MaterialTheme.colorScheme
    val aura = original.copy(
        background = auraBase(original),
        onBackground = original.onPrimaryContainer
    )
    CompositionLocalProvider(LocalPaperScheme provides original) {
        MaterialTheme(colorScheme = aura) {
            CompositionLocalProvider(LocalContentColor provides aura.onBackground, content = content)
        }
    }
}

@Composable
fun paperColors(): ColorScheme = LocalPaperScheme.current ?: MaterialTheme.colorScheme

private fun auraBase(scheme: ColorScheme): Color = lerp(scheme.background, scheme.primaryContainer, AURA_TINT)

private const val AURA_TINT = 0.6f

@Composable
fun RyoriAuraBackground(modifier: Modifier = Modifier) {
    val base = MaterialTheme.colorScheme.background
    val accent = MaterialTheme.colorScheme.primary
    val dark = base.luminance() < 0.5f
    val light = if (dark) lerp(base, accent, 0.35f) else lerp(base, Color.White, 0.42f)
    val soft = if (dark) lerp(base, accent, 0.22f) else lerp(base, Color.White, 0.24f)
    val deep = if (dark) lerp(base, Color.Black, 0.50f) else lerp(base, accent, 0.40f)
    val gradient = Brush.verticalGradient(
        listOf(lerp(base, light, 0.6f), base, lerp(base, deep, 0.8f))
    )

    Canvas(modifier = modifier) {
        drawRect(gradient)

        glow(
            center = Offset(size.width * 0.42f, size.height * 0.58f),
            radius = size.width * 0.75f,
            color = deep.copy(alpha = 0.45f)
        )
        glow(
            center = Offset(size.width * 0.12f, size.height * 0.10f),
            radius = size.width * 0.80f,
            color = light.copy(alpha = 0.55f)
        )
        glow(
            center = Offset(size.width * 0.92f, size.height * 0.40f),
            radius = size.width * 0.65f,
            color = soft.copy(alpha = 0.50f)
        )
        glow(
            center = Offset(size.width * 0.30f, size.height * 0.94f),
            radius = size.width * 0.75f,
            color = light.copy(alpha = 0.35f)
        )
    }
}

private fun DrawScope.glow(center: Offset, radius: Float, color: Color) {
    drawCircle(
        brush = Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center = center, radius = radius),
        radius = radius,
        center = center
    )
}
