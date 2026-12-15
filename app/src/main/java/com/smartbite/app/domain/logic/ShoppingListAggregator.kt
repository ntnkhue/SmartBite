package com.smartbite.app.domain.logic

import com.smartbite.app.data.local.entity.MealPlanWithRecipe
import com.smartbite.app.data.local.entity.RecipeIngredientDetail
import com.smartbite.app.data.local.entity.ShoppingItemEntity

object ShoppingListAggregator {

    private data class AggregatedBucket(
        val displayName: String,
        val unit: String,
        val category: String,
        var totalQuantity: Float
    )

    fun aggregate(
        mealPlans: List<MealPlanWithRecipe>,
        ingredientsByRecipeId: Map<Int, List<RecipeIngredientDetail>>
    ): List<ShoppingItemEntity> {
        val buckets = linkedMapOf<Pair<String, String>, AggregatedBucket>()

        for (planItem in mealPlans) {
            val servings = planItem.mealPlan.servings.coerceAtLeast(1)
            val recipeIngredients = ingredientsByRecipeId[planItem.mealPlan.recipeId].orEmpty()

            for (ing in recipeIngredients) {
                val cleanName = ing.name.trim()
                val cleanUnit = ing.unit.trim().lowercase()
                val key = cleanName.lowercase() to cleanUnit
                val neededQty = ing.quantity * servings

                val existing = buckets[key]
                if (existing == null) {
                    buckets[key] = AggregatedBucket(
                        displayName = cleanName,
                        unit = cleanUnit,
                        category = ing.category.trim(),
                        totalQuantity = neededQty
                    )
                } else {
                    existing.totalQuantity += neededQty
                }
            }
        }

        return buckets.values.map { bucket ->
            ShoppingItemEntity(
                ingredientName = bucket.displayName,
                quantity = bucket.totalQuantity,
                unit = bucket.unit,
                category = bucket.category,
                isChecked = false,
                isManual = false
            )
        }
    }
}