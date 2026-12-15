package com.smartbite.app.domain.logic

import com.smartbite.app.domain.model.MatchedRecipe
import com.smartbite.app.domain.model.RecipeWithIngredients
import kotlin.math.roundToInt

object IngredientMatcher {

    fun matchAndSort(
        recipes: List<RecipeWithIngredients>,
        selectedIngredientIds: Set<Int>
    ): List<MatchedRecipe> {
        if (selectedIngredientIds.isEmpty()) {
            return recipes
                .map { item ->
                    MatchedRecipe(
                        recipe = item.recipe,
                        ingredients = item.ingredients,
                        matchedCount = 0,
                        totalCount = item.ingredients.size,
                        missingCount = item.ingredients.size,
                        matchScore = 100
                    )
                }
                .sortedBy { it.recipe.name.lowercase() }
        }

        return recipes.mapNotNull { item ->
            val totalCount = item.ingredients.size
            if (totalCount == 0) return@mapNotNull null

            val recipeIngredientIds = item.ingredients.map { it.ingredientId }.toSet()
            val matchedCount = recipeIngredientIds.intersect(selectedIngredientIds).size
            if (matchedCount == 0) return@mapNotNull null

            val missingCount = totalCount - matchedCount
            val exactRatio = matchedCount.toDouble() / totalCount.toDouble()
            val scorePercent = (exactRatio * 100.0).roundToInt()

            MatchedRecipe(
                recipe = item.recipe,
                ingredients = item.ingredients,
                matchedCount = matchedCount,
                totalCount = totalCount,
                missingCount = missingCount,
                matchScore = scorePercent
            )
        }.sortedWith(
            compareByDescending<MatchedRecipe> { it.matchedCount.toDouble() / it.totalCount.toDouble() }
                .thenBy { it.missingCount }
                .thenBy { it.recipe.prepTimeMinutes }
        )
    }
}