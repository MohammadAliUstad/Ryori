package com.yugentech.ryori.theme.repository

import com.yugentech.ryori.theme.config.ThemeConfiguration
import kotlinx.coroutines.flow.StateFlow

interface ThemeRepository {
    val themeConfiguration: StateFlow<ThemeConfiguration>

    val isLoaded: StateFlow<Boolean>

    suspend fun setThemeConfig(config: ThemeConfiguration)
}
