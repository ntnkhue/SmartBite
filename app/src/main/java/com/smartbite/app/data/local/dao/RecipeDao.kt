package com.smartbite.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.smartbite.app.data.local.entity.IngredientEntity
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientCrossRef
import com.smartbite.app.data.local.entity.RecipeIngredientDetail
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes ORDER BY name ASC")
    fun observeAllRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE isFavorite = 1 ORDER BY name ASC")
    fun observeFavoriteRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE recipeId = :recipeId")
    fun observeRecipeById(recipeId: Int): Flow<RecipeEntity?>

    @Query("SELECT * FROM ingredients ORDER BY category ASC, name ASC")
    fun observeAllIngredients(): Flow<List<IngredientEntity>>

    @Query("SELECT * FROM recipe_ingredients WHERE recipeId = :recipeId")
    fun observeRecipeIngredients(recipeId: Int): Flow<List<RecipeIngredientCrossRef>>

    @Query("SELECT * FROM recipe_ingredients")
    fun observeAllCrossRefs(): Flow<List<RecipeIngredientCrossRef>>

    @Query("SELECT * FROM recipes WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' ORDER BY name ASC")
    fun searchRecipesByName(query: String): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE category = :category ORDER BY name ASC")
    fun observeRecipesByCategory(category: String): Flow<List<RecipeEntity>>

    // FR-01.4: Lọc riêng nhóm "Nấu nhanh" (< 20 phút)
    @Query("SELECT * FROM recipes WHERE prepTimeMinutes < :maxMinutes ORDER BY prepTimeMinutes ASC, name ASC")
    fun observeQuickRecipes(maxMinutes: Int = 20): Flow<List<RecipeEntity>>

    // FR-01.2 + FR-01.4: Lọc kết hợp đồng thời từ khóa + danh mục + thời gian nấu
    @Query(
        """
        SELECT * FROM recipes
        WHERE (:query = '' OR LOWER(name) LIKE '%' || LOWER(:query) || '%')
          AND (:category IS NULL OR :category = '' OR category = :category)
          AND (:maxPrepTime IS NULL OR prepTimeMinutes < :maxPrepTime)
        ORDER BY name ASC
        """
    )
    fun observeFilteredRecipes(
        query: String = "",
        category: String? = null,
        maxPrepTime: Int? = null
    ): Flow<List<RecipeEntity>>

    @Query("UPDATE recipes SET isFavorite = :isFav WHERE recipeId = :id")
    suspend fun updateFavorite(id: Int, isFav: Boolean)

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun countRecipes(): Int

    @Query("SELECT ingredientId FROM ingredients WHERE name = :name LIMIT 1")
    suspend fun findIngredientIdByName(name: String): Int?

    @Query("SELECT * FROM ingredients WHERE name = :name LIMIT 1")
    suspend fun getIngredientByName(name: String): IngredientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIngredient(ingredient: IngredientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRef(crossRef: RecipeIngredientCrossRef)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipeIngredients(crossRefs: List<RecipeIngredientCrossRef>)

    @Query("DELETE FROM recipes WHERE recipeId = :id")
    suspend fun deleteRecipeById(id: Int)

    @Query(
        """
        SELECT ri.recipeId, i.ingredientId, i.name, i.category, ri.quantity, ri.unit
        FROM recipe_ingredients ri
        INNER JOIN ingredients i ON ri.ingredientId = i.ingredientId
        WHERE ri.recipeId = :recipeId
        ORDER BY i.category ASC, i.name ASC
        """
    )
    fun observeIngredientsForRecipe(recipeId: Int): Flow<List<RecipeIngredientDetail>>

    @Query(
        """
        SELECT ri.recipeId, i.ingredientId, i.name, i.category, ri.quantity, ri.unit
        FROM recipe_ingredients ri
        INNER JOIN ingredients i ON ri.ingredientId = i.ingredientId
        """
    )
    suspend fun getAllRecipeIngredientDetails(): List<RecipeIngredientDetail>

    @Query(
        """
        SELECT ri.recipeId, i.ingredientId, i.name, i.category, ri.quantity, ri.unit
        FROM recipe_ingredients ri
        INNER JOIN ingredients i ON ri.ingredientId = i.ingredientId
        """
    )
    fun observeAllRecipeIngredientDetails(): Flow<List<RecipeIngredientDetail>>
}