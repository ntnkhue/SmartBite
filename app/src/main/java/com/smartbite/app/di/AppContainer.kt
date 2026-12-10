package com.smartbite.app.di

import android.content.Context
import com.smartbite.app.data.local.UserPreferences
import com.smartbite.app.data.local.database.SmartBiteDatabase
import com.smartbite.app.data.repository.MealPlanRepository
import com.smartbite.app.data.repository.RecipeRepository
import com.smartbite.app.data.repository.ShoppingRepository

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: SmartBiteDatabase = SmartBiteDatabase.getInstance(appContext)

    val userPreferences: UserPreferences by lazy {
        UserPreferences(appContext)
    }

    val selectedIngredientsStore: SelectedIngredientsStore by lazy {
        SelectedIngredientsStore()
    }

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