package com.yugentech.ryori.theme.tokens

import androidx.compose.ui.unit.dp
import com.yugentech.ryori.theme.tokens.dimensions.ComponentTokens
import com.yugentech.ryori.theme.tokens.dimensions.CornerTokens
import com.yugentech.ryori.theme.tokens.dimensions.ElevationTokens
import com.yugentech.ryori.theme.tokens.dimensions.IconSizeTokens
import com.yugentech.ryori.theme.tokens.dimensions.SpacingTokens

data class DesignTokens(
    val spacing: SpacingTokens,
    val corners: CornerTokens,
    val icons: IconSizeTokens,
    val components: ComponentTokens,
    val elevation: ElevationTokens
)

val TokensCompact = DesignTokens(
    spacing = SpacingTokens(
        none = 0.dp,
        xxs = 2.dp,
        xs = 4.dp,
        s = 8.dp,
        sm = 12.dp,
        m = 16.dp,
        l = 24.dp,
        xl = 32.dp
    ),
    corners = CornerTokens(
        small = 8.dp,
        medium = 16.dp,
        large = 24.dp,
        extraLarge = 30.dp,
        pill = 50.dp
    ),
    icons = IconSizeTokens(
        smallMedium = 18.dp,
        mediumSmall = 20.dp,
        medium = 24.dp,
        large = 32.dp,
        extraLarge = 40.dp
    ),
    components = ComponentTokens(
        imageSizeSmall = 72.dp,
        imageSizeMedium = 88.dp
    ),
    elevation = ElevationTokens(
        level3 = 8.dp
    )
)
