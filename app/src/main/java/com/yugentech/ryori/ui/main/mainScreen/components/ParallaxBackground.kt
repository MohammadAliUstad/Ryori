package com.yugentech.ryori.ui.main.mainScreen.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import kotlinx.coroutines.delay

private class BackgroundLayer(val url: String?) {
    val alpha = Animatable(0f)
}

private const val BACKGROUND_FADE_MILLIS = 600

private const val BACKGROUND_SETTLE_MILLIS = 250L

@Composable
fun ParallaxBackground(
    imageUrl: String?,
    scrollOffset: Int,
    headerHeight: Dp
) {
    val bgColor = MaterialTheme.colorScheme.background
    val context = LocalContext.current

    val layers = remember { mutableStateListOf<BackgroundLayer>() }

    LaunchedEffect(imageUrl) {
        if (layers.lastOrNull()?.url == imageUrl) return@LaunchedEffect

        if (layers.isNotEmpty()) delay(BACKGROUND_SETTLE_MILLIS)

        if (imageUrl != null) {
            context.imageLoader.execute(ImageRequest.Builder(context).data(imageUrl).build())
        }

        val layer = BackgroundLayer(imageUrl)
        layers += layer
        if (layers.size == 1) {
            layer.alpha.snapTo(1f)
        } else {
            layer.alpha.animateTo(1f, tween(BACKGROUND_FADE_MILLIS, easing = EaseInOutSine))
        }

        val index = layers.indexOf(layer)
        if (index > 0) layers.removeRange(0, index)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight)
            .graphicsLayer {
                translationY = -scrollOffset * 0.5f

                val fadeStart = 0f
                val fadeEnd = size.height
                val currentAlpha = 1f - ((scrollOffset - fadeStart) / (fadeEnd - fadeStart))

                alpha = currentAlpha.coerceIn(0f, 1f)

                clip = true
            }
    ) {
        Box(modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.5f }) {
            layers.forEach { layer ->
                key(layer) {
                    AsyncImage(
                        model = layer.url,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.25f), BlendMode.SrcAtop),
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = layer.alpha.value }
                            .blur(radius = 10.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to bgColor.copy(alpha = 0.0f),
                        0.5f to bgColor.copy(alpha = 0.0f),
                        0.8f to bgColor.copy(alpha = 0.8f),
                        1.0f to bgColor
                    )
                )
        )
    }
}
