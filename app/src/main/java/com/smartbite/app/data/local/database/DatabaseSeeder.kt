package com.smartbite.app.data.local.database

import android.content.Context
import com.smartbite.app.data.local.entity.IngredientEntity
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientCrossRef
import org.json.JSONArray

object DatabaseSeeder {
    suspend fun seedIfEmpty(context: Context, database: SmartBiteDatabase) {
        val recipeDao = database.recipeDao()
        if (recipeDao.countRecipes() > 0) return

        val jsonText = context.assets.open("recipes_seed.json")
            .bufferedReader()
            .use { it.readText() }

        val recipesArray = JSONArray(jsonText)
        for (i in 0 until recipesArray.length()) {
            val obj = recipesArray.getJSONObject(i)

            val recipeId = recipeDao.insertRecipe(
                RecipeEntity(
                    name = obj.getString("name"),
                    description = obj.getString("description"),
                    imageResName = obj.getString("imageResName"),
                    prepTimeMinutes = obj.getInt("prepTimeMinutes"),
                    calories = obj.getInt("calories"),
                    protein = obj.getDouble("protein").toFloat(),
                    carbs = obj.getDouble("carbs").toFloat(),
                    fat = obj.getDouble("fat").toFloat(),
                    category = obj.getString("category"),
                    instructionsJson = obj.getJSONArray("instructions").toString(),
                    isFavorite = false
                )
            ).toInt()

            val ingredientsArray = obj.getJSONArray("ingredients")
            for (j in 0 until ingredientsArray.length()) {
                val ingObj = ingredientsArray.getJSONObject(j)
                val ingName = ingObj.getString("name").trim()
                val ingCategory = ingObj.getString("category").trim()

                val existingId = recipeDao.findIngredientIdByName(ingName)
                val ingredientId = existingId ?: recipeDao.insertIngredient(
                    IngredientEntity(name = ingName, category = ingCategory)
                ).toInt()

                recipeDao.insertCrossRef(
                    RecipeIngredientCrossRef(
                        recipeId = recipeId,
                        ingredientId = ingredientId,
                        quantity = ingObj.getDouble("quantity").toFloat(),
                        unit = ingObj.getString("unit").trim().lowercase()
                    )
                )
            }
        }
    }
}