package com.smartbite.app

import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientDetail
import com.smartbite.app.domain.logic.IngredientMatcher
import com.smartbite.app.domain.model.RecipeWithIngredients
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IngredientMatcherTest {

    private fun makeRecipe(id: Int, name: String, prepTime: Int = 15) = RecipeEntity(
        recipeId = id,
        name = name,
        description = "",
        imageResName = "img_$id",
        prepTimeMinutes = prepTime,
        calories = 300,
        protein = 20f,
        carbs = 30f,
        fat = 10f,
        category = "Món chính",
        instructionsJson = "[]"
    )

    private fun makeIng(recipeId: Int, ingId: Int, name: String) = RecipeIngredientDetail(
        recipeId = recipeId,
        ingredientId = ingId,
        name = name,
        category = "Rau củ",
        quantity = 100f,
        unit = "g"
    )

    @Test
    fun whenSelectedIngredientsEmpty_returnsAllSortedAlphabeticallyWithScore100() {
        val recipes = listOf(
            RecipeWithIngredients(makeRecipe(1, "Ức gà áp chảo"), listOf(makeIng(1, 1, "Thịt gà"))),
            RecipeWithIngredients(makeRecipe(2, "Bánh mì trứng"), listOf(makeIng(2, 2, "Trứng gà")))
        )

        val result = IngredientMatcher.matchAndSort(recipes, emptySet())

        assertEquals(2, result.size)
        assertEquals("Bánh mì trứng", result[0].recipe.name)
        assertEquals("Ức gà áp chảo", result[1].recipe.name)
        assertTrue(result.all { it.matchScore == 100 && it.matchedCount == 0 })
    }

    @Test
    fun filtersOutZeroMatchAndEmptyIngredientRecipes() {
        val matched = RecipeWithIngredients(
            makeRecipe(1, "Trứng xào cà chua"),
            listOf(makeIng(1, 10, "Trứng gà"), makeIng(1, 11, "Cà chua"))
        )
        val zeroMatch = RecipeWithIngredients(
            makeRecipe(2, "Canh bí đỏ"),
            listOf(makeIng(2, 99, "Bí đỏ"))
        )
        val noIngredients = RecipeWithIngredients(makeRecipe(3, "Món trống"), emptyList())

        val result = IngredientMatcher.matchAndSort(listOf(zeroMatch, noIngredients, matched), setOf(10))

        assertEquals(1, result.size)
        assertEquals("Trứng xào cà chua", result[0].recipe.name)
        assertEquals(1, result[0].matchedCount)
        assertEquals(1, result[0].missingCount)
        assertEquals(50, result[0].matchScore)
    }

    @Test
    fun sortsByHigherMatchRatioFirst() {
        val fullMatch = RecipeWithIngredients(
            makeRecipe(1, "Món khớp 100%"),
            listOf(makeIng(1, 1, "Trứng"), makeIng(1, 2, "Cà chua"))
        )
        val twoThirdsMatch = RecipeWithIngredients(
            makeRecipe(2, "Món khớp 67%"),
            listOf(makeIng(2, 1, "Trứng"), makeIng(2, 2, "Cà chua"), makeIng(2, 3, "Hành"))
        )
        val oneThirdMatch = RecipeWithIngredients(
            makeRecipe(3, "Món khớp 33%"),
            listOf(makeIng(3, 1, "Trứng"), makeIng(3, 4, "Bánh mì"), makeIng(3, 5, "Dưa leo"))
        )

        val result = IngredientMatcher.matchAndSort(
            listOf(oneThirdMatch, twoThirdsMatch, fullMatch),
            setOf(1, 2)
        )

        assertEquals(listOf(100, 67, 33), result.map { it.matchScore })
        assertEquals(listOf(1, 2, 3), result.map { it.recipe.recipeId })
    }

    @Test
    fun tieBreakByFewerMissingIngredientsWhenRatioEqual() {
        // Cả 2 đều khớp 50%: món 1 thiếu 1 nguyên liệu (1/2), món 2 thiếu 2 nguyên liệu (2/4)
        val missingOne = RecipeWithIngredients(
            makeRecipe(1, "Thiếu 1", prepTime = 30),
            listOf(makeIng(1, 1, "A"), makeIng(1, 10, "X"))
        )
        val missingTwo = RecipeWithIngredients(
            makeRecipe(2, "Thiếu 2", prepTime = 10),
            listOf(makeIng(2, 1, "A"), makeIng(2, 2, "B"), makeIng(2, 10, "X"), makeIng(2, 11, "Y"))
        )

        val result = IngredientMatcher.matchAndSort(listOf(missingTwo, missingOne), setOf(1, 2))

        assertEquals(2, result.size)
        assertEquals("Thiếu 1", result[0].recipe.name)
        assertEquals("Thiếu 2", result[1].recipe.name)
    }

    @Test
    fun tieBreakByShorterPrepTimeWhenRatioAndMissingEqual() {
        val slower = RecipeWithIngredients(
            makeRecipe(1, "Nấu lâu", prepTime = 25),
            listOf(makeIng(1, 1, "A"), makeIng(1, 2, "B"))
        )
        val faster = RecipeWithIngredients(
            makeRecipe(2, "Nấu nhanh", prepTime = 10),
            listOf(makeIng(2, 1, "A"), makeIng(2, 3, "C"))
        )

        val result = IngredientMatcher.matchAndSort(listOf(slower, faster), setOf(1))

        assertEquals("Nấu nhanh", result[0].recipe.name)
        assertEquals("Nấu lâu", result[1].recipe.name)
    }
}