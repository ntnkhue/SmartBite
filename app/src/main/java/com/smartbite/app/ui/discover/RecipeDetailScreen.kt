package com.smartbite.app.ui.discover

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientDetail
import com.smartbite.app.ui.components.EmptyStateView
import com.smartbite.app.ui.components.FavoriteCircleButton
import com.smartbite.app.ui.components.PrimaryPillButton
import com.smartbite.app.ui.theme.SmartBiteTheme
import com.smartbite.app.util.SmartBiteFormatters
import kotlinx.coroutines.launch

private data class MealTypeOption(
    val value: String,
    val shortLabel: String
)

private val MealTypeOptions = listOf(
    MealTypeOption(value = "BREAKFAST", shortLabel = "Sáng"),
    MealTypeOption(value = "LUNCH", shortLabel = "Trưa"),
    MealTypeOption(value = "DINNER", shortLabel = "Tối")
)

private const val MinServings = 1
private const val MaxServings = 10

@Composable
fun RecipeDetailRoute(
    viewModel: RecipeDetailViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RecipeDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onToggleFavorite = viewModel::onToggleFavorite,
        onAddToMealPlan = viewModel::onAddToMealPlan,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    uiState: RecipeDetailUiState,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToMealPlan: (dayOfWeek: Int, mealType: String, servings: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddToMealPlanSheet by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val recipe = uiState.recipe

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            recipe == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        title = "Không tìm thấy công thức",
                        description = "Món ăn này có thể đã bị xóa hoặc không tồn tại.",
                        actionLabel = "Quay lại",
                        onActionClick = onBackClick
                    )
                }
            }

            else -> {
                val ownedCount = remember(uiState.ingredients, uiState.selectedIngredientIds) {
                    uiState.ingredients.count { uiState.isIngredientOwned(it.ingredientId) }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item(key = "hero_header") {
                        RecipeHeroHeader(
                            recipe = recipe,
                            onBackClick = onBackClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }

                    item(key = "add_meal_plan_cta") {
                        PrimaryPillButton(
                            text = "Thêm vào thực đơn",
                            leadingIcon = Icons.Rounded.CalendarMonth,
                            onClick = { showAddToMealPlanSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                    }

                    item(key = "nutrition_summary") {
                        RecipeNutritionAndDetailsSection(
                            recipe = recipe,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }

                    item(key = "ingredients_header") {
                        IngredientsSectionHeader(
                            totalCount = uiState.ingredients.size,
                            ownedCount = ownedCount,
                            hasSelectedIngredients = uiState.selectedIngredientIds.isNotEmpty(),
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }

                    itemsIndexed(
                        items = uiState.ingredients,
                        key = { _, item -> item.ingredientId }
                    ) { _, ingredient ->
                        IngredientDetailRow(
                            ingredient = ingredient,
                            isOwned = uiState.isIngredientOwned(ingredient.ingredientId),
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }

                    if (uiState.instructions.isNotEmpty()) {
                        item(key = "steps_header") {
                            Text(
                                text = "${uiState.instructions.size} bước thực hiện",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }

                        itemsIndexed(
                            items = uiState.instructions,
                            key = { index, _ -> "step_$index" }
                        ) { index, stepText ->
                            CookingStepCard(
                                stepNumber = index + 1,
                                instruction = stepText,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddToMealPlanSheet && recipe != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAddToMealPlanSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
        ) {
            AddToMealPlanSheetContent(
                recipe = recipe,
                onDismiss = { showAddToMealPlanSheet = false },
                onConfirm = { dayOfWeek, mealType, servings ->
                    onAddToMealPlan(dayOfWeek, mealType, servings)
                    showAddToMealPlanSheet = false
                    val dayLabel = SmartBiteFormatters.dayOfWeekLabel(dayOfWeek)
                    val mealLabel = SmartBiteFormatters.mealTypeLabel(mealType)
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            message = "Đã thêm ${recipe.name} vào $dayLabel · $mealLabel ($servings phần)"
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun RecipeHeroHeader(
    recipe: RecipeEntity,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageRes = rememberDetailDrawableRes(recipe.imageResName)
    val bannerShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = bannerShape,
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
            ) {
                if (imageRes != null) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = recipe.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Restaurant,
                            contentDescription = recipe.name,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                }

                // Subtle top scrim for Back and Favorite visibility
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.42f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Top-left Back & Top-right Favorite buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onBackClick)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    FavoriteCircleButton(
                        isFavorite = recipe.isFavorite,
                        onClick = onToggleFavorite,
                        size = 40.dp
                    )
                }

                // Category badge at bottom-left of hero image
                if (recipe.category.isNotBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 12.dp)
                    ) {
                        Text(
                            text = recipe.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Red-pink bottom title bar matching Figma 3.3
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${recipe.calories} kcal",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${recipe.prepTimeMinutes} phút",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeNutritionAndDetailsSection(
    recipe: RecipeEntity,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Chi tiết & Dinh dưỡng",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${recipe.prepTimeMinutes} phút",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        if (recipe.description.isNotBlank()) {
            Text(
                text = recipe.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NutritionMetricCard(
                label = "Calo",
                value = "${recipe.calories}",
                unit = "kcal",
                highlighted = true,
                modifier = Modifier.weight(1f)
            )
            NutritionMetricCard(
                label = "Protein",
                value = SmartBiteFormatters.formatQuantity(recipe.protein),
                unit = "g",
                highlighted = false,
                modifier = Modifier.weight(1f)
            )
            NutritionMetricCard(
                label = "Carbs",
                value = SmartBiteFormatters.formatQuantity(recipe.carbs),
                unit = "g",
                highlighted = false,
                modifier = Modifier.weight(1f)
            )
            NutritionMetricCard(
                label = "Fat",
                value = SmartBiteFormatters.formatQuantity(recipe.fat),
                unit = "g",
                highlighted = false,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NutritionMetricCard(
    label: String,
    value: String,
    unit: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    val containerColor = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (highlighted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val valueColor = if (highlighted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = valueColor,
                maxLines = 1
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun IngredientsSectionHeader(
    totalCount: Int,
    ownedCount: Int,
    hasSelectedIngredients: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Nguyên liệu",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Surface(
            shape = CircleShape,
            color = if (hasSelectedIngredients) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = if (hasSelectedIngredients) {
                null
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            }
        ) {
            Text(
                text = if (hasSelectedIngredients) {
                    "Đã có $ownedCount/$totalCount"
                } else {
                    "$totalCount nguyên liệu"
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (hasSelectedIngredients) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.secondary
                },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun IngredientDetailRow(
    ingredient: RecipeIngredientDetail,
    isOwned: Boolean,
    modifier: Modifier = Modifier
) {
    val containerColor = if (isOwned) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (isOwned) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val icon = if (isOwned) {
        Icons.Rounded.CheckCircle
    } else {
        Icons.Outlined.RadioButtonUnchecked
    }
    val iconTint = if (isOwned) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }
    val quantityText = "${SmartBiteFormatters.formatQuantity(ingredient.quantity)} ${ingredient.unit}".trim()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = if (isOwned) "Đã có nguyên liệu" else "Còn thiếu nguyên liệu",
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = ingredient.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = quantityText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isOwned) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                    }
                )
            }

            Surface(
                shape = CircleShape,
                color = if (isOwned) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                }
            ) {
                Text(
                    text = if (isOwned) "Đã có" else "Còn thiếu",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOwned) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.secondary
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun CookingStepCard(
    stepNumber: Int,
    instruction: String,
    modifier: Modifier = Modifier
) {
    val isOddStep = stepNumber % 2 == 1
    val containerColor = if (isOddStep) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
    }
    val badgeColor = if (isOddStep) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }
    val badgeTextColor = if (isOddStep) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = badgeTextColor
                )
            }

            Text(
                text = instruction,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AddToMealPlanSheetContent(
    recipe: RecipeEntity,
    onDismiss: () -> Unit,
    onConfirm: (dayOfWeek: Int, mealType: String, servings: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDay by rememberSaveable { mutableIntStateOf(1) }
    var selectedMealType by rememberSaveable { mutableStateOf("LUNCH") }
    var servings by rememberSaveable { mutableIntStateOf(1) }
    val imageRes = rememberDetailDrawableRes(recipe.imageResName)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header row matching Figma 3.4
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Thêm vào thực đơn",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onDismiss)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Đóng",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Selected recipe summary card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageRes != null) {
                        Image(
                            painter = painterResource(id = imageRes),
                            contentDescription = recipe.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Restaurant,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = recipe.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${recipe.calories} kcal · ${recipe.prepTimeMinutes} phút",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                        maxLines = 1
                    )
                }
            }
        }

        // Day selector (T2 - CN)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Chọn thứ",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..7).forEach { day ->
                    val isSelected = selectedDay == day
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.RadioButton) { selectedDay = day },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = SmartBiteFormatters.dayOfWeekShortLabel(day),
                                style = if (isSelected) {
                                    MaterialTheme.typography.labelLarge
                                } else {
                                    MaterialTheme.typography.labelMedium
                                },
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Meal type selector (Sáng / Trưa / Tối)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Chọn bữa",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MealTypeOptions.forEach { option ->
                    val isSelected = selectedMealType == option.value
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.RadioButton) { selectedMealType = option.value },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = option.shortLabel,
                                style = if (isSelected) {
                                    MaterialTheme.typography.labelLarge
                                } else {
                                    MaterialTheme.typography.titleSmall
                                },
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Servings stepper
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Khẩu phần",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Số phần ăn (${recipe.calories * servings} kcal)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(46.dp)
                ) {
                    val canDecrease = servings > MinServings
                    val canIncrease = servings < MaxServings

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                            .clickable(
                                enabled = canDecrease,
                                role = Role.Button
                            ) { servings = (servings - 1).coerceAtLeast(MinServings) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Giảm khẩu phần",
                            tint = if (canDecrease) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = servings.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(40.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                            .clickable(
                                enabled = canIncrease,
                                role = Role.Button
                            ) { servings = (servings + 1).coerceAtMost(MaxServings) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tăng khẩu phần",
                            tint = if (canIncrease) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(
            text = "${SmartBiteFormatters.dayOfWeekLabel(selectedDay)}  ·  " +
                "${SmartBiteFormatters.mealTypeLabel(selectedMealType)}  ·  $servings phần",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        PrimaryPillButton(
            text = "Xác nhận",
            onClick = { onConfirm(selectedDay, selectedMealType, servings) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun rememberDetailDrawableRes(imageResName: String): Int? {
    val context = LocalContext.current
    return remember(imageResName) {
        SmartBiteFormatters.resolveDrawableResId(context, imageResName)
            .takeIf { it != 0 }
    }
}

private fun sampleDetailRecipe(): RecipeEntity = RecipeEntity(
    recipeId = 1,
    name = "Salad ức gà áp chảo",
    description = "Ức gà áp chảo mềm mọng kết hợp rau xà lách giòn ngọt, cà chua bi và sốt dầu ô liu chanh tươi thanh mát.",
    imageResName = "img_salad_uc_ga",
    prepTimeMinutes = 15,
    calories = 320,
    protein = 38.5f,
    carbs = 14f,
    fat = 11.5f,
    category = "Healthy",
    instructionsJson = "[]",
    isFavorite = true
)

private fun sampleDetailIngredients(): List<RecipeIngredientDetail> = listOf(
    RecipeIngredientDetail(
        recipeId = 1,
        ingredientId = 1,
        name = "Ức gà",
        category = "Thịt cá",
        quantity = 180f,
        unit = "g"
    ),
    RecipeIngredientDetail(
        recipeId = 1,
        ingredientId = 2,
        name = "Cà chua bi",
        category = "Rau củ",
        quantity = 100f,
        unit = "g"
    ),
    RecipeIngredientDetail(
        recipeId = 1,
        ingredientId = 3,
        name = "Xà lách",
        category = "Rau củ",
        quantity = 120f,
        unit = "g"
    ),
    RecipeIngredientDetail(
        recipeId = 1,
        ingredientId = 4,
        name = "Dầu ô liu",
        category = "Gia vị",
        quantity = 1.5f,
        unit = "muỗng"
    )
)

private fun sampleDetailInstructions(): List<String> = listOf(
    "Ướp ức gà với muối, tiêu và tỏi băm trong 10 phút cho thấm vị.",
    "Làm nóng chảo với dầu ô liu, áp chảo ức gà vàng đều hai mặt rồi thái lát vừa ăn.",
    "Rửa sạch rau xà lách và cà chua bi, trộn đều với nước sốt rồi xếp ức gà lên trên."
)

@Preview(
    name = "Recipe Detail Screen",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun RecipeDetailScreenPreview() {
    SmartBiteTheme {
        RecipeDetailScreen(
            uiState = RecipeDetailUiState(
                recipe = sampleDetailRecipe(),
                ingredients = sampleDetailIngredients(),
                selectedIngredientIds = setOf(1, 4),
                instructions = sampleDetailInstructions(),
                isLoading = false
            ),
            onBackClick = {},
            onToggleFavorite = {},
            onAddToMealPlan = { _, _, _ -> }
        )
    }
}

@Preview(
    name = "Add To Meal Plan BottomSheet",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun AddToMealPlanSheetPreview() {
    SmartBiteTheme {
        AddToMealPlanSheetContent(
            recipe = sampleDetailRecipe(),
            onDismiss = {},
            onConfirm = { _, _, _ -> }
        )
    }
}
