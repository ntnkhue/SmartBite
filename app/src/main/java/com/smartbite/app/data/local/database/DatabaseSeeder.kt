package com.smartbite.app.data.local.database

import android.content.Context
import androidx.room.withTransaction
import com.smartbite.app.data.local.entity.IngredientEntity
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientCrossRef
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

object DatabaseSeeder {

    private const val SEED_FILE = "recipes_seed.json"

    suspend fun seedIfEmpty(context: Context, database: SmartBiteDatabase) {
        withContext(Dispatchers.IO) {
            val recipeDao = database.recipeDao()
            if (recipeDao.countRecipes() > 0) return@withContext

            val jsonText = context.assets.open(SEED_FILE).bufferedReader().use { it.readText() }
            val recipesArray = JSONArray(jsonText)

            database.withTransaction {
                if (recipeDao.countRecipes() > 0) return@withTransaction

                for (i in 0 until recipesArray.length()) {
                    val obj = recipesArray.getJSONObject(i)

                    val recipeId = recipeDao.insertRecipe(
                        RecipeEntity(
                            name = obj.getString("name").trim(),
                            description = obj.getString("description").trim(),
                            imageResName = obj.getString("imageResName").trim(),
                            prepTimeMinutes = obj.getInt("prepTimeMinutes"),
                            calories = obj.getInt("calories"),
                            protein = obj.getDouble("protein").toFloat(),
                            carbs = obj.getDouble("carbs").toFloat(),
                            fat = obj.getDouble("fat").toFloat(),
                            category = obj.getString("category").trim(),
                            instructionsJson = obj.getJSONArray("instructions").toString(),
                            isFavorite = false
                        )
                    ).toInt()

                    val ingredientsArray = obj.getJSONArray("ingredients")
                    val crossRefs = mutableListOf<RecipeIngredientCrossRef>()

                    for (j in 0 until ingredientsArray.length()) {
                        val ingObj = ingredientsArray.getJSONObject(j)
                        val ingName = ingObj.getString("name").trim()
                        val ingCategory = ingObj.getString("category").trim()

                        val insertedId = recipeDao.insertIngredient(
                            IngredientEntity(
                                name = ingName,
                                category = ingCategory
                            )
                        )
                        val ingredientId = if (insertedId != -1L) {
                            insertedId.toInt()
                        } else {
                            recipeDao.getIngredientByName(ingName)?.ingredientId ?: continue
                        }

                        crossRefs.add(
                            RecipeIngredientCrossRef(
                                recipeId = recipeId,
                                ingredientId = ingredientId,
                                quantity = ingObj.getDouble("quantity").toFloat(),
                                unit = ingObj.getString("unit").trim().lowercase()
                            )
                        )
                    }

                    if (crossRefs.isNotEmpty()) {
                        recipeDao.insertRecipeIngredients(crossRefs)
                    }
                }
            }
        }
    }
}