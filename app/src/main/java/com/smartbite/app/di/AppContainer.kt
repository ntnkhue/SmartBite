package com.smartbite.app.di

import android.content.Context
import com.smartbite.app.data.local.database.SmartBiteDatabase
import com.smartbite.app.data.repository.MealPlanRepository
import com.smartbite.app.data.repository.RecipeRepository
import com.smartbite.app.data.repository.ShoppingRepository

class AppContainer(context: Context) {

    val database: SmartBiteDatabase = SmartBiteDatabase.getInstance(context.applicationContext)

    val recipeRepository: RecipeRepository by lazy {
        RecipeRepository(database.recipeDao())
    }

    val mealPlanRepository: MealPlanRepository by lazy {
        MealPlanRepository(database.mealPlanDao())
    }

    val shoppingRepository: ShoppingRepository by lazy {
        ShoppingRepository(
            shoppingDao = database.shoppingDao(),
            mealPlanDao = database.mealPlanDao(),
            recipeDao = database.recipeDao()
        )
    }
}