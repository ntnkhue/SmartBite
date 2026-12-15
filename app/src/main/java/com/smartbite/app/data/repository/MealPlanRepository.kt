package com.smartbite.app.data.repository

import com.smartbite.app.data.local.dao.MealPlanDao
import com.smartbite.app.data.local.entity.MealPlanEntity
import com.smartbite.app.data.local.entity.MealPlanWithRecipe
import com.smartbite.app.domain.logic.NutritionCalculator
import com.smartbite.app.domain.model.DailyNutrition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MealPlanRepository(
    private val mealPlanDao: MealPlanDao
) {
    fun observeAllMealPlans(): Flow<List<MealPlanWithRecipe>> =
        mealPlanDao.observeAllMealPlansWithRecipe()

    fun observeMealPlansByDay(dayOfWeek: Int): Flow<List<MealPlanWithRecipe>> =
        mealPlanDao.observeMealPlansByDay(dayOfWeek)

    fun observeWeeklyNutrition(): Flow<List<DailyNutrition>> =
        mealPlanDao.observeAllMealPlansWithRecipe().map { plans ->
            NutritionCalculator.calculateWeeklyNutrition(plans)
        }

    suspend fun addMealToPlan(
        dayOfWeek: Int,
        mealType: String,
        recipeId: Int,
        servings: Int = 1
    ) {
        mealPlanDao.insertMealPlan(
            MealPlanEntity(
                dayOfWeek = dayOfWeek,
                mealType = mealType,
                recipeId = recipeId,
                servings = servings.coerceAtLeast(1)
            )
        )
    }

    suspend fun updateServings(plan: MealPlanEntity, newServings: Int) {
        mealPlanDao.updateMealPlan(plan.copy(servings = newServings.coerceAtLeast(1)))
    }

    suspend fun removeMealById(planId: Int) {
        mealPlanDao.deleteMealPlanById(planId)
    }

    suspend fun clearWeeklyPlan() {
        mealPlanDao.clearAllMealPlans()
    }
}