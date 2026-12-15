package com.smartbite.app.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbite.app.data.local.entity.IngredientEntity
import com.smartbite.app.data.repository.RecipeRepository
import com.smartbite.app.di.SelectedIngredientsStore
import com.smartbite.app.domain.logic.IngredientMatcher
import com.smartbite.app.domain.model.MatchedRecipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DiscoverUiState(
    val searchQuery: String = "",
    val selectedCategory: String = "Tất cả",
    val categories: List<String> = listOf("Tất cả", "Bữa sáng", "Món chính", "Healthy", "Nấu nhanh"),
    val selectedIngredientIds: Set<Int> = emptySet(),
    val allIngredients: List<IngredientEntity> = emptyList(),
    val recipes: List<MatchedRecipe> = emptyList(),
    val isLoading: Boolean = true
)

private data class DiscoverFilter(
    val query: String = "",
    val category: String = "Tất cả"
)

class DiscoverViewModel(
    private val recipeRepository: RecipeRepository,
    private val selectedIngredientsStore: SelectedIngredientsStore
) : ViewModel() {

    private val filterState = MutableStateFlow(DiscoverFilter())

    val uiState: StateFlow<DiscoverUiState> = combine(
        recipeRepository.observeAllRecipesWithIngredients(),
        recipeRepository.observeAllIngredients(),
        filterState,
        selectedIngredientsStore.selectedIds
    ) { allRecipes, allIngredients, filter, selectedIds ->
        val cleanQuery = filter.query.trim().lowercase()
        val filtered = allRecipes.filter { item ->
            val matchesQuery = cleanQuery.isEmpty() ||
                    item.recipe.name.lowercase().contains(cleanQuery)
            val matchesCategory = filter.category == "Tất cả" ||
                    item.recipe.category.equals(filter.category, ignoreCase = true)
            matchesQuery && matchesCategory
        }
        val matched = IngredientMatcher.matchAndSort(filtered, selectedIds)

        DiscoverUiState(
            searchQuery = filter.query,
            selectedCategory = filter.category,
            selectedIngredientIds = selectedIds,
            allIngredients = allIngredients,
            recipes = matched,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiscoverUiState()
    )

    fun onSearchQueryChange(query: String) {
        filterState.update { it.copy(query = query) }
    }

    fun onCategorySelected(category: String) {
        filterState.update { it.copy(category = category) }
    }

    fun onToggleIngredient(ingredientId: Int) {
        selectedIngredientsStore.toggle(ingredientId)
    }

    fun onClearFilters() {
        filterState.value = DiscoverFilter()
        selectedIngredientsStore.clear()
    }

    fun onToggleFavorite(recipeId: Int, currentFavorite: Boolean) {
        viewModelScope.launch {
            recipeRepository.toggleFavorite(recipeId, !currentFavorite)
        }
    }
}