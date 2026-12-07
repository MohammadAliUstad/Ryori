package com.yugentech.ryori.theme.repository

import com.yugentech.ryori.theme.config.ThemeConfiguration
import com.yugentech.ryori.theme.datastore.ThemeDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ThemeRepositoryImpl(
    private val dataStore: ThemeDataStore,
    externalScope: CoroutineScope
) : ThemeRepository {
    private val _themeConfiguration = MutableStateFlow(ThemeConfiguration())

    override val themeConfiguration: StateFlow<ThemeConfiguration> =
        _themeConfiguration.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    override val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    init {
        externalScope.launch {
            dataStore.themeConfiguration.collect { config ->
                _themeConfiguration.value = config
                _isLoaded.value = true
            }
        }
    }

    override suspend fun setThemeConfig(config: ThemeConfiguration) {
        _themeConfiguration.value = config
        dataStore.updateThemeConfig(config)
    }
}
