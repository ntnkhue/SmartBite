package com.smartbite.app.domain.model

import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientDetail

data class RecipeWithIngredients(
    val recipe: RecipeEntity,
    val ingredients: List<RecipeIngredientDetail>
)

data class MatchedRecipe(
    val recipe: RecipeEntity,
    val ingredients: List<RecipeIngredientDetail>,
    val matchedCount: Int,
    val totalCount: Int,
    val missingCount: Int,
    val matchScore: Int // 0..100 (%)
)

data class DailyNutrition(
    val dayOfWeek: Int, // 1 (Thứ 2) .. 7 (Chủ Nhật)
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float
)

data class MacroSummary(
    val totalProtein: Float,
    val totalCarbs: Float,
    val totalFat: Float
)