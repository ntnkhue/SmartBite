package com.smartbite.app

import com.smartbite.app.data.local.entity.MealPlanEntity
import com.smartbite.app.data.local.entity.MealPlanWithRecipe
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientDetail
import com.smartbite.app.domain.logic.IngredientMatcher
import com.smartbite.app.domain.logic.NutritionCalculator
import com.smartbite.app.domain.logic.ShoppingListAggregator
import com.smartbite.app.domain.model.RecipeWithIngredients
import org.junit.Assert.assertEquals
import org.junit.Test

class CoreLogicTest {

    private fun sampleRecipe(id: Int, name: String, time: Int, calories: Int) = RecipeEntity(
        recipeId = id,
        name = name,
        description = "",
        imageResName = "img_test",
        prepTimeMinutes = time,
        calories = calories,
        protein = 20f,
        carbs = 30f,
        fat = 10f,
        category = "Món chính",
        instructionsJson = "[]"
    )

    @Test
    fun matchScore_sortsByHigherRatioThenFewerMissingIngredients() {
        val r1 = RecipeWithIngredients(
            recipe = sampleRecipe(1, "Trứng xào cà chua", 15, 280),
            ingredients = listOf(
                RecipeIngredientDetail(1, 10, "Trứng gà", "Thịt cá", 3f, "quả"),
                RecipeIngredientDetail(1, 11, "Cà chua", "Rau củ", 2f, "quả")
            )
        )
        val r2 = RecipeWithIngredients(
            recipe = sampleRecipe(2, "Bánh mì trứng", 10, 390),
            ingredients = listOf(
                RecipeIngredientDetail(2, 10, "Trứng gà", "Thịt cá", 2f, "quả"),
                RecipeIngredientDetail(2, 12, "Bánh mì", "Khác", 100f, "g"),
                RecipeIngredientDetail(2, 13, "Dưa leo", "Rau củ", 50f, "g")
            )
        )

        val result = IngredientMatcher.matchAndSort(listOf(r2, r1), setOf(10, 11))
        assertEquals(2, result.size)
        assertEquals("Trứng xào cà chua", result[0].recipe.name)
        assertEquals(100, result[0].matchScore)
        assertEquals(33, result[1].matchScore)
    }

    @Test
    fun shoppingAggregator_scalesByServingsAndMergesSameIngredient() {
        val chicken = sampleRecipe(1, "Gà", 20, 350)
        val plans = listOf(
            MealPlanWithRecipe(MealPlanEntity(1, 1, "LUNCH", 1, servings = 1), chicken),
            MealPlanWithRecipe(MealPlanEntity(2, 3, "DINNER", 1, servings = 2), chicken)
        )
        val details = mapOf(
            1 to listOf(RecipeIngredientDetail(1, 20, "Thịt gà", "Thịt cá", 200f, "g"))
        )

        val merged = ShoppingListAggregator.aggregate(plans, details)
        assertEquals(1, merged.size)
        assertEquals("Thịt gà", merged[0].ingredientName)
        assertEquals(600f, merged[0].quantity, 0.01f)
    }

    @Test
    fun nutritionCalculator_alwaysReturns7DaysEvenWhenEmpty() {
        val weekly = NutritionCalculator.calculateWeeklyNutrition(emptyList())
        assertEquals(7, weekly.size)
        assertEquals(0, weekly.sumOf { it.calories })
    }
}