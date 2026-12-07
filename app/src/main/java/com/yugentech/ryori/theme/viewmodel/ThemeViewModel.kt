package com.yugentech.ryori.theme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yugentech.ryori.data.settings.SettingsRepository
import com.yugentech.ryori.theme.AppFont
import com.yugentech.ryori.theme.config.ThemeConfiguration
import com.yugentech.ryori.theme.repository.ThemeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ThemeViewModel(
    private val repository: ThemeRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {
    val hapticsEnabled: StateFlow<Boolean> = settingsRepository.settings
        .map { it.hapticsEnabled }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    private val _themeConfiguration = MutableStateFlow(repository.themeConfiguration.value)

    val themeConfiguration: StateFlow<ThemeConfiguration> = _themeConfiguration.asStateFlow()

    val isLoaded: StateFlow<Boolean> = repository.isLoaded

    val currentFont: StateFlow<AppFont> = _themeConfiguration
        .map { it.appFont }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = _themeConfiguration.value.appFont
        )

    init {
        viewModelScope.launch {
            repository.themeConfiguration.collect { config ->
                _themeConfiguration.value = config
            }
        }
    }

    fun updateTheme(config: ThemeConfiguration) {
        _themeConfiguration.value = config

        viewModelScope.launch {
            repository.setThemeConfig(config)
        }
    }

    fun setFont(font: AppFont) {
        val current = _themeConfiguration.value
        val newConfig = current.copy(appFont = font)
        updateTheme(newConfig)
    }
}
