package com.yugentech.ryori.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

private class GatedHapticFeedback(
    private val system: HapticFeedback,
    private val enabled: () -> Boolean
) : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
        if (enabled()) system.performHapticFeedback(hapticFeedbackType)
    }
}

@Composable
internal fun rememberGatedHaptics(enabled: Boolean): HapticFeedback {
    val system = LocalHapticFeedback.current
    val currentEnabled by rememberUpdatedState(enabled)
    return remember(system) { GatedHapticFeedback(system) { currentEnabled } }
}
