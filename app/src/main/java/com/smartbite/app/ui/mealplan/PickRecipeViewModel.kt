package com.smartbite.app.ui.mealplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.repository.MealPlanRepository
import com.smartbite.app.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PickRecipeUiState(
    val searchQuery: String = "",
    val showFavoritesOnly: Boolean = false,
    val recipes: List<RecipeEntity> = emptyList(),
    val isLoading: Boolean = true
)

private data class PickRecipeFilter(
    val query: String = "",
    val showFavoritesOnly: Boolean = false
)

class PickRecipeViewModel(
    private val recipeRepository: RecipeRepository,
    private val mealPlanRepository: MealPlanRepository
) : ViewModel() {

    private val filterState = MutableStateFlow(PickRecipeFilter())

    val uiState: StateFlow<PickRecipeUiState> = combine(
        recipeRepository.observeAllRecipesWithIngredients(),
        filterState
    ) { allItems, filter ->
        val cleanQuery = filter.query.trim().lowercase()
        val filtered = allItems
            .map { it.recipe }
            .filter { recipe ->
                val matchesFav = !filter.showFavoritesOnly || recipe.isFavorite
                val matchesQuery = cleanQuery.isEmpty() ||
                        recipe.name.lowercase().contains(cleanQuery)
                matchesFav && matchesQuery
            }

        PickRecipeUiState(
            searchQuery = filter.query,
            showFavoritesOnly = filter.showFavoritesOnly,
            recipes = filtered,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PickRecipeUiState()
    )

    fun onSearchQueryChange(query: String) {
        filterState.update { it.copy(query = query) }
    }

    fun onToggleFavoritesOnly(showFavoritesOnly: Boolean) {
        filterState.update { it.copy(showFavoritesOnly = showFavoritesOnly) }
    }

    fun onToggleFavorite(recipeId: Int, currentFavorite: Boolean) {
        viewModelScope.launch {
            recipeRepository.toggleFavorite(recipeId, !currentFavorite)
        }
    }

    fun onConfirmPick(
        dayOfWeek: Int,
        mealType: String,
        recipeId: Int,
        servings: Int = 1,
        replacePlanId: Int? = null,
        onCompleted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            if (replacePlanId != null) {
                mealPlanRepository.removeMealById(replacePlanId)
            }
            mealPlanRepository.addMealToPlan(
                dayOfWeek = dayOfWeek,
                mealType = mealType,
                recipeId = recipeId,
                servings = servings.coerceAtLeast(1)
            )
            onCompleted()
        }
    }
}