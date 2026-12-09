package com.smartbite.app.domain.logic

import com.smartbite.app.data.local.entity.MealPlanWithRecipe
import com.smartbite.app.domain.model.DailyNutrition
import com.smartbite.app.domain.model.MacroSummary

object NutritionCalculator {

    fun calculateWeeklyNutrition(mealPlans: List<MealPlanWithRecipe>): List<DailyNutrition> {
        val groupedByDay = mealPlans.groupBy { it.mealPlan.dayOfWeek }

        return (1..7).map { day ->
            val plansForDay = groupedByDay[day].orEmpty()
            var calories = 0
            var protein = 0f
            var carbs = 0f
            var fat = 0f

            for (item in plansForDay) {
                val servings = item.mealPlan.servings.coerceAtLeast(1)
                calories += item.recipe.calories * servings
                protein += item.recipe.protein * servings
                carbs += item.recipe.carbs * servings
                fat += item.recipe.fat * servings
            }

            DailyNutrition(
                dayOfWeek = day,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat
            )
        }
    }

    fun calculateWeeklyMacroSummary(dailyList: List<DailyNutrition>): MacroSummary {
        return MacroSummary(
            totalProtein = dailyList.sumOf { it.protein.toDouble() }.toFloat(),
            totalCarbs = dailyList.sumOf { it.carbs.toDouble() }.toFloat(),
            totalFat = dailyList.sumOf { it.fat.toDouble() }.toFloat()
        )
    }
}