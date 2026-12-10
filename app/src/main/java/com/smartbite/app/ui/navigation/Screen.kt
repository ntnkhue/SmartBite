package com.smartbite.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Discover : Screen("discover")
    object MealPlan : Screen("meal_plan")
    object ShoppingList : Screen("shopping_list")
    object FavoritesStats : Screen("favorites_stats")

    object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        fun createRoute(recipeId: Int) = "recipe_detail/$recipeId"
    }

    object PickRecipe : Screen("pick_recipe/{day}/{meal}") {
        fun createRoute(day: Int, meal: String) = "pick_recipe/$day/$meal"
    }
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(
        screen = Screen.Discover,
        label = "Khám phá",
        icon = Icons.Default.Restaurant
    ),
    BottomNavItem(
        screen = Screen.MealPlan,
        label = "Thực đơn",
        icon = Icons.Default.DateRange
    ),
    BottomNavItem(
        screen = Screen.ShoppingList,
        label = "Đi chợ",
        icon = Icons.Default.ShoppingCart
    ),
    BottomNavItem(
        screen = Screen.FavoritesStats,
        label = "Yêu thích",
        icon = Icons.Default.Favorite
    )
)
