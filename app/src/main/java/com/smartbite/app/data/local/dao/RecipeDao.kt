package com.smartbite.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.smartbite.app.data.local.entity.IngredientEntity
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes ORDER BY name ASC")
    fun observeAllRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE isFavorite = 1 ORDER BY name ASC")
    fun observeFavoriteRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE recipeId = :recipeId")
    fun observeRecipeById(recipeId: Int): Flow<RecipeEntity?>

    @Query("SELECT * FROM ingredients ORDER BY name ASC")
    fun observeAllIngredients(): Flow<List<IngredientEntity>>

    @Query("SELECT * FROM recipe_ingredients WHERE recipeId = :recipeId")
    fun observeRecipeIngredients(recipeId: Int): Flow<List<RecipeIngredientCrossRef>>

    @Query("SELECT * FROM recipe_ingredients")
    fun observeAllCrossRefs(): Flow<List<RecipeIngredientCrossRef>>

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun countRecipes(): Int

    @Query("SELECT ingredientId FROM ingredients WHERE name = :name LIMIT 1")
    suspend fun findIngredientIdByName(name: String): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIngredient(ingredient: IngredientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRef(crossRef: RecipeIngredientCrossRef)

    @Query("UPDATE recipes SET isFavorite = :isFav WHERE recipeId = :id")
    suspend fun updateFavorite(id: Int, isFav: Boolean)

    @Query("DELETE FROM recipes WHERE recipeId = :id")
    suspend fun deleteRecipeById(id: Int)
}