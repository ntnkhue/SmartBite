package com.smartbite.app.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smartbite.app.di.SmartBiteViewModelFactory
import com.smartbite.app.ui.components.SmartBiteBottomBar
import com.smartbite.app.ui.components.SmartBiteNavTab
import com.smartbite.app.ui.discover.DiscoverRoute
import com.smartbite.app.ui.discover.DiscoverViewModel
import com.smartbite.app.ui.discover.RecipeDetailRoute
import com.smartbite.app.ui.discover.RecipeDetailViewModel
import com.smartbite.app.ui.mealplan.MealPlanRoute
import com.smartbite.app.ui.mealplan.MealPlanViewModel
import com.smartbite.app.ui.mealplan.PickRecipeRoute
import com.smartbite.app.ui.mealplan.PickRecipeViewModel
import com.smartbite.app.ui.shopping.ShoppingRoute
import com.smartbite.app.ui.shopping.ShoppingViewModel
import com.smartbite.app.ui.stats.FavoritesAndStatsRoute
import com.smartbite.app.ui.stats.StatsViewModel

@Composable
fun SmartBiteNavGraph(
    viewModelFactory: SmartBiteViewModelFactory
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val selectedTab = when (currentRoute) {
        Screen.Discover.route -> SmartBiteNavTab.HOME
        Screen.MealPlan.route -> SmartBiteNavTab.MEAL_PLAN
        Screen.ShoppingList.route -> SmartBiteNavTab.SHOPPING
        Screen.FavoritesStats.route -> SmartBiteNavTab.PROFILE
        else -> null
    }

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
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (selectedTab != null) {
                SmartBiteBottomBar(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        val targetRoute = when (tab) {
                            SmartBiteNavTab.HOME -> Screen.Discover.route
                            SmartBiteNavTab.MEAL_PLAN -> Screen.MealPlan.route
                            SmartBiteNavTab.SHOPPING -> Screen.ShoppingList.route
                            SmartBiteNavTab.PROFILE -> Screen.FavoritesStats.route
                        }
                        if (targetRoute != currentRoute) {
                            navigateToTab(targetRoute)
                        }
                    },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Discover.route,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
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
                ShoppingRoute(
                    viewModel = vm,
                    onNavigateToMealPlan = {
                        navigateToTab(Screen.MealPlan.route)
                    }
                )
            }

            composable(Screen.FavoritesStats.route) {
                val vm: StatsViewModel = viewModel(factory = viewModelFactory)
                FavoritesAndStatsRoute(
                    viewModel = vm,
                    onRecipeClick = { recipeId ->
                        navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                    },
                    onNavigateToDiscover = {
                        navigateToTab(Screen.Discover.route)
                    },
                    onNavigateToMealPlan = {
                        navigateToTab(Screen.MealPlan.route)
                    }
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