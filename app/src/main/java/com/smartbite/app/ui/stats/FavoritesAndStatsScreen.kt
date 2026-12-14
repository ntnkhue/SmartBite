package com.smartbite.app.ui.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartbite.app.data.local.UserPreferences
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.domain.model.DailyNutrition
import com.smartbite.app.domain.model.MacroSummary
import com.smartbite.app.ui.components.EmptyStateView
import com.smartbite.app.ui.components.GridRecipeCard
import com.smartbite.app.ui.components.PrimaryPillButton
import com.smartbite.app.ui.components.SmartBiteTextField
import com.smartbite.app.ui.theme.SmartBiteTheme
import com.smartbite.app.util.SmartBiteFormatters
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToInt

private const val MinDailyCalorieGoal = 800
private const val MaxDailyCalorieGoal = 6000
private val CalorieGoalPresets = listOf(1500, UserPreferences.DEFAULT_CALORIE_GOAL, 2500)

enum class ProfileSubTab(val label: String) {
    STATS("Thống kê"),
    FAVORITES("Yêu thích")
}

@Composable
fun FavoritesAndStatsRoute(
    viewModel: StatsViewModel,
    onRecipeClick: (Int) -> Unit,
    onNavigateToDiscover: () -> Unit = {},
    onNavigateToMealPlan: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FavoritesAndStatsScreen(
        uiState = uiState,
        onFavoriteSearchQueryChange = viewModel::onFavoriteSearchQueryChange,
        onToggleFavorite = viewModel::onToggleFavorite,
        onUpdateCalorieGoal = viewModel::onUpdateCalorieGoal,
        onRecipeClick = onRecipeClick,
        onNavigateToDiscover = onNavigateToDiscover,
        onNavigateToMealPlan = onNavigateToMealPlan,
        modifier = modifier
    )
}

@Composable
fun FavoritesAndStatsScreen(
    uiState: StatsUiState,
    onFavoriteSearchQueryChange: (String) -> Unit,
    onToggleFavorite: (recipeId: Int, currentFavorite: Boolean) -> Unit,
    onUpdateCalorieGoal: (Int) -> Unit,
    onRecipeClick: (Int) -> Unit,
    onNavigateToDiscover: () -> Unit = {},
    onNavigateToMealPlan: () -> Unit = {},
    modifier: Modifier = Modifier,
    initialTab: ProfileSubTab = ProfileSubTab.STATS
) {
    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }
    var showCalorieGoalDialog by rememberSaveable { mutableStateOf(false) }

    val weekRangeLabel = remember { formatCurrentWeekRange() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ProfileHeader(
            selectedTab = selectedTab,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp)
        )

        ProfilePillTabSwitcher(
            selectedTab = selectedTab,
            favoriteCount = uiState.totalFavoriteCount,
            onTabSelected = { selectedTab = it },
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        when (selectedTab) {
            ProfileSubTab.STATS -> {
                StatsTabContent(
                    uiState = uiState,
                    weekRangeLabel = weekRangeLabel,
                    onEditGoalClick = { showCalorieGoalDialog = true },
                    onNavigateToMealPlan = onNavigateToMealPlan,
                    modifier = Modifier.weight(1f)
                )
            }

            ProfileSubTab.FAVORITES -> {
                FavoritesTabContent(
                    uiState = uiState,
                    onSearchQueryChange = onFavoriteSearchQueryChange,
                    onToggleFavorite = onToggleFavorite,
                    onRecipeClick = onRecipeClick,
                    onNavigateToDiscover = onNavigateToDiscover,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showCalorieGoalDialog) {
        CalorieGoalDialog(
            currentDailyGoal = uiState.dailyCalorieGoal,
            onDismiss = { showCalorieGoalDialog = false },
            onSave = { newGoal ->
                onUpdateCalorieGoal(newGoal)
                showCalorieGoalDialog = false
            }
        )
    }
}

@Composable
private fun ProfileHeader(
    selectedTab: ProfileSubTab,
    modifier: Modifier = Modifier
) {
    val title = when (selectedTab) {
        ProfileSubTab.STATS -> "Hồ sơ của bạn"
        ProfileSubTab.FAVORITES -> "Công thức yêu thích"
    }
    val subtitle = when (selectedTab) {
        ProfileSubTab.STATS -> "Theo dõi lượng Calo dự kiến và cân bằng dinh dưỡng mỗi tuần."
        ProfileSubTab.FAVORITES -> "Lưu giữ những món ăn ngon bạn yêu thích để nấu nhanh bất cứ lúc nào."
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfilePillTabSwitcher(
    selectedTab: ProfileSubTab,
    favoriteCount: Int,
    onTabSelected: (ProfileSubTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ProfileSubTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val containerColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Transparent
                }
                val contentColor = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                }
                val tabLabel = if (tab == ProfileSubTab.FAVORITES && favoriteCount > 0) {
                    "${tab.label} ($favoriteCount)"
                } else {
                    tab.label
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(containerColor)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onTabSelected(tab) }
                        )
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tabLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsTabContent(
    uiState: StatsUiState,
    weekRangeLabel: String,
    onEditGoalClick: () -> Unit,
    onNavigateToMealPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val weeklyTotalCalories = remember(uiState.weeklyNutrition) {
        uiState.weeklyNutrition.sumOf { it.calories }
    }
    val hasWeeklyMeals = weeklyTotalCalories > 0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 4.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "stats_heading") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Tổng quan dinh dưỡng",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Calo dự kiến tuần này",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = weekRangeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        item(key = "weekly_summary_card") {
            WeeklyCalorieSummaryCard(
                weeklyTotalCalories = weeklyTotalCalories,
                dailyAverageCalories = uiState.weeklyAverageCalories,
                dailyCalorieGoal = uiState.dailyCalorieGoal,
                onEditGoalClick = onEditGoalClick
            )
        }

        if (!hasWeeklyMeals) {
            item(key = "stats_empty_state") {
                EmptyStateView(
                    icon = Icons.Outlined.BarChart,
                    title = "Tuần này chưa có món ăn nào",
                    description = "Hãy thêm món vào Thực đơn tuần để xem biểu đồ Calo 7 ngày và cơ cấu Macro của bạn.",
                    actionLabel = "Lập thực đơn tuần",
                    onActionClick = onNavigateToMealPlan
                )
            }
        } else {
            item(key = "daily_calories_chart") {
                WeeklyCaloriesBarChart(
                    weeklyNutrition = uiState.weeklyNutrition,
                    dailyCalorieGoal = uiState.dailyCalorieGoal
                )
            }

            item(key = "macro_breakdown_chart") {
                WeeklyMacroBreakdownChart(
                    macroSummary = uiState.macroSummary
                )
            }
        }
    }
}

@Composable
private fun WeeklyCalorieSummaryCard(
    weeklyTotalCalories: Int,
    dailyAverageCalories: Int,
    dailyCalorieGoal: Int,
    onEditGoalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val weeklyCalorieGoal = dailyCalorieGoal * 7

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colorScheme.primaryContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Nạp trong tuần",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onPrimaryContainer
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1.1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = formatCaloriesThousands(weeklyTotalCalories),
                        style = MaterialTheme.typography.displayMedium,
                        color = colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "kcal tổng",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .width(1.dp)
                        .height(44.dp)
                        .background(colorScheme.onPrimaryContainer.copy(alpha = 0.22f))
                )

                Column(
                    modifier = Modifier.weight(0.9f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = formatCaloriesThousands(dailyAverageCalories),
                        style = MaterialTheme.typography.headlineLarge,
                        color = colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "kcal/ngày (TB)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = colorScheme.onPrimaryContainer.copy(alpha = 0.22f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Mục tiêu calo",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "${formatCaloriesThousands(dailyCalorieGoal)} kcal/ngày · ${formatCaloriesThousands(weeklyCalorieGoal)} kcal/tuần",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    shape = CircleShape,
                    color = colorScheme.surface,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClick = onEditGoalClick
                        )
                ) {
                    Text(
                        text = "Sửa mục tiêu",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoritesTabContent(
    uiState: StatsUiState,
    onSearchQueryChange: (String) -> Unit,
    onToggleFavorite: (recipeId: Int, currentFavorite: Boolean) -> Unit,
    onRecipeClick: (Int) -> Unit,
    onNavigateToDiscover: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        if (uiState.totalFavoriteCount > 0) {
            SmartBiteTextField(
                value = uiState.favoriteSearchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = "Tìm kiếm trong món đã lưu...",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = if (uiState.favoriteSearchQuery.isNotEmpty()) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Xóa tìm kiếm",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                            modifier = Modifier
                                .size(18.dp)
                                .clickable(
                                    role = Role.Button,
                                    onClick = { onSearchQueryChange("") }
                                )
                        )
                    }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            val countText = if (uiState.favoriteSearchQuery.isBlank()) {
                "${uiState.totalFavoriteCount} món đã lưu"
            } else {
                "Tìm thấy ${uiState.favoriteRecipes.size} / ${uiState.totalFavoriteCount} món"
            }
            Text(
                text = countText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        when {
            uiState.totalFavoriteCount == 0 -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        icon = Icons.Outlined.FavoriteBorder,
                        title = "Chưa có món ăn yêu thích",
                        description = "Nhấn biểu tượng trái tim trên món ăn để lưu lại và xem nhanh tại đây.",
                        actionLabel = "Khám phá món ăn",
                        onActionClick = onNavigateToDiscover
                    )
                }
            }

            uiState.favoriteRecipes.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        icon = Icons.Outlined.SearchOff,
                        title = "Không tìm thấy món phù hợp",
                        description = "Không có món yêu thích nào khớp với \"${uiState.favoriteSearchQuery.trim()}\".",
                        actionLabel = "Xóa tìm kiếm",
                        onActionClick = { onSearchQueryChange("") }
                    )
                }
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 4.dp,
                        bottom = 28.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        items = uiState.favoriteRecipes,
                        key = { it.recipeId }
                    ) { recipe ->
                        val imageRes = remember(recipe.imageResName) {
                            SmartBiteFormatters
                                .resolveDrawableResId(context, recipe.imageResName)
                                .takeIf { it != 0 }
                        }

                        GridRecipeCard(
                            title = recipe.name,
                            subtitle = recipe.description,
                            cookTimeText = "${recipe.prepTimeMinutes} phút",
                            caloriesText = "${recipe.calories} kcal",
                            isFavorite = recipe.isFavorite,
                            onFavoriteClick = {
                                onToggleFavorite(recipe.recipeId, recipe.isFavorite)
                            },
                            onClick = { onRecipeClick(recipe.recipeId) },
                            imageRes = imageRes
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalorieGoalDialog(
    currentDailyGoal: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            CalorieGoalDialogCard(
                currentDailyGoal = currentDailyGoal,
                onDismiss = onDismiss,
                onSave = onSave
            )
        }
    }
}

@Composable
private fun CalorieGoalDialogCard(
    currentDailyGoal: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    var dailyText by rememberSaveable(currentDailyGoal) {
        mutableStateOf(currentDailyGoal.toString())
    }
    var weeklyText by rememberSaveable(currentDailyGoal) {
        mutableStateOf((currentDailyGoal * 7).toString())
    }

    val parsedDaily = dailyText.toIntOrNull()
    val isValid = parsedDaily != null && parsedDaily in MinDailyCalorieGoal..MaxDailyCalorieGoal

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = colorScheme.background,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sheet-like handle bar matching Figma
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colorScheme.onBackground.copy(alpha = 0.22f))
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Sửa mục tiêu calo",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "Nhập mục tiêu theo ngày, theo tuần hoặc cả hai.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onBackground.copy(alpha = 0.78f)
                )
            }

            // Quick presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalorieGoalPresets.forEach { preset ->
                    val isSelected = parsedDaily == preset
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable(role = Role.RadioButton) {
                                dailyText = preset.toString()
                                weeklyText = (preset * 7).toString()
                            },
                        shape = CircleShape,
                        color = if (isSelected) {
                            colorScheme.primary
                        } else {
                            colorScheme.primaryContainer.copy(alpha = 0.65f)
                        }
                    ) {
                        Text(
                            text = "${formatCaloriesThousands(preset)} kcal",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) {
                                colorScheme.onPrimary
                            } else {
                                colorScheme.onPrimaryContainer
                            },
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 8.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CalorieGoalInputField(
                    label = "Theo ngày",
                    value = dailyText,
                    unitLabel = "kcal/ngày",
                    onValueChange = { raw ->
                        val digitsOnly = raw.filter { it.isDigit() }.take(4)
                        dailyText = digitsOnly
                        val dailyVal = digitsOnly.toIntOrNull()
                        weeklyText = if (dailyVal != null) (dailyVal * 7).toString() else ""
                    }
                )

                CalorieGoalInputField(
                    label = "Theo tuần",
                    value = weeklyText,
                    unitLabel = "kcal/tuần",
                    onValueChange = { raw ->
                        val digitsOnly = raw.filter { it.isDigit() }.take(5)
                        weeklyText = digitsOnly
                        val weeklyVal = digitsOnly.toIntOrNull()
                        dailyText = if (weeklyVal != null) {
                            (weeklyVal / 7f).roundToInt().toString()
                        } else {
                            ""
                        }
                    }
                )
            }

            Text(
                text = if (isValid) {
                    "Gợi ý phổ biến: ${formatCaloriesThousands(UserPreferences.DEFAULT_CALORIE_GOAL)} kcal/ngày."
                } else {
                    "Vui lòng nhập mục tiêu ngày từ ${formatCaloriesThousands(MinDailyCalorieGoal)} đến ${formatCaloriesThousands(MaxDailyCalorieGoal)} kcal."
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (isValid) {
                    colorScheme.onBackground.copy(alpha = 0.68f)
                } else {
                    colorScheme.primary
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(45.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onDismiss),
                    shape = CircleShape,
                    color = colorScheme.surface,
                    border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.22f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Hủy",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                    }
                }

                PrimaryPillButton(
                    text = "Lưu mục tiêu",
                    enabled = isValid,
                    onClick = {
                        parsedDaily?.let { onSave(it) }
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CalorieGoalInputField(
    label: String,
    value: String,
    unitLabel: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
            color = colorScheme.onBackground
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = colorScheme.surface,
            border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.32f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(colorScheme.primary),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        if (value.isEmpty()) {
                            Text(
                                text = "0",
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.onSurface.copy(alpha = 0.35f)
                            )
                        }
                        innerTextField()
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = unitLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }
        }
    }
}

private fun formatCurrentWeekRange(): String {
    val today = LocalDate.now()
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val sunday = monday.plusDays(6)
    return if (monday.monthValue == sunday.monthValue) {
        "${monday.dayOfMonth}–${sunday.dayOfMonth}/${sunday.monthValue}"
    } else {
        "${monday.dayOfMonth}/${monday.monthValue}–${sunday.dayOfMonth}/${sunday.monthValue}"
    }
}

private fun sampleStatsUiState(): StatsUiState {
    val weekly = listOf(
        DailyNutrition(dayOfWeek = 1, calories = 1740, protein = 95f, carbs = 210f, fat = 55f),
        DailyNutrition(dayOfWeek = 2, calories = 1890, protein = 110f, carbs = 230f, fat = 58f),
        DailyNutrition(dayOfWeek = 3, calories = 1660, protein = 92f, carbs = 195f, fat = 52f),
        DailyNutrition(dayOfWeek = 4, calories = 2020, protein = 120f, carbs = 245f, fat = 62f),
        DailyNutrition(dayOfWeek = 5, calories = 1850, protein = 105f, carbs = 220f, fat = 60f),
        DailyNutrition(dayOfWeek = 6, calories = 2130, protein = 125f, carbs = 260f, fat = 65f),
        DailyNutrition(dayOfWeek = 7, calories = 1550, protein = 88f, carbs = 185f, fat = 48f)
    )
    val favorites = listOf(
        RecipeEntity(
            recipeId = 1,
            name = "Salad ức gà",
            description = "Ức gà áp chảo mềm ngọt cùng rau củ tươi",
            imageResName = "img_salad_uc_ga",
            prepTimeMinutes = 15,
            calories = 310,
            protein = 32f,
            carbs = 18f,
            fat = 10f,
            category = "Bữa trưa",
            instructionsJson = "[]",
            isFavorite = true
        ),
        RecipeEntity(
            recipeId = 2,
            name = "Cá hồi áp chảo",
            description = "Cá hồi giòn da sốt bơ tỏi đậm đà",
            imageResName = "img_ca_hoi_ap_chao",
            prepTimeMinutes = 20,
            calories = 420,
            protein = 34f,
            carbs = 12f,
            fat = 24f,
            category = "Bữa tối",
            instructionsJson = "[]",
            isFavorite = true
        ),
        RecipeEntity(
            recipeId = 3,
            name = "Phở bò tái chín",
            description = "Nước dùng ninh xương đậm vị quế hồi",
            imageResName = "img_pho_bo",
            prepTimeMinutes = 45,
            calories = 520,
            protein = 28f,
            carbs = 65f,
            fat = 14f,
            category = "Bữa sáng",
            instructionsJson = "[]",
            isFavorite = true
        ),
        RecipeEntity(
            recipeId = 4,
            name = "Bánh mì trứng ốp la",
            description = "Bữa sáng nhanh gọn giòn rụm",
            imageResName = "img_banh_mi_trung",
            prepTimeMinutes = 10,
            calories = 340,
            protein = 15f,
            carbs = 38f,
            fat = 13f,
            category = "Bữa sáng",
            instructionsJson = "[]",
            isFavorite = true
        )
    )
    return StatsUiState(
        favoriteSearchQuery = "",
        favoriteRecipes = favorites,
        totalFavoriteCount = favorites.size,
        weeklyNutrition = weekly,
        macroSummary = MacroSummary(
            totalProtein = 735f,
            totalCarbs = 1545f,
            totalFat = 400f
        ),
        dailyCalorieGoal = UserPreferences.DEFAULT_CALORIE_GOAL,
        weeklyAverageCalories = 1834
    )
}

@Preview(
    name = "Stats Tab - Populated",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun FavoritesAndStatsScreenStatsPreview() {
    SmartBiteTheme {
        FavoritesAndStatsScreen(
            uiState = sampleStatsUiState(),
            onFavoriteSearchQueryChange = {},
            onToggleFavorite = { _, _ -> },
            onUpdateCalorieGoal = {},
            onRecipeClick = {},
            initialTab = ProfileSubTab.STATS
        )
    }
}

@Preview(
    name = "Stats Tab - Empty",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun FavoritesAndStatsScreenEmptyStatsPreview() {
    SmartBiteTheme {
        FavoritesAndStatsScreen(
            uiState = StatsUiState(),
            onFavoriteSearchQueryChange = {},
            onToggleFavorite = { _, _ -> },
            onUpdateCalorieGoal = {},
            onRecipeClick = {},
            initialTab = ProfileSubTab.STATS
        )
    }
}

@Preview(
    name = "Favorites Tab - Populated",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun FavoritesAndStatsScreenFavoritesPreview() {
    SmartBiteTheme {
        FavoritesAndStatsScreen(
            uiState = sampleStatsUiState(),
            onFavoriteSearchQueryChange = {},
            onToggleFavorite = { _, _ -> },
            onUpdateCalorieGoal = {},
            onRecipeClick = {},
            initialTab = ProfileSubTab.FAVORITES
        )
    }
}

@Preview(
    name = "Calorie Goal Dialog",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun CalorieGoalDialogPreview() {
    SmartBiteTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            CalorieGoalDialogCard(
                currentDailyGoal = UserPreferences.DEFAULT_CALORIE_GOAL,
                onDismiss = {},
                onSave = {}
            )
        }
    }
}
