package com.smartbite.app.ui.mealplan

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartbite.app.data.local.entity.MealPlanEntity
import com.smartbite.app.data.local.entity.MealPlanWithRecipe
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.ui.components.PrimaryPillButton
import com.smartbite.app.ui.components.SmartBiteConfirmDialog
import com.smartbite.app.ui.theme.SmartBiteTheme
import com.smartbite.app.util.SmartBiteFormatters
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val MealSlotOrder = listOf("BREAKFAST", "LUNCH", "DINNER")
private const val MinServings = 1
private const val MaxServings = 10

private data class WeekDayMeta(
    val dayOfWeek: Int,
    val shortLabel: String,
    val dateLabel: String,
    val isToday: Boolean
)

@Composable
fun MealPlanRoute(
    viewModel: MealPlanViewModel,
    onAddMealClick: (dayOfWeek: Int, mealType: String) -> Unit,
    onReplaceMealClick: (dayOfWeek: Int, mealType: String, replacePlanId: Int) -> Unit,
    onNavigateToShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MealPlanScreen(
        uiState = uiState,
        onSelectDay = viewModel::onSelectDay,
        onAddMealClick = onAddMealClick,
        onReplaceMealClick = onReplaceMealClick,
        onUpdateServings = viewModel::onUpdateServings,
        onRemoveMeal = viewModel::onRemoveMeal,
        onClearWeeklyPlan = viewModel::onClearWeeklyPlan,
        onGenerateShoppingList = { onCompleted ->
            viewModel.onGenerateShoppingList(onCompleted)
        },
        onNavigateToShopping = onNavigateToShopping,
        modifier = modifier
    )
}

@Composable
fun MealPlanScreen(
    uiState: MealPlanUiState,
    onSelectDay: (Int) -> Unit,
    onAddMealClick: (dayOfWeek: Int, mealType: String) -> Unit,
    onReplaceMealClick: (dayOfWeek: Int, mealType: String, replacePlanId: Int) -> Unit,
    onUpdateServings: (MealPlanEntity, Int) -> Unit,
    onRemoveMeal: (planId: Int) -> Unit,
    onClearWeeklyPlan: () -> Unit,
    onGenerateShoppingList: (onCompleted: () -> Unit) -> Unit,
    onNavigateToShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearWeekDialog by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val weekDays = remember { buildCurrentWeekDays() }
    val weekRangeLabel = remember { buildCurrentWeekRangeLabel() }
    val selectedDayMeta = remember(weekDays, uiState.selectedDay) {
        weekDays.firstOrNull { it.dayOfWeek == uiState.selectedDay } ?: weekDays.first()
    }
    val plansByMealType = remember(uiState.plansForSelectedDay) {
        uiState.plansForSelectedDay.groupBy { it.mealPlan.mealType.uppercase() }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                MealPlanHeader(
                    hasAnyPlan = uiState.allPlans.isNotEmpty(),
                    onClearWeekClick = { showClearWeekDialog = true }
                )
            }

            item(key = "calorie_overview") {
                DailyCalorieOverviewCard(
                    currentCalories = uiState.selectedDayCalories,
                    goalCalories = uiState.dailyCalorieGoal,
                    selectedDay = uiState.selectedDay
                )
            }

            item(key = "week_selector") {
                WeekDaySelectorSection(
                    weekRangeLabel = weekRangeLabel,
                    weekDays = weekDays,
                    selectedDay = uiState.selectedDay,
                    caloriesByDay = uiState.caloriesByDay,
                    onSelectDay = onSelectDay
                )
            }

            item(key = "selected_day_header") {
                SelectedDayHeaderRow(
                    dayOfWeek = uiState.selectedDay,
                    dateLabel = selectedDayMeta.dateLabel,
                    isToday = selectedDayMeta.isToday,
                    mealCount = uiState.plansForSelectedDay.size
                )
            }

            MealSlotOrder.forEach { mealType ->
                item(key = "slot_$mealType") {
                    val slotItems = plansByMealType[mealType].orEmpty()
                    MealSlotCard(
                        mealType = mealType,
                        items = slotItems,
                        onAddMealClick = { onAddMealClick(uiState.selectedDay, mealType) },
                        onReplaceMealClick = { planId ->
                            onReplaceMealClick(uiState.selectedDay, mealType, planId)
                        },
                        onUpdateServings = onUpdateServings,
                        onRemoveMeal = onRemoveMeal
                    )
                }
            }

            item(key = "shopping_cta") {
                GenerateShoppingSection(
                    totalPlannedMeals = uiState.allPlans.size,
                    onClick = {
                        if (uiState.allPlans.isEmpty()) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Thực đơn tuần đang trống. Hãy thêm món ăn trước nhé!"
                                )
                            }
                        } else {
                            onGenerateShoppingList {
                                onNavigateToShopping()
                            }
                        }
                    }
                )
            }
        }
    }

    if (showClearWeekDialog) {
        SmartBiteConfirmDialog(
            title = "Xóa toàn bộ thực đơn tuần?",
            message = "Tất cả ${uiState.allPlans.size} món ăn đã lên lịch trong tuần sẽ bị xóa và không thể hoàn tác.",
            confirmText = "Xóa toàn bộ",
            dismissText = "Hủy",
            icon = Icons.Outlined.DeleteSweep,
            onConfirm = {
                showClearWeekDialog = false
                onClearWeeklyPlan()
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(message = "Đã xóa toàn bộ thực đơn tuần")
                }
            },
            onDismiss = { showClearWeekDialog = false }
        )
    }
}

@Composable
private fun MealPlanHeader(
    hasAnyPlan: Boolean,
    onClearWeekClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Thực đơn tuần",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 88.dp)
        )

        Surface(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clip(CircleShape)
                .clickable(
                    enabled = hasAnyPlan,
                    role = Role.Button,
                    onClick = onClearWeekClick
                ),
            shape = CircleShape,
            color = if (hasAnyPlan) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = "Xóa toàn bộ tuần",
                    tint = if (hasAnyPlan) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                    },
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Xóa tuần",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasAnyPlan) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                    },
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DailyCalorieOverviewCard(
    currentCalories: Int,
    goalCalories: Int,
    selectedDay: Int,
    modifier: Modifier = Modifier
) {
    val safeGoal = goalCalories.coerceAtLeast(1)
    val rawRatio = currentCalories.toFloat() / safeGoal.toFloat()
    val clampedProgress = rawRatio.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = tween(durationMillis = 500),
        label = "calorie_ring_progress"
    )
    val percentValue = rawRatio * 100f
    val percentText = formatPercent(percentValue)
    val diff = goalCalories - currentCalories

    val statusText = when {
        currentCalories == 0 ->
            "Chưa có món ăn cho ${SmartBiteFormatters.dayOfWeekLabel(selectedDay)}"
        diff > 0 ->
            "Còn ${formatCalories(diff)} kcal đến mục tiêu"
        diff == 0 ->
            "Tuyệt vời! Bạn đã đạt đúng mục tiêu ngày"
        else ->
            "Vượt mục tiêu ${formatCalories(-diff)} kcal"
    }

    val ringTrackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
    val ringActiveColor = MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "NĂNG LƯỢNG NGÀY",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatCalories(currentCalories),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1
                    )
                    Text(
                        text = "/ ${formatCalories(goalCalories)} kcal",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier.size(78.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 7.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = ringTrackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    if (animatedProgress > 0f) {
                        drawArc(
                            color = ringActiveColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }

                Text(
                    text = percentText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun WeekDaySelectorSection(
    weekRangeLabel: String,
    weekDays: List<WeekDayMeta>,
    selectedDay: Int,
    caloriesByDay: Map<Int, Int>,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Lịch tuần",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = weekRangeLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            weekDays.forEach { dayMeta ->
                val isSelected = dayMeta.dayOfWeek == selectedDay
                val hasMeals = (caloriesByDay[dayMeta.dayOfWeek] ?: 0) > 0

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(66.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .clickable(role = Role.Tab) { onSelectDay(dayMeta.dayOfWeek) },
                    shape = RoundedCornerShape(15.dp),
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
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = dayMeta.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            },
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dayMeta.dateLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (hasMeals) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0f)
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDayHeaderRow(
    dayOfWeek: Int,
    dateLabel: String,
    isToday: Boolean,
    mealCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${SmartBiteFormatters.dayOfWeekLabel(dayOfWeek)}, $dateLabel",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = if (isToday) "Hôm nay" else "$mealCount món",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun MealSlotCard(
    mealType: String,
    items: List<MealPlanWithRecipe>,
    onAddMealClick: () -> Unit,
    onReplaceMealClick: (planId: Int) -> Unit,
    onUpdateServings: (MealPlanEntity, Int) -> Unit,
    onRemoveMeal: (planId: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val mealLabel = SmartBiteFormatters.mealTypeLabel(mealType)
    val mealCalories = items.sumOf { it.recipe.calories * it.mealPlan.servings.coerceAtLeast(1) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Slot title + "+ Thêm món" action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = mealLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                    if (mealCalories > 0) {
                        Text(
                            text = "• ${formatCalories(mealCalories)} kcal",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onAddMealClick)
                        .padding(start = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Thêm món",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Thêm món vào $mealLabel",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )

            if (items.isEmpty()) {
                EmptyMealSlotButton(
                    mealLabel = mealLabel,
                    onClick = onAddMealClick
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items.forEachIndexed { index, planWithRecipe ->
                        if (index > 0) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                        }
                        PlannedMealItemRow(
                            item = planWithRecipe,
                            onDecreaseServings = {
                                val next = (planWithRecipe.mealPlan.servings - 1).coerceAtLeast(MinServings)
                                onUpdateServings(planWithRecipe.mealPlan, next)
                            },
                            onIncreaseServings = {
                                val next = (planWithRecipe.mealPlan.servings + 1).coerceAtMost(MaxServings)
                                onUpdateServings(planWithRecipe.mealPlan, next)
                            },
                            onReplaceClick = {
                                onReplaceMealClick(planWithRecipe.mealPlan.planId)
                            },
                            onRemoveClick = {
                                onRemoveMeal(planWithRecipe.mealPlan.planId)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyMealSlotButton(
    mealLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "+ Thêm món cho ${mealLabel.lowercase()}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PlannedMealItemRow(
    item: MealPlanWithRecipe,
    onDecreaseServings: () -> Unit,
    onIncreaseServings: () -> Unit,
    onReplaceClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val servings = item.mealPlan.servings.coerceAtLeast(MinServings)
    val totalCalories = item.recipe.calories * servings

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.recipe.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${formatCalories(totalCalories)} kcal · $servings phần",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        ServingsStepperPill(
            servings = servings,
            onDecrease = onDecreaseServings,
            onIncrease = onIncreaseServings
        )

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                .clickable(role = Role.Button, onClick = onReplaceClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = "Đổi món ${item.recipe.name}",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                .clickable(role = Role.Button, onClick = onRemoveClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Xóa món ${item.recipe.name}",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun ServingsStepperPill(
    servings: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canDecrease = servings > MinServings
    val canIncrease = servings < MaxServings

    Surface(
        modifier = modifier.height(32.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                    .clickable(
                        enabled = canDecrease,
                        role = Role.Button,
                        onClick = onDecrease
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Giảm khẩu phần",
                    tint = if (canDecrease) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    },
                    modifier = Modifier.size(15.dp)
                )
            }

            Text(
                text = servings.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(22.dp)
            )

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
                    .clickable(
                        enabled = canIncrease,
                        role = Role.Button,
                        onClick = onIncrease
                    ),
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
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun GenerateShoppingSection(
    totalPlannedMeals: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        PrimaryPillButton(
            text = "Tạo danh sách đi chợ",
            leadingIcon = Icons.Outlined.ShoppingCart,
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        )
        Text(
            text = if (totalPlannedMeals > 0) {
                "Tổng hợp nguyên liệu từ $totalPlannedMeals món đã xếp trong tuần"
            } else {
                "Hãy thêm món vào thực đơn tuần để tạo danh sách đi chợ"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )
    }
}

private fun buildCurrentWeekDays(): List<WeekDayMeta> {
    val today = LocalDate.now()
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM")
    return (0..6).map { offset ->
        val date = monday.plusDays(offset.toLong())
        val dayIndex = offset + 1
        WeekDayMeta(
            dayOfWeek = dayIndex,
            shortLabel = SmartBiteFormatters.dayOfWeekShortLabel(dayIndex),
            dateLabel = date.format(dateFormatter),
            isToday = date == today
        )
    }
}

private fun buildCurrentWeekRangeLabel(): String {
    val today = LocalDate.now()
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val sunday = monday.plusDays(6)
    return if (monday.month == sunday.month && monday.year == sunday.year) {
        "${monday.dayOfMonth} – ${sunday.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}"
    } else {
        "${monday.format(DateTimeFormatter.ofPattern("dd/MM"))} – ${
            sunday.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        }"
    }
}

private val VietnameseLocale: Locale = Locale.forLanguageTag("vi-VN")

private fun formatCalories(calories: Int): String {
    return NumberFormat.getIntegerInstance(VietnameseLocale).format(calories)
}

private fun formatPercent(percent: Float): String {
    val clamped = percent.coerceAtLeast(0f)
    return if (clamped % 1f == 0f || clamped >= 100f) {
        "${clamped.toInt()}%"
    } else {
        String.format(VietnameseLocale, "%.1f%%", clamped)
    }
}

private val PreviewMealPlans = listOf(
    MealPlanWithRecipe(
        mealPlan = MealPlanEntity(
            planId = 1,
            dayOfWeek = 1,
            mealType = "BREAKFAST",
            recipeId = 1,
            servings = 1
        ),
        recipe = RecipeEntity(
            recipeId = 1,
            name = "Sữa chua yến mạch",
            description = "Bữa sáng thanh nhẹ giàu chất xơ",
            imageResName = "img_banh_mi_trung",
            prepTimeMinutes = 10,
            calories = 420,
            protein = 18f,
            carbs = 58f,
            fat = 10f,
            category = "Sáng",
            instructionsJson = "[]"
        )
    ),
    MealPlanWithRecipe(
        mealPlan = MealPlanEntity(
            planId = 2,
            dayOfWeek = 1,
            mealType = "LUNCH",
            recipeId = 2,
            servings = 2
        ),
        recipe = RecipeEntity(
            recipeId = 2,
            name = "Cơm gạo lứt với gà áp chảo",
            description = "Ức gà áp chảo mềm mọng kèm cơm gạo lứt",
            imageResName = "img_salad_uc_ga",
            prepTimeMinutes = 25,
            calories = 380,
            protein = 35f,
            carbs = 42f,
            fat = 8f,
            category = "Trưa",
            instructionsJson = "[]"
        )
    ),
    MealPlanWithRecipe(
        mealPlan = MealPlanEntity(
            planId = 3,
            dayOfWeek = 1,
            mealType = "DINNER",
            recipeId = 3,
            servings = 1
        ),
        recipe = RecipeEntity(
            recipeId = 3,
            name = "Cá hồi nướng rau củ",
            description = "Cá hồi giàu Omega-3 nướng cùng măng tây",
            imageResName = "img_ca_hoi_ap_chao",
            prepTimeMinutes = 20,
            calories = 650,
            protein = 42f,
            carbs = 24f,
            fat = 26f,
            category = "Tối",
            instructionsJson = "[]"
        )
    )
)

@Preview(
    name = "MealPlan Screen - Populated",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun MealPlanScreenPopulatedPreview() {
    SmartBiteTheme {
        MealPlanScreen(
            uiState = MealPlanUiState(
                selectedDay = 1,
                allPlans = PreviewMealPlans,
                plansForSelectedDay = PreviewMealPlans,
                caloriesByDay = mapOf(
                    1 to 1830,
                    2 to 1450,
                    3 to 0,
                    4 to 1920,
                    5 to 0,
                    6 to 0,
                    7 to 0
                ),
                selectedDayCalories = 1830,
                dailyCalorieGoal = 2000
            ),
            onSelectDay = {},
            onAddMealClick = { _, _ -> },
            onReplaceMealClick = { _, _, _ -> },
            onUpdateServings = { _, _ -> },
            onRemoveMeal = {},
            onClearWeeklyPlan = {},
            onGenerateShoppingList = {},
            onNavigateToShopping = {}
        )
    }
}

@Preview(
    name = "MealPlan Screen - Empty Day",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun MealPlanScreenEmptyPreview() {
    SmartBiteTheme {
        MealPlanScreen(
            uiState = MealPlanUiState(
                selectedDay = 3,
                allPlans = emptyList(),
                plansForSelectedDay = emptyList(),
                caloriesByDay = (1..7).associateWith { 0 },
                selectedDayCalories = 0,
                dailyCalorieGoal = 2000
            ),
            onSelectDay = {},
            onAddMealClick = { _, _ -> },
            onReplaceMealClick = { _, _, _ -> },
            onUpdateServings = { _, _ -> },
            onRemoveMeal = {},
            onClearWeeklyPlan = {},
            onGenerateShoppingList = {},
            onNavigateToShopping = {}
        )
    }
}
