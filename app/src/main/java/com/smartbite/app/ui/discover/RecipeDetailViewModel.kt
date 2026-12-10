package com.smartbite.app.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientDetail
import com.smartbite.app.data.repository.MealPlanRepository
import com.smartbite.app.data.repository.RecipeRepository
import com.smartbite.app.di.SelectedIngredientsStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray

data class RecipeDetailUiState(
    val recipe: RecipeEntity? = null,
    val ingredients: List<RecipeIngredientDetail> = emptyList(),
    val selectedIngredientIds: Set<Int> = emptySet(),
    val instructions: List<String> = emptyList(),
    val isLoading: Boolean = true
) {
    fun isIngredientOwned(ingredientId: Int): Boolean = ingredientId in selectedIngredientIds
}

class RecipeDetailViewModel(
    private val recipeId: Int,
    private val recipeRepository: RecipeRepository,
    private val mealPlanRepository: MealPlanRepository,
    selectedIngredientsStore: SelectedIngredientsStore
) : ViewModel() {

    val uiState: StateFlow<RecipeDetailUiState> = combine(
        recipeRepository.observeRecipeById(recipeId),
        recipeRepository.observeIngredientsForRecipe(recipeId),
        selectedIngredientsStore.selectedIds
    ) { recipe, ingredients, selectedIds ->
        RecipeDetailUiState(
            recipe = recipe,
            ingredients = ingredients,
            selectedIngredientIds = selectedIds,
            instructions = parseInstructions(recipe?.instructionsJson),
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecipeDetailUiState()
    )

    fun onToggleFavorite() {
        val current = uiState.value.recipe ?: return
        viewModelScope.launch {
            recipeRepository.toggleFavorite(current.recipeId, !current.isFavorite)
        }
    }

    fun onAddToMealPlan(dayOfWeek: Int, mealType: String, servings: Int = 1) {
        viewModelScope.launch {
            mealPlanRepository.addMealToPlan(
                dayOfWeek = dayOfWeek,
                mealType = mealType,
                recipeId = recipeId,
                servings = servings.coerceAtLeast(1)
            )
        }
    }

    private fun parseInstructions(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            List(array.length()) { idx -> array.getString(idx) }
        }.getOrDefault(emptyList())
    }
}