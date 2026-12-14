package com.smartbite.app.ui.discover

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartbite.app.data.local.entity.IngredientEntity
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.domain.model.MatchedRecipe
import com.smartbite.app.ui.components.CategoryChip
import com.smartbite.app.ui.components.EmptyStateView
import com.smartbite.app.ui.components.FeaturedRecipeCard
import com.smartbite.app.ui.components.GridRecipeCard
import com.smartbite.app.ui.components.IngredientChip
import com.smartbite.app.ui.components.PrimaryPillButton
import com.smartbite.app.ui.components.SmartBiteTextField
import com.smartbite.app.ui.components.SoftPinkPillButton
import com.smartbite.app.ui.theme.SmartBiteTheme
import com.smartbite.app.util.SmartBiteFormatters

private val BottomBarSafePadding = 112.dp
private val IngredientCategoryOrder = listOf("Thịt cá", "Rau củ", "Gia vị", "Khác")

@Composable
fun DiscoverRoute(
    viewModel: DiscoverViewModel,
    onRecipeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DiscoverScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onCategorySelected = viewModel::onCategorySelected,
        onToggleIngredient = viewModel::onToggleIngredient,
        onClearFilters = viewModel::onClearFilters,
        onToggleFavorite = viewModel::onToggleFavorite,
        onRecipeClick = onRecipeClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    uiState: DiscoverUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onToggleIngredient: (Int) -> Unit,
    onClearFilters: () -> Unit,
    onToggleFavorite: (recipeId: Int, currentFavorite: Boolean) -> Unit,
    onRecipeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showIngredientSheet by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val isFilteringByIngredients = uiState.selectedIngredientIds.isNotEmpty()
    val hasActiveFilters = uiState.searchQuery.isNotBlank() ||
        uiState.selectedCategory != "Tất cả" ||
        isFilteringByIngredients

    val selectedIngredients = remember(uiState.allIngredients, uiState.selectedIngredientIds) {
        uiState.allIngredients.filter { it.ingredientId in uiState.selectedIngredientIds }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        DiscoverHeader(
            selectedIngredientCount = uiState.selectedIngredientIds.size,
            onOpenIngredientFilter = { showIngredientSheet = true },
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp)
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

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(uiState.categories, key = { it }) { category ->
                CategoryChip(
                    label = category,
                    selected = uiState.selectedCategory == category,
                    onClick = { onCategorySelected(category) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        IngredientFilterActionRow(
            selectedCount = uiState.selectedIngredientIds.size,
            hasActiveFilters = hasActiveFilters,
            onOpenIngredientFilter = { showIngredientSheet = true },
            onClearFilters = onClearFilters,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        if (selectedIngredients.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(selectedIngredients, key = { it.ingredientId }) { ingredient ->
                    IngredientChip(
                        label = ingredient.name,
                        selected = true,
                        onClick = { onToggleIngredient(ingredient.ingredientId) },
                        onRemove = { onToggleIngredient(ingredient.ingredientId) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = BottomBarSafePadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            uiState.recipes.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = BottomBarSafePadding),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        title = "Không có món ăn phù hợp",
                        description = if (hasActiveFilters) {
                            "Hãy thử đổi từ khóa, chọn danh mục khác hoặc bỏ bớt nguyên liệu đang lọc."
                        } else {
                            "Danh sách công thức hiện đang trống."
                        },
                        actionLabel = if (hasActiveFilters) "Xóa bộ lọc" else null,
                        onActionClick = if (hasActiveFilters) onClearFilters else null
                    )
                }
            }

            else -> {
                DiscoverRecipeList(
                    recipes = uiState.recipes,
                    hasActiveFilters = hasActiveFilters,
                    isFilteringByIngredients = isFilteringByIngredients,
                    onToggleFavorite = onToggleFavorite,
                    onRecipeClick = onRecipeClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showIngredientSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showIngredientSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            IngredientPickerSheetContent(
                allIngredients = uiState.allIngredients,
                selectedIngredientIds = uiState.selectedIngredientIds,
                matchedRecipeCount = uiState.recipes.size,
                hasActiveFilters = hasActiveFilters,
                onToggleIngredient = onToggleIngredient,
                onClearFilters = onClearFilters,
                onApply = { showIngredientSheet = false }
            )
        }
    }
}

@Composable
private fun DiscoverHeader(
    selectedIngredientCount: Int,
    onOpenIngredientFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFilterActive = selectedIngredientCount > 0
    val buttonBg = if (isFilterActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val iconTint = if (isFilterActive) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Xin chào!",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Hôm nay bạn nấu món gì?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(buttonBg)
                    .clickable(role = Role.Button, onClick = onOpenIngredientFilter),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Lọc theo nguyên liệu có sẵn",
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (isFilterActive) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = selectedIngredientCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IngredientFilterActionRow(
    selectedCount: Int,
    hasActiveFilters: Boolean,
    onOpenIngredientFilter: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = selectedCount > 0
    val containerColor = if (isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val contentColor = if (isActive) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = containerColor,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onOpenIngredientFilter)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Kitchen,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isActive) {
                        "Nguyên liệu có sẵn ($selectedCount)"
                    } else {
                        "Chọn nguyên liệu có sẵn"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (hasActiveFilters) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onClearFilters)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Xóa bộ lọc",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscoverRecipeList(
    recipes: List<MatchedRecipe>,
    hasActiveFilters: Boolean,
    isFilteringByIngredients: Boolean,
    onToggleFavorite: (recipeId: Int, currentFavorite: Boolean) -> Unit,
    onRecipeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val showHomeShowcase = !hasActiveFilters && recipes.size >= 3

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(top = 8.dp, bottom = BottomBarSafePadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showHomeShowcase) {
            val trendingItem = recipes.first()
            val highlightItems = recipes.subList(1, 3)
            val remainingRows = recipes.drop(3).chunked(2)

            item(key = "section_trending") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DiscoverSectionHeader(title = "Món đang thịnh hành")
                    DiscoverFeaturedCardItem(
                        item = trendingItem,
                        showMatchBadge = false,
                        onToggleFavorite = onToggleFavorite,
                        onRecipeClick = onRecipeClick
                    )
                }
            }

            item(key = "section_recently_added") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Mới thêm",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            highlightItems.forEach { item ->
                                DiscoverGridCardItem(
                                    item = item,
                                    onToggleFavorite = onToggleFavorite,
                                    onRecipeClick = onRecipeClick,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            if (remainingRows.isNotEmpty()) {
                item(key = "section_all_header") {
                    DiscoverSectionHeader(
                        title = "Khám phá công thức",
                        trailingText = "${recipes.size} món",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                items(
                    items = remainingRows,
                    key = { row -> row.joinToString("_") { it.recipe.recipeId.toString() } }
                ) { rowItems ->
                    RecipeGridRow(
                        rowItems = rowItems,
                        onToggleFavorite = onToggleFavorite,
                        onRecipeClick = onRecipeClick,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        } else {
            item(key = "filtered_header") {
                DiscoverSectionHeader(
                    title = if (isFilteringByIngredients) {
                        "Gợi ý theo nguyên liệu"
                    } else {
                        "Kết quả phù hợp"
                    },
                    trailingText = "${recipes.size} món",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            if (isFilteringByIngredients) {
                items(
                    items = recipes,
                    key = { it.recipe.recipeId }
                ) { item ->
                    DiscoverFeaturedCardItem(
                        item = item,
                        showMatchBadge = true,
                        onToggleFavorite = onToggleFavorite,
                        onRecipeClick = onRecipeClick,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                val recipeRows = recipes.chunked(2)
                items(
                    items = recipeRows,
                    key = { row -> row.joinToString("_") { it.recipe.recipeId.toString() } }
                ) { rowItems ->
                    RecipeGridRow(
                        rowItems = rowItems,
                        onToggleFavorite = onToggleFavorite,
                        onRecipeClick = onRecipeClick,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscoverSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingText: String? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun DiscoverFeaturedCardItem(
    item: MatchedRecipe,
    showMatchBadge: Boolean,
    onToggleFavorite: (recipeId: Int, currentFavorite: Boolean) -> Unit,
    onRecipeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val imageRes = rememberRecipeDrawableRes(item.recipe.imageResName)

    Box(modifier = modifier.fillMaxWidth()) {
        FeaturedRecipeCard(
            title = item.recipe.name,
            description = item.recipe.description,
            cookTimeText = "${item.recipe.prepTimeMinutes} phút",
            caloriesText = "${item.recipe.calories} kcal",
            isFavorite = item.recipe.isFavorite,
            onFavoriteClick = {
                onToggleFavorite(item.recipe.recipeId, item.recipe.isFavorite)
            },
            onClick = { onRecipeClick(item.recipe.recipeId) },
            imageRes = imageRes
        )

        if (showMatchBadge) {
            IngredientMatchBadge(
                matchedCount = item.matchedCount,
                totalCount = item.totalCount,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 8.dp, start = 8.dp)
                    .zIndex(2f)
            )
        }
    }
}

@Composable
private fun RecipeGridRow(
    rowItems: List<MatchedRecipe>,
    onToggleFavorite: (recipeId: Int, currentFavorite: Boolean) -> Unit,
    onRecipeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        rowItems.forEach { item ->
            DiscoverGridCardItem(
                item = item,
                onToggleFavorite = onToggleFavorite,
                onRecipeClick = onRecipeClick,
                modifier = Modifier.weight(1f)
            )
        }
        if (rowItems.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun DiscoverGridCardItem(
    item: MatchedRecipe,
    onToggleFavorite: (recipeId: Int, currentFavorite: Boolean) -> Unit,
    onRecipeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val imageRes = rememberRecipeDrawableRes(item.recipe.imageResName)

    GridRecipeCard(
        title = item.recipe.name,
        subtitle = item.recipe.description,
        cookTimeText = "${item.recipe.prepTimeMinutes} phút",
        caloriesText = "${item.recipe.calories} kcal",
        isFavorite = item.recipe.isFavorite,
        onFavoriteClick = {
            onToggleFavorite(item.recipe.recipeId, item.recipe.isFavorite)
        },
        onClick = { onRecipeClick(item.recipe.recipeId) },
        imageRes = imageRes,
        modifier = modifier
    )
}

@Composable
private fun IngredientMatchBadge(
    matchedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 2.dp
    ) {
        Text(
            text = "Khớp $matchedCount/$totalCount nguyên liệu",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IngredientPickerSheetContent(
    allIngredients: List<IngredientEntity>,
    selectedIngredientIds: Set<Int>,
    matchedRecipeCount: Int,
    hasActiveFilters: Boolean,
    onToggleIngredient: (Int) -> Unit,
    onClearFilters: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier
) {
    var ingredientSearch by rememberSaveable { mutableStateOf("") }

    val groupedIngredients = remember(allIngredients, ingredientSearch) {
        val query = ingredientSearch.trim().lowercase()
        val filtered = if (query.isEmpty()) {
            allIngredients
        } else {
            allIngredients.filter { it.name.lowercase().contains(query) }
        }
        val grouped = filtered.groupBy { it.category.ifBlank { "Khác" } }
        val orderedKeys = IngredientCategoryOrder.filter { it in grouped } +
            grouped.keys.filterNot { it in IngredientCategoryOrder }.sorted()
        orderedKeys.map { category -> category to grouped.getValue(category) }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Chọn nguyên liệu có sẵn",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Gợi ý món ăn khớp với bếp của bạn",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                )
            }

            if (selectedIngredientIds.isNotEmpty()) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Đã chọn ${selectedIngredientIds.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        SmartBiteTextField(
            value = ingredientSearch,
            onValueChange = { ingredientSearch = it },
            placeholder = "Tìm kiếm nguyên liệu...",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = if (ingredientSearch.isNotEmpty()) {
                {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Xóa từ khóa nguyên liệu",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { ingredientSearch = "" }
                    )
                }
            } else {
                null
            }
        )

        if (groupedIngredients.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Không tìm thấy nguyên liệu phù hợp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                groupedIngredients.forEach { (category, ingredients) ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ingredients.forEach { ingredient ->
                                IngredientChip(
                                    label = ingredient.name,
                                    selected = ingredient.ingredientId in selectedIngredientIds,
                                    onClick = { onToggleIngredient(ingredient.ingredientId) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SoftPinkPillButton(
                text = "Xóa bộ lọc",
                onClick = {
                    ingredientSearch = ""
                    onClearFilters()
                },
                enabled = hasActiveFilters,
                useDarkText = true,
                modifier = Modifier.weight(1f)
            )
            PrimaryPillButton(
                text = "Tìm kiếm ($matchedRecipeCount)",
                onClick = onApply,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun rememberRecipeDrawableRes(imageResName: String): Int? {
    val context = LocalContext.current
    return remember(imageResName) {
        SmartBiteFormatters.resolveDrawableResId(context, imageResName)
            .takeIf { it != 0 }
    }
}

private fun samplePreviewIngredients(): List<IngredientEntity> = listOf(
    IngredientEntity(ingredientId = 1, name = "Trứng gà", category = "Thịt cá"),
    IngredientEntity(ingredientId = 2, name = "Ức gà", category = "Thịt cá"),
    IngredientEntity(ingredientId = 3, name = "Cá hồi", category = "Thịt cá"),
    IngredientEntity(ingredientId = 4, name = "Cà chua", category = "Rau củ"),
    IngredientEntity(ingredientId = 5, name = "Hành lá", category = "Rau củ"),
    IngredientEntity(ingredientId = 6, name = "Bông cải xanh", category = "Rau củ"),
    IngredientEntity(ingredientId = 7, name = "Nước mắm", category = "Gia vị"),
    IngredientEntity(ingredientId = 8, name = "Dầu ô liu", category = "Gia vị")
)

private fun samplePreviewRecipes(): List<MatchedRecipe> = listOf(
    MatchedRecipe(
        recipe = RecipeEntity(
            recipeId = 1,
            name = "Phở bò tái chín",
            description = "Nước dùng ninh xương đậm đà, thơm mùi quế hồi",
            imageResName = "img_pho_bo",
            prepTimeMinutes = 45,
            calories = 520,
            protein = 32f,
            carbs = 60f,
            fat = 14f,
            category = "Món chính",
            instructionsJson = "[]",
            isFavorite = true
        ),
        ingredients = emptyList(),
        matchedCount = 3,
        totalCount = 5,
        missingCount = 2,
        matchScore = 60
    ),
    MatchedRecipe(
        recipe = RecipeEntity(
            recipeId = 2,
            name = "Salad ức gà",
            description = "Ức gà áp chảo mềm mọng kèm rau xanh tươi mát",
            imageResName = "img_salad_uc_ga",
            prepTimeMinutes = 15,
            calories = 310,
            protein = 36f,
            carbs = 14f,
            fat = 11f,
            category = "Healthy",
            instructionsJson = "[]",
            isFavorite = false
        ),
        ingredients = emptyList(),
        matchedCount = 4,
        totalCount = 4,
        missingCount = 0,
        matchScore = 100
    ),
    MatchedRecipe(
        recipe = RecipeEntity(
            recipeId = 3,
            name = "Cá hồi áp chảo",
            description = "Cá hồi giòn da giàu Omega-3 ăn kèm măng tây",
            imageResName = "img_ca_hoi_ap_chao",
            prepTimeMinutes = 20,
            calories = 420,
            protein = 38f,
            carbs = 10f,
            fat = 22f,
            category = "Healthy",
            instructionsJson = "[]",
            isFavorite = true
        ),
        ingredients = emptyList(),
        matchedCount = 2,
        totalCount = 4,
        missingCount = 2,
        matchScore = 50
    ),
    MatchedRecipe(
        recipe = RecipeEntity(
            recipeId = 4,
            name = "Trứng xào cà chua",
            description = "Món ăn nhanh, giàu đạm và dễ làm cho bữa cơm hằng ngày",
            imageResName = "img_trung_xao_ca_chua",
            prepTimeMinutes = 10,
            calories = 280,
            protein = 16.5f,
            carbs = 12f,
            fat = 18f,
            category = "Nấu nhanh",
            instructionsJson = "[]",
            isFavorite = false
        ),
        ingredients = emptyList(),
        matchedCount = 3,
        totalCount = 4,
        missingCount = 1,
        matchScore = 75
    ),
    MatchedRecipe(
        recipe = RecipeEntity(
            recipeId = 5,
            name = "Bánh mì trứng ốp la",
            description = "Bữa sáng nhanh gọn, giòn rụm kèm rau thơm",
            imageResName = "img_banh_mi_trung",
            prepTimeMinutes = 10,
            calories = 340,
            protein = 15f,
            carbs = 42f,
            fat = 12f,
            category = "Bữa sáng",
            instructionsJson = "[]",
            isFavorite = false
        ),
        ingredients = emptyList(),
        matchedCount = 2,
        totalCount = 4,
        missingCount = 2,
        matchScore = 50
    )
)

@Preview(
    name = "Discover Screen - Default",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun DiscoverScreenDefaultPreview() {
    SmartBiteTheme {
        DiscoverScreen(
            uiState = DiscoverUiState(
                allIngredients = samplePreviewIngredients(),
                recipes = samplePreviewRecipes(),
                isLoading = false
            ),
            onSearchQueryChange = {},
            onCategorySelected = {},
            onToggleIngredient = {},
            onClearFilters = {},
            onToggleFavorite = { _, _ -> },
            onRecipeClick = {}
        )
    }
}

@Preview(
    name = "Discover Screen - Ingredient Filter",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun DiscoverScreenFilteredPreview() {
    SmartBiteTheme {
        DiscoverScreen(
            uiState = DiscoverUiState(
                searchQuery = "",
                selectedCategory = "Tất cả",
                selectedIngredientIds = setOf(1, 4),
                allIngredients = samplePreviewIngredients(),
                recipes = samplePreviewRecipes().take(2),
                isLoading = false
            ),
            onSearchQueryChange = {},
            onCategorySelected = {},
            onToggleIngredient = {},
            onClearFilters = {},
            onToggleFavorite = { _, _ -> },
            onRecipeClick = {}
        )
    }
}

@Preview(
    name = "Discover Screen - Empty",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun DiscoverScreenEmptyPreview() {
    SmartBiteTheme {
        DiscoverScreen(
            uiState = DiscoverUiState(
                searchQuery = "Món không tồn tại",
                selectedCategory = "Healthy",
                allIngredients = samplePreviewIngredients(),
                recipes = emptyList(),
                isLoading = false
            ),
            onSearchQueryChange = {},
            onCategorySelected = {},
            onToggleIngredient = {},
            onClearFilters = {},
            onToggleFavorite = { _, _ -> },
            onRecipeClick = {}
        )
    }
}

@Preview(
    name = "Ingredient Picker Sheet",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun IngredientPickerSheetPreview() {
    SmartBiteTheme {
        IngredientPickerSheetContent(
            allIngredients = samplePreviewIngredients(),
            selectedIngredientIds = setOf(1, 4),
            matchedRecipeCount = 6,
            hasActiveFilters = true,
            onToggleIngredient = {},
            onClearFilters = {},
            onApply = {}
        )
    }
}
