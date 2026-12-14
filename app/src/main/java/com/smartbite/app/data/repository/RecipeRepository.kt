package com.smartbite.app.data.repository

import com.smartbite.app.data.local.dao.RecipeDao
import com.smartbite.app.data.local.entity.IngredientEntity
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientDetail
import com.smartbite.app.domain.logic.IngredientMatcher
import com.smartbite.app.domain.model.MatchedRecipe
import com.smartbite.app.domain.model.RecipeWithIngredients
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class RecipeRepository(
    private val recipeDao: RecipeDao
) {
    fun observeAllRecipesWithIngredients(): Flow<List<RecipeWithIngredients>> {
        return combine(
            recipeDao.observeAllRecipes(),
            recipeDao.observeAllRecipeIngredientDetails()
        ) { recipes, allDetails ->
            val detailsByRecipe = allDetails.groupBy { it.recipeId }
            recipes.map { recipe ->
                RecipeWithIngredients(
                    recipe = recipe,
                    ingredients = detailsByRecipe[recipe.recipeId].orEmpty()
                )
            }
        }
    }

    // FR-01.2 + FR-01.3 + FR-01.4: Lọc từ khóa + danh mục (gồm "Nấu nhanh" < 20p) ngay từ Room rồi tính Match Score
    fun observeMatchedRecipes(
        query: String,
        category: String?,
        selectedIngredientIds: Set<Int>
    ): Flow<List<MatchedRecipe>> {
        val cleanQuery = query.trim()
        val isQuickFilter = category.equals("Nấu nhanh", ignoreCase = true)
        val categoryParam = if (category.isNullOrBlank() || category == "Tất cả" || isQuickFilter) {
            null
        } else {
            category
        }
        val maxPrepTime = if (isQuickFilter) 20 else null

        return combine(
            recipeDao.observeFilteredRecipes(
                query = cleanQuery,
                category = categoryParam,
                maxPrepTime = maxPrepTime
            ),
            recipeDao.observeAllRecipeIngredientDetails()
        ) { filteredRecipes, allDetails ->
            val detailsByRecipe = allDetails.groupBy { it.recipeId }
            val recipesWithIngredients = filteredRecipes.map { recipe ->
                RecipeWithIngredients(
                    recipe = recipe,
                    ingredients = detailsByRecipe[recipe.recipeId].orEmpty()
                )
            }
            IngredientMatcher.matchAndSort(recipesWithIngredients, selectedIngredientIds)
        }
    }

    fun observeFavoriteRecipes(): Flow<List<RecipeEntity>> =
        recipeDao.observeFavoriteRecipes()

    fun observeRecipeById(recipeId: Int): Flow<RecipeEntity?> =
        recipeDao.observeRecipeById(recipeId)

    fun observeIngredientsForRecipe(recipeId: Int): Flow<List<RecipeIngredientDetail>> =
        recipeDao.observeIngredientsForRecipe(recipeId)

    fun observeAllIngredients(): Flow<List<IngredientEntity>> =
        recipeDao.observeAllIngredients()

    suspend fun toggleFavorite(recipeId: Int, isFavorite: Boolean) {
        recipeDao.updateFavorite(recipeId, isFavorite)
    }
}