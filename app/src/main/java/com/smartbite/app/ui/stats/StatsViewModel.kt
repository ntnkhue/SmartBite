package com.smartbite.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    val favoriteRecipes: List<RecipeEntity> = emptyList(),
    val weeklyNutrition: List<DailyNutrition> = (1..7).map { DailyNutrition(it, 0, 0f, 0f, 0f) },
    val macroSummary: MacroSummary = MacroSummary(0f, 0f, 0f),
    val dailyCalorieGoal: Int = 2000,
    val weeklyAverageCalories: Int = 0
)

class StatsViewModel(
    private val recipeRepository: RecipeRepository,
    private val mealPlanRepository: MealPlanRepository
) : ViewModel() {

    private val calorieGoal = MutableStateFlow(2000)

    val uiState: StateFlow<StatsUiState> = combine(
        recipeRepository.observeFavoriteRecipes(),
        mealPlanRepository.observeWeeklyNutrition(),
        calorieGoal
    ) { favorites, weekly, goal ->
        val macro = NutritionCalculator.calculateWeeklyMacroSummary(weekly)
        val avgCalories = if (weekly.isNotEmpty()) weekly.sumOf { it.calories } / weekly.size else 0

        StatsUiState(
            favoriteRecipes = favorites,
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

    fun onToggleFavorite(recipeId: Int, currentFavorite: Boolean) {
        viewModelScope.launch {
            recipeRepository.toggleFavorite(recipeId, !currentFavorite)
        }
    }

    fun onUpdateCalorieGoal(newGoal: Int) {
        if (newGoal in 800..6000) {
            calorieGoal.value = newGoal
        }
    }
}