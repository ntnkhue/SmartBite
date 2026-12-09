package com.smartbite.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class RecipeIngredientDetail(
    val recipeId: Int,
    val ingredientId: Int,
    val name: String,
    val category: String,
    val quantity: Float,
    val unit: String
)

data class MealPlanWithRecipe(
    @Embedded val mealPlan: MealPlanEntity,
    @Relation(
        parentColumn = "recipeId",
        entityColumn = "recipeId"
    )
    val recipe: RecipeEntity
)
