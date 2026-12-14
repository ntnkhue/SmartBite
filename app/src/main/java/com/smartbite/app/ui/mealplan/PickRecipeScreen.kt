package com.smartbite.app.ui.mealplan

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.ui.components.CompactRecipeCard
import com.smartbite.app.ui.components.EmptyStateView
import com.smartbite.app.ui.components.PrimaryPillButton
import com.smartbite.app.ui.components.SmartBiteTextField
import com.smartbite.app.ui.theme.SmartBiteTheme
import com.smartbite.app.util.SmartBiteFormatters

private const val MinPickServings = 1
private const val MaxPickServings = 10
private val QuickServingPresets = listOf(1, 2, 3, 4)

@Composable
fun PickRecipeRoute(
    dayOfWeek: Int,
    mealType: String,
    replacePlanId: Int?,
    viewModel: PickRecipeViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PickRecipeScreen(
        dayOfWeek = dayOfWeek,
        mealType = mealType,
        isReplacing = replacePlanId != null,
        uiState = uiState,
        onBackClick = onBackClick,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onToggleFavoritesOnly = viewModel::onToggleFavoritesOnly,
        onToggleFavorite = viewModel::onToggleFavorite,
        onConfirmPick = { recipeId, servings ->
            viewModel.onConfirmPick(
                dayOfWeek = dayOfWeek,
                mealType = mealType,
                recipeId = recipeId,
                servings = servings,
                replacePlanId = replacePlanId,
                onCompleted = onBackClick
            )
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickRecipeScreen(
    dayOfWeek: Int,
    mealType: String,
    isReplacing: Boolean,
    uiState: PickRecipeUiState,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleFavoritesOnly: (Boolean) -> Unit,
    onToggleFavorite: (recipeId: Int, currentFavorite: Boolean) -> Unit,
    onConfirmPick: (recipeId: Int, servings: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var pendingRecipeId by rememberSaveable { mutableStateOf<Int?>(null) }
    val selectedRecipe = remember(uiState.recipes, pendingRecipeId) {
        pendingRecipeId?.let { id -> uiState.recipes.firstOrNull { it.recipeId == id } }
    }

    val dayLabel = SmartBiteFormatters.dayOfWeekLabel(dayOfWeek)
    val mealLabel = SmartBiteFormatters.mealTypeLabel(mealType)
    val hasActiveFilter = uiState.searchQuery.isNotBlank() || uiState.showFavoritesOnly

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PickRecipeTopBar(
                title = if (isReplacing) "Đổi món ăn" else "Chọn món ăn",
                subtitle = "$dayLabel · $mealLabel",
                onBackClick = onBackClick,
                modifier = Modifier.padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 14.dp,
                    bottom = 12.dp
                )
            )

            SmartBiteTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = "Tìm kiếm món ăn...",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Tìm kiếm",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Xóa từ khóa",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) { onSearchQueryChange("") }
                        )
                    }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FavoritesFilterChip(
                    selected = uiState.showFavoritesOnly,
                    onClick = { onToggleFavoritesOnly(!uiState.showFavoritesOnly) }
                )

                Text(
                    text = "${uiState.recipes.size} món",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                uiState.recipes.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyStateView(
                            title = if (uiState.showFavoritesOnly) {
                                "Chưa có món yêu thích phù hợp"
                            } else {
                                "Không tìm thấy món ăn"
                            },
                            description = if (hasActiveFilter) {
                                "Hãy thử từ khóa khác hoặc tắt bộ lọc món yêu thích."
                            } else {
                                "Danh sách món ăn hiện đang trống."
                            },
                            actionLabel = if (hasActiveFilter) "Xóa bộ lọc" else null,
                            onActionClick = if (hasActiveFilter) {
                                {
                                    onSearchQueryChange("")
                                    onToggleFavoritesOnly(false)
                                }
                            } else {
                                null
                            }
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 4.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = uiState.recipes,
                            key = { it.recipeId }
                        ) { recipe ->
                            val imageRes = rememberPickDrawableRes(recipe.imageResName)
                            CompactRecipeCard(
                                title = recipe.name,
                                description = recipe.description,
                                cookTimeText = "${recipe.prepTimeMinutes} phút",
                                difficultyText = recipeDifficultyLabel(recipe.prepTimeMinutes),
                                caloriesText = "${recipe.calories} kcal",
                                isFavorite = recipe.isFavorite,
                                onFavoriteClick = {
                                    onToggleFavorite(recipe.recipeId, recipe.isFavorite)
                                },
                                onClick = {
                                    focusManager.clearFocus()
                                    pendingRecipeId = recipe.recipeId
                                },
                                imageRes = imageRes
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedRecipe != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { pendingRecipeId = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            QuickServingsPickerSheetContent(
                recipe = selectedRecipe,
                targetSlotLabel = "$dayLabel · $mealLabel",
                isReplacing = isReplacing,
                onDismiss = { pendingRecipeId = null },
                onConfirm = { servings ->
                    pendingRecipeId = null
                    onConfirmPick(selectedRecipe.recipeId, servings)
                }
            )
        }
    }
}

@Composable
private fun PickRecipeTopBar(
    title: String,
    subtitle: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .clickable(role = Role.Button, onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Quay lại",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FavoritesFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(role = Role.Checkbox, onClick = onClick),
        shape = CircleShape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Chỉ hiện món yêu thích",
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickServingsPickerSheetContent(
    recipe: RecipeEntity,
    targetSlotLabel: String,
    isReplacing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (servings: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var servings by rememberSaveable(recipe.recipeId) { mutableIntStateOf(1) }
    val imageRes = rememberPickDrawableRes(recipe.imageResName)
    val totalCalories = recipe.calories * servings

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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
                    text = if (isReplacing) "Xác nhận đổi món" else "Chọn số khẩu phần",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = targetSlotLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    .clickable(role = Role.Button, onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Đóng",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Recipe preview summary
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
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
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${recipe.calories} kcal/phần · ${recipe.prepTimeMinutes} phút",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                        maxLines = 1
                    )
                }
            }
        }

        // Quick preset buttons (1..4 phần)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickServingPresets.forEach { preset ->
                val isSelected = servings == preset
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.RadioButton) { servings = preset },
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
                            text = "$preset phần",
                            style = if (isSelected) {
                                MaterialTheme.typography.labelLarge
                            } else {
                                MaterialTheme.typography.labelMedium
                            },
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Fine stepper + total calories
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Tổng năng lượng",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "$totalCalories kcal ($servings khẩu phần)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(44.dp)
                ) {
                    val canDecrease = servings > MinPickServings
                    val canIncrease = servings < MaxPickServings

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp))
                            .clickable(
                                enabled = canDecrease,
                                role = Role.Button
                            ) { servings = (servings - 1).coerceAtLeast(MinPickServings) },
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
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = servings.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(36.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp))
                            .clickable(
                                enabled = canIncrease,
                                role = Role.Button
                            ) { servings = (servings + 1).coerceAtMost(MaxPickServings) },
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
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        PrimaryPillButton(
            text = if (isReplacing) "Xác nhận đổi món" else "Lưu vào thực đơn",
            leadingIcon = Icons.Rounded.Check,
            onClick = { onConfirm(servings) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))
    }
}

private fun recipeDifficultyLabel(prepTimeMinutes: Int): String = when {
    prepTimeMinutes <= 15 -> "Dễ"
    prepTimeMinutes <= 35 -> "Vừa"
    else -> "Khó"
}

@DrawableRes
@Composable
private fun rememberPickDrawableRes(imageResName: String): Int? {
    val context = LocalContext.current
    return remember(imageResName) {
        SmartBiteFormatters.resolveDrawableResId(context, imageResName).takeIf { it != 0 }
    }
}

private val PreviewPickRecipes = listOf(
    RecipeEntity(
        recipeId = 1,
        name = "Bánh mì trứng ốp la",
        description = "Bữa sáng nhanh gọn, giòn rụm kèm rau thơm và tương ớt",
        imageResName = "img_banh_mi_trung",
        prepTimeMinutes = 10,
        calories = 340,
        protein = 16f,
        carbs = 42f,
        fat = 12f,
        category = "Sáng",
        instructionsJson = "[]",
        isFavorite = true
    ),
    RecipeEntity(
        recipeId = 2,
        name = "Salad ức gà áp chảo",
        description = "Ức gà mềm mọng kết hợp rau xanh tươi và sốt mè rang",
        imageResName = "img_salad_uc_ga",
        prepTimeMinutes = 20,
        calories = 380,
        protein = 36f,
        carbs = 18f,
        fat = 14f,
        category = "Trưa",
        instructionsJson = "[]",
        isFavorite = false
    ),
    RecipeEntity(
        recipeId = 3,
        name = "Cá hồi áp chảo măng tây",
        description = "Cá hồi Na Uy giàu Omega-3 nướng áp chảo sốt bơ chanh",
        imageResName = "img_ca_hoi_ap_chao",
        prepTimeMinutes = 25,
        calories = 520,
        protein = 40f,
        carbs = 14f,
        fat = 28f,
        category = "Tối",
        instructionsJson = "[]",
        isFavorite = true
    )
)

@Preview(
    name = "PickRecipe Screen",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun PickRecipeScreenPreview() {
    SmartBiteTheme {
        PickRecipeScreen(
            dayOfWeek = 1,
            mealType = "LUNCH",
            isReplacing = false,
            uiState = PickRecipeUiState(
                searchQuery = "",
                showFavoritesOnly = false,
                recipes = PreviewPickRecipes,
                isLoading = false
            ),
            onBackClick = {},
            onSearchQueryChange = {},
            onToggleFavoritesOnly = {},
            onToggleFavorite = { _, _ -> },
            onConfirmPick = { _, _ -> }
        )
    }
}

@Preview(
    name = "Quick Servings Picker Sheet",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun QuickServingsPickerSheetPreview() {
    SmartBiteTheme {
        QuickServingsPickerSheetContent(
            recipe = PreviewPickRecipes.first(),
            targetSlotLabel = "Thứ 2 · Bữa sáng",
            isReplacing = false,
            onDismiss = {},
            onConfirm = {}
        )
    }
}
