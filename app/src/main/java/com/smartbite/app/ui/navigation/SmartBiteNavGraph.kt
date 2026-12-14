package com.smartbite.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smartbite.app.di.SmartBiteViewModelFactory
import com.smartbite.app.ui.discover.DiscoverRoute
import com.smartbite.app.ui.discover.DiscoverViewModel
import com.smartbite.app.ui.discover.RecipeDetailRoute
import com.smartbite.app.ui.discover.RecipeDetailViewModel
import com.smartbite.app.ui.mealplan.MealPlanRoute
import com.smartbite.app.ui.mealplan.MealPlanViewModel
import com.smartbite.app.ui.mealplan.PickRecipeRoute
import com.smartbite.app.ui.mealplan.PickRecipeViewModel
import com.smartbite.app.ui.shopping.ShoppingViewModel
import com.smartbite.app.ui.stats.StatsViewModel
import com.smartbite.app.util.SmartBiteFormatters

@Composable
fun SmartBiteNavGraph(
    viewModelFactory: SmartBiteViewModelFactory
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = bottomNavItems.any { it.screen.route == currentRoute }

    // Hàm chuyển giữa 4 tab chính, tránh đè màn hình lên backstack của tab cũ
    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.screen.route,
                            onClick = { navigateToTab(item.screen.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Discover.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Discover.route) {
                val vm: DiscoverViewModel = viewModel(factory = viewModelFactory)
                DiscoverRoute(
                    viewModel = vm,
                    onRecipeClick = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                    }
                )
            }

            composable(Screen.MealPlan.route) {
                val vm: MealPlanViewModel = viewModel(factory = viewModelFactory)
                MealPlanRoute(
                    viewModel = vm,
                    onAddMealClick = { day, meal ->
                        navController.navigate(Screen.PickRecipe.createRoute(day, meal))
                    },
                    onReplaceMealClick = { day, meal, replacePlanId ->
                        navController.navigate(
                            Screen.PickRecipe.createRoute(day, meal, replacePlanId)
                        )
                    },
                    onNavigateToShopping = {
                        navigateToTab(Screen.ShoppingList.route)
                    }
                )
            }

            composable(Screen.ShoppingList.route) {
                val vm: ShoppingViewModel = viewModel(factory = viewModelFactory)
                val state by vm.uiState.collectAsStateWithLifecycle()
                val previewItems = state.uncheckedByCategory.values
                    .flatten()
                    .take(5)
                    .joinToString("\n") {
                        "• ${it.ingredientName}: ${SmartBiteFormatters.formatQuantity(it.quantity)} ${it.unit} (${it.category})"
                    }
                PlaceholderTabScreen(
                    title = "Danh sách đi chợ",
                    subtitle = if (state.totalCount == 0) {
                        "Chưa có nguyên liệu nào. Hãy thêm món vào Thực đơn rồi bấm Tạo danh sách đi chợ."
                    } else {
                        "Tổng ${state.totalCount} mục (${state.checkedCount} đã mua):\n$previewItems"
                    }
                )
            }

            composable(Screen.FavoritesStats.route) {
                val vm: StatsViewModel = viewModel(factory = viewModelFactory)
                val state by vm.uiState.collectAsStateWithLifecycle()
                val favNames = state.favoriteRecipes.joinToString(", ") { it.name }.ifBlank { "Chưa có" }
                PlaceholderTabScreen(
                    title = "Yêu thích & Thống kê",
                    subtitle = "Món yêu thích (${state.favoriteRecipes.size}): $favNames\nCalo TB/ngày: ${state.weeklyAverageCalories} / ${state.dailyCalorieGoal} kcal"
                )
            }

            composable(
                route = Screen.RecipeDetail.route,
                arguments = listOf(navArgument("recipeId") { type = NavType.IntType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getInt("recipeId") ?: return@composable
                val vm: RecipeDetailViewModel = viewModel(
                    factory = viewModelFactory.createRecipeDetailFactory(recipeId)
                )
                RecipeDetailRoute(
                    viewModel = vm,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.PickRecipe.route,
                arguments = listOf(
                    navArgument("day") { type = NavType.IntType },
                    navArgument("meal") { type = NavType.StringType },
                    navArgument("replacePlanId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val day = backStackEntry.arguments?.getInt("day") ?: 1
                val meal = backStackEntry.arguments?.getString("meal") ?: "BREAKFAST"
                val rawReplacePlanId = backStackEntry.arguments?.getInt("replacePlanId") ?: -1
                val replacePlanId = rawReplacePlanId.takeIf { it > 0 }
                val vm: PickRecipeViewModel = viewModel(factory = viewModelFactory)
                PickRecipeRoute(
                    dayOfWeek = day,
                    mealType = meal,
                    replacePlanId = replacePlanId,
                    viewModel = vm,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}