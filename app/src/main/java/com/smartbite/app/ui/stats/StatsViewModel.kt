package com.smartbite.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbite.app.data.local.UserPreferences
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.repository.MealPlanRepository
import com.smartbite.app.data.repository.RecipeRepository
import com.smartbite.app.domain.logic.NutritionCalculator
import com.smartbite.app.domain.model.DailyNutrition
import com.smartbite.app.domain.model.MacroSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StatsUiState(
    val favoriteSearchQuery: String = "",
    val favoriteRecipes: List<RecipeEntity> = emptyList(),
    val totalFavoriteCount: Int = 0,
    val weeklyNutrition: List<DailyNutrition> = (1..7).map { DailyNutrition(it, 0, 0f, 0f, 0f) },
    val macroSummary: MacroSummary = MacroSummary(0f, 0f, 0f),
    val dailyCalorieGoal: Int = UserPreferences.DEFAULT_CALORIE_GOAL,
    val weeklyAverageCalories: Int = 0
)

class StatsViewModel(
    private val recipeRepository: RecipeRepository,
    private val mealPlanRepository: MealPlanRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val favoriteSearchQuery = MutableStateFlow("")

    val uiState: StateFlow<StatsUiState> = combine(
        recipeRepository.observeFavoriteRecipes(),
        mealPlanRepository.observeWeeklyNutrition(),
        userPreferences.dailyCalorieGoal,
        favoriteSearchQuery
    ) { favorites, weekly, goal, query ->
        val cleanQuery = query.trim().lowercase()
        val filteredFavorites = if (cleanQuery.isEmpty()) {
            favorites
        } else {
            favorites.filter { it.name.lowercase().contains(cleanQuery) }
        }
        val macro = NutritionCalculator.calculateWeeklyMacroSummary(weekly)
        val avgCalories = if (weekly.isNotEmpty()) weekly.sumOf { it.calories } / weekly.size else 0

        StatsUiState(
            favoriteSearchQuery = query,
            favoriteRecipes = filteredFavorites,
            totalFavoriteCount = favorites.size,
            weeklyNutrition = weekly,
            macroSummary = macro,
            dailyCalorieGoal = goal,
            weeklyAverageCalories = avgCalories
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )

    fun onFavoriteSearchQueryChange(query: String) {
        favoriteSearchQuery.value = query
    }

    fun onToggleFavorite(recipeId: Int, currentFavorite: Boolean) {
        viewModelScope.launch {
            recipeRepository.toggleFavorite(recipeId, !currentFavorite)
        }
    }

    fun onUpdateCalorieGoal(newGoal: Int) {
        userPreferences.setDailyCalorieGoal(newGoal)
    }
}