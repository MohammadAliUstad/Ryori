package com.yugentech.ryori.api.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yugentech.ryori.api.error.AppError
import com.yugentech.ryori.api.error.appErrorOrNull
import com.yugentech.ryori.api.error.toAppError
import com.yugentech.ryori.api.model.domain.Area
import com.yugentech.ryori.api.model.domain.Category
import com.yugentech.ryori.api.model.domain.IngredientInfo
import com.yugentech.ryori.api.model.domain.RecipeSummary
import com.yugentech.ryori.api.model.domain.RecipeType
import com.yugentech.ryori.api.repository.RecipeRepository
import com.yugentech.ryori.data.settings.SettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExploreUiState(
    val categoriesLoading: Boolean = true,
    val areasLoading: Boolean = true,
    val ingredientsLoading: Boolean = true,
    val drinksLoading: Boolean = true,
    val error: AppError? = null,
    val notice: AppError? = null,
    val categories: List<Category> = emptyList(),
    val areas: List<Area> = emptyList(),
    val ingredients: List<IngredientInfo> = emptyList(),
    val drinks: List<RecipeSummary> = emptyList(),
    val query: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<RecipeSummary> = emptyList(),
    val searchError: AppError? = null,
    val surpriseInProgress: RecipeType? = null
)

class ExploreViewModel(
    private val repository: RecipeRepository,
    settings: SettingsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    private var loadJob: Job? = null

    init {
        load()
        viewModelScope.launch {
            settings.vegetarianMode.drop(1).collect {
                load()
                _uiState.value.query.takeIf { q -> q.isNotBlank() }?.let(::onQueryChange)
            }
        }
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    categoriesLoading = true,
                    areasLoading = true,
                    ingredientsLoading = true,
                    drinksLoading = true,
                    error = null,
                    notice = null
                )
            }

            val results = listOf(
                async {
                    repository.getCategories().also { result ->
                        _uiState.update {
                            it.copy(categoriesLoading = false, categories = result.getOrDefault(emptyList()))
                        }
                    }
                },
                async {
                    repository.getAreas(
                        onProgress = { found -> _uiState.update { it.copy(areas = found) } }
                    ).also { result ->
                        _uiState.update { it.copy(areasLoading = false, areas = result.getOrDefault(emptyList())) }
                    }
                },
                async {
                    repository.getPopularIngredients(limit = 24).also { result ->
                        _uiState.update {
                            it.copy(ingredientsLoading = false, ingredients = result.getOrDefault(emptyList()))
                        }
                    }
                },
                async {
                    repository.getDrinks().also { result ->
                        _uiState.update {
                            it.copy(drinksLoading = false, drinks = result.getOrDefault(emptyList()).shuffled().take(12))
                        }
                    }
                }
            ).awaitAll()

            val nothingLoaded = results.all { it.isFailure }
            val firstError = results.firstNotNullOfOrNull { it.appErrorOrNull() }
            _uiState.update {
                it.copy(
                    error = if (nothingLoaded) firstError else null,
                    notice = if (nothingLoaded) null else firstError
                )
            }
        }
    }

    fun onQueryChange(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            _uiState.update {
                it.copy(query = query, isSearching = false, searchResults = emptyList(), searchError = null)
            }
            return
        }
        _uiState.update { it.copy(query = query, isSearching = true, searchError = null) }
        searchJob = viewModelScope.launch {
            delay(350)
            val result = repository.search(query.trim())
            ensureActive()
            _uiState.update {
                it.copy(
                    isSearching = false,
                    searchResults = result.getOrDefault(emptyList()),
                    searchError = result.appErrorOrNull()
                )
            }
        }
    }

    fun clearSearch() = onQueryChange("")

    fun retrySearch() = onQueryChange(_uiState.value.query)

    fun dismissNotice() = _uiState.update { it.copy(notice = null) }

    fun surprise(type: RecipeType, onFound: (RecipeType, String) -> Unit) {
        if (_uiState.value.surpriseInProgress != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(surpriseInProgress = type) }
            repository.getRandomRecipeId(type)
                .onSuccess { id -> onFound(type, id) }
                .onFailure { e -> _uiState.update { it.copy(notice = e.toAppError()) } }
            _uiState.update { it.copy(surpriseInProgress = null) }
        }
    }
}
