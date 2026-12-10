package com.smartbite.app.domain.model

import com.smartbite.app.data.local.entity.IngredientEntity
import com.smartbite.app.data.local.entity.RecipeEntity

data class IngredientDetail(
    val ingredient: IngredientEntity,
    val quantity: Float,
    val unit: String
)

data class RecipeWithIngredients(
    val recipe: RecipeEntity,
    val ingredients: List<IngredientDetail>
)