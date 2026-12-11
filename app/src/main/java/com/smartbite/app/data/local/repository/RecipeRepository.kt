package com.smartbite.app.data.local.repository

import com.smartbite.app.data.local.dao.RecipeDao
import com.smartbite.app.data.local.entity.IngredientEntity
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientDetail
import com.smartbite.app.domain.model.RecipeWithIngredients
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class RecipeRepository(private val recipeDao: RecipeDao) {

    fun observeAllRecipes(): Flow<List<RecipeEntity>> = recipeDao.observeAllRecipes()

    fun observeFavoriteRecipes(): Flow<List<RecipeEntity>> = recipeDao.observeFavoriteRecipes()

    fun observeAllIngredients(): Flow<List<IngredientEntity>> = recipeDao.observeAllIngredients()

    fun observeAllRecipesWithIngredients(): Flow<List<RecipeWithIngredients>> {
        return combine(
            recipeDao.observeAllRecipes(),
            recipeDao.observeAllIngredients(),
            recipeDao.observeAllCrossRefs()
        ) { recipes, ingredients, crossRefs ->
            val ingredientMap = ingredients.associateBy { it.ingredientId }
            val crossRefByRecipe = crossRefs.groupBy { it.recipeId }

            recipes.map { recipe ->
                val details = crossRefByRecipe[recipe.recipeId].orEmpty().mapNotNull { ref ->
                    ingredientMap[ref.ingredientId]?.let { ing ->
                        RecipeIngredientDetail(
                            recipeId = recipe.recipeId,
                            ingredientId = ing.ingredientId,
                            name = ing.name,
                            category = ing.category,
                            quantity = ref.quantity,
                            unit = ref.unit
                        )
                    }
                }
                RecipeWithIngredients(recipe = recipe, ingredients = details)
            }
        }
    }

    suspend fun toggleFavorite(recipeId: Int, isFavorite: Boolean) {
        recipeDao.updateFavorite(recipeId, isFavorite)
    }
}