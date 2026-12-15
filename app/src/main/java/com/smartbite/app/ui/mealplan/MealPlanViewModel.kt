package com.smartbite.app.ui.mealplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbite.app.data.local.UserPreferences
import com.smartbite.app.data.local.entity.MealPlanEntity
import com.smartbite.app.data.local.entity.MealPlanWithRecipe
import com.smartbite.app.data.repository.MealPlanRepository
import com.smartbite.app.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MealPlanUiState(
    val selectedDay: Int = 1,
    val allPlans: List<MealPlanWithRecipe> = emptyList(),
    val plansForSelectedDay: List<MealPlanWithRecipe> = emptyList(),
    val caloriesByDay: Map<Int, Int> = (1..7).associateWith { 0 },
    val selectedDayCalories: Int = 0,
    val dailyCalorieGoal: Int = UserPreferences.DEFAULT_CALORIE_GOAL
)

class MealPlanViewModel(
    private val mealPlanRepository: MealPlanRepository,
    private val shoppingRepository: ShoppingRepository,
    private val userPreferences: UserPreferences? = null
) : ViewModel() {

    private val selectedDay = MutableStateFlow(1)

    val uiState: StateFlow<MealPlanUiState> = combine(
        mealPlanRepository.observeAllMealPlans(),
        selectedDay,
        userPreferences?.dailyCalorieGoal ?: flowOf(UserPreferences.DEFAULT_CALORIE_GOAL)
    ) { allPlans, day, calorieGoal ->
        val caloriesMap = (1..7).associateWith { d ->
            allPlans
                .filter { it.mealPlan.dayOfWeek == d }
                .sumOf { it.recipe.calories * it.mealPlan.servings.coerceAtLeast(1) }
        }
        val dayPlans = allPlans.filter { it.mealPlan.dayOfWeek == day }

        MealPlanUiState(
            selectedDay = day,
            allPlans = allPlans,
            plansForSelectedDay = dayPlans,
            caloriesByDay = caloriesMap,
            selectedDayCalories = caloriesMap[day] ?: 0,
            dailyCalorieGoal = calorieGoal
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MealPlanUiState()
    )

    fun onSelectDay(dayOfWeek: Int) {
        selectedDay.value = dayOfWeek.coerceIn(1, 7)
    }

    fun onAddMeal(dayOfWeek: Int, mealType: String, recipeId: Int, servings: Int = 1) {
        viewModelScope.launch {
            mealPlanRepository.addMealToPlan(dayOfWeek, mealType, recipeId, servings.coerceAtLeast(1))
        }
    }

    fun onReplaceMeal(
        oldPlanId: Int,
        dayOfWeek: Int,
        mealType: String,
        newRecipeId: Int,
        servings: Int = 1
    ) {
        viewModelScope.launch {
            mealPlanRepository.removeMealById(oldPlanId)
            mealPlanRepository.addMealToPlan(dayOfWeek, mealType, newRecipeId, servings.coerceAtLeast(1))
        }
    }

    fun onUpdateServings(plan: MealPlanEntity, newServings: Int) {
        viewModelScope.launch {
            mealPlanRepository.updateServings(plan, newServings.coerceAtLeast(1))
        }
    }

    fun onRemoveMeal(planId: Int) {
        viewModelScope.launch {
            mealPlanRepository.removeMealById(planId)
        }
    }

    fun onClearWeeklyPlan() {
        viewModelScope.launch {
            mealPlanRepository.clearWeeklyPlan()
        }
    }

    fun onGenerateShoppingList(onCompleted: () -> Unit = {}) {
        viewModelScope.launch {
            shoppingRepository.generateFromWeeklyPlan()
            onCompleted()
        }
    }
}