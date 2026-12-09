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
            recipeDao.observeAllIngredients(),
            recipeDao.observeAllCrossRefs()
        ) { recipes, ingredients, crossRefs ->
            val ingredientMap = ingredients.associateBy { it.ingredientId }
            val crossRefsByRecipe = crossRefs.groupBy { it.recipeId }

            recipes.map { recipe ->
                val details = crossRefsByRecipe[recipe.recipeId].orEmpty().mapNotNull { ref ->
                    val ing = ingredientMap[ref.ingredientId] ?: return@mapNotNull null
                    RecipeIngredientDetail(
                        recipeId = recipe.recipeId,
                        ingredientId = ing.ingredientId,
                        name = ing.name,
                        category = ing.category,
                        quantity = ref.quantity,
                        unit = ref.unit
                    )
                }
                RecipeWithIngredients(recipe = recipe, ingredients = details)
            }
        }
    }

    fun observeMatchedRecipes(
        query: String,
        category: String?,
        selectedIngredientIds: Set<Int>
    ): Flow<List<MatchedRecipe>> {
        return combine(
            observeAllRecipesWithIngredients()
        ) { (allRecipes) ->
            val cleanQuery = query.trim().lowercase()
            val filtered = allRecipes.filter { item ->
                val matchesQuery = cleanQuery.isEmpty() ||
                        item.recipe.name.lowercase().contains(cleanQuery)
                val matchesCategory = category.isNullOrBlank() ||
                        category == "Tất cả" ||
                        item.recipe.category.equals(category, ignoreCase = true)
                matchesQuery && matchesCategory
            }
            IngredientMatcher.matchAndSort(filtered, selectedIngredientIds)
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