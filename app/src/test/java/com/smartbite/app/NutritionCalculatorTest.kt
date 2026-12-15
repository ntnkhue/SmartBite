package com.smartbite.app

import com.smartbite.app.data.local.entity.MealPlanEntity
import com.smartbite.app.data.local.entity.MealPlanWithRecipe
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.domain.logic.NutritionCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class NutritionCalculatorTest {

    private fun makeRecipe(
        id: Int,
        calories: Int,
        protein: Float,
        carbs: Float,
        fat: Float
    ) = RecipeEntity(
        recipeId = id,
        name = "Món $id",
        description = "",
        imageResName = "img_$id",
        prepTimeMinutes = 15,
        calories = calories,
        protein = protein,
        carbs = carbs,
        fat = fat,
        category = "Món chính",
        instructionsJson = "[]"
    )

    @Test
    fun emptyMealPlan_alwaysReturnsSevenDaysWithZeroValues() {
        val weekly = NutritionCalculator.calculateWeeklyNutrition(emptyList())

        assertEquals(7, weekly.size)
        assertEquals((1..7).toList(), weekly.map { it.dayOfWeek })
        assertEquals(0, weekly.sumOf { it.calories })
        assertEquals(0f, weekly.sumOf { it.protein.toDouble() }.toFloat(), 0.001f)
    }

    @Test
    fun sumsMultipleMealsAndScalesByServingsPerDay() {
        val breakfast = makeRecipe(1, calories = 300, protein = 15f, carbs = 40f, fat = 10f)
        val lunch = makeRecipe(2, calories = 500, protein = 35f, carbs = 50f, fat = 15f)
        val plans = listOf(
            MealPlanWithRecipe(MealPlanEntity(1, dayOfWeek = 1, "BREAKFAST", 1, servings = 1), breakfast),
            MealPlanWithRecipe(MealPlanEntity(2, dayOfWeek = 1, "LUNCH", 2, servings = 2), lunch)
        )

        val weekly = NutritionCalculator.calculateWeeklyNutrition(plans)
        val monday = weekly.first { it.dayOfWeek == 1 }
        val tuesday = weekly.first { it.dayOfWeek == 2 }

        // Thứ 2: 300*1 + 500*2 = 1300 kcal
        assertEquals(1300, monday.calories)
        assertEquals(85f, monday.protein, 0.01f)
        assertEquals(140f, monday.carbs, 0.01f)
        assertEquals(40f, monday.fat, 0.01f)
        assertEquals(0, tuesday.calories)
    }

    @Test
    fun nonPositiveServings_coercedToAtLeastOne() {
        val meal = makeRecipe(1, calories = 400, protein = 25f, carbs = 45f, fat = 12f)
        val plans = listOf(
            MealPlanWithRecipe(MealPlanEntity(1, dayOfWeek = 3, "DINNER", 1, servings = 0), meal)
        )

        val wednesday = NutritionCalculator.calculateWeeklyNutrition(plans).first { it.dayOfWeek == 3 }

        assertEquals(400, wednesday.calories)
        assertEquals(25f, wednesday.protein, 0.01f)
    }

    @Test
    fun weeklyMacroSummary_aggregatesAllSevenDays() {
        val r1 = makeRecipe(1, calories = 350, protein = 30f, carbs = 20f, fat = 10f)
        val r2 = makeRecipe(2, calories = 450, protein = 20f, carbs = 60f, fat = 15f)
        val plans = listOf(
            MealPlanWithRecipe(MealPlanEntity(1, dayOfWeek = 1, "LUNCH", 1, servings = 2), r1),
            MealPlanWithRecipe(MealPlanEntity(2, dayOfWeek = 5, "DINNER", 2, servings = 1), r2)
        )

        val weekly = NutritionCalculator.calculateWeeklyNutrition(plans)
        val summary = NutritionCalculator.calculateWeeklyMacroSummary(weekly)

        assertEquals(80f, summary.totalProtein, 0.01f)
        assertEquals(100f, summary.totalCarbs, 0.01f)
        assertEquals(35f, summary.totalFat, 0.01f)
    }
}