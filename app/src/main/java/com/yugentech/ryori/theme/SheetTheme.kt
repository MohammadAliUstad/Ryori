package com.yugentech.ryori.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val LocalAmoledActive = staticCompositionLocalOf { false }

@Composable
fun SheetTheme(content: @Composable () -> Unit) {
    if (LocalAmoledActive.current) {
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme.copy(surfaceContainerLow = Color.Black),
            content = content
        )
    } else {
        content()
    }
}
