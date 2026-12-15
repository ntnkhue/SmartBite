package com.smartbite.app.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.smartbite.app.ui.discover.DiscoverViewModel
import com.smartbite.app.ui.discover.RecipeDetailViewModel
import com.smartbite.app.ui.mealplan.MealPlanViewModel
import com.smartbite.app.ui.mealplan.PickRecipeViewModel
import com.smartbite.app.ui.shopping.ShoppingViewModel
import com.smartbite.app.ui.stats.StatsViewModel

class SmartBiteViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DiscoverViewModel::class.java) -> {
                DiscoverViewModel(
                    recipeRepository = container.recipeRepository,
                    selectedIngredientsStore = container.selectedIngredientsStore
                ) as T
            }
            modelClass.isAssignableFrom(MealPlanViewModel::class.java) -> {
                MealPlanViewModel(
                    mealPlanRepository = container.mealPlanRepository,
                    shoppingRepository = container.shoppingRepository,
                    userPreferences = container.userPreferences
                ) as T
            }
            modelClass.isAssignableFrom(ShoppingViewModel::class.java) -> {
                ShoppingViewModel(container.shoppingRepository) as T
            }
            modelClass.isAssignableFrom(StatsViewModel::class.java) -> {
                StatsViewModel(
                    recipeRepository = container.recipeRepository,
                    mealPlanRepository = container.mealPlanRepository,
                    userPreferences = container.userPreferences
                ) as T
            }
            modelClass.isAssignableFrom(PickRecipeViewModel::class.java) -> {
                PickRecipeViewModel(
                    recipeRepository = container.recipeRepository,
                    mealPlanRepository = container.mealPlanRepository
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    fun createRecipeDetailFactory(recipeId: Int): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(RecipeDetailViewModel::class.java)) {
                    return RecipeDetailViewModel(
                        recipeId = recipeId,
                        recipeRepository = container.recipeRepository,
                        mealPlanRepository = container.mealPlanRepository,
                        selectedIngredientsStore = container.selectedIngredientsStore
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}