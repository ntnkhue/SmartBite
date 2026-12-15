package com.smartbite.app.ui.shopping

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartbite.app.data.local.entity.ShoppingItemEntity
import com.smartbite.app.ui.components.EmptyStateView
import com.smartbite.app.ui.components.PrimaryPillButton
import com.smartbite.app.ui.components.SmartBiteConfirmDialog
import com.smartbite.app.ui.components.SoftPinkPillButton
import com.smartbite.app.ui.theme.SmartBiteTheme
import com.smartbite.app.util.SmartBiteFormatters
import kotlinx.coroutines.launch

private val ShoppingCategories = listOf("Rau củ", "Thịt cá", "Gia vị", "Khác")
private val ShoppingUnits = listOf("g", "ml", "quả", "củ", "nhánh", "muỗng")

@Composable
fun ShoppingRoute(
    viewModel: ShoppingViewModel,
    onNavigateToMealPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ShoppingScreen(
        uiState = uiState,
        onToggleChecked = viewModel::onToggleChecked,
        onAddManualItem = viewModel::onAddManualItem,
        onUpdateItem = viewModel::onUpdateItem,
        onDeleteItem = viewModel::onDeleteItem,
        onClearCheckedItems = viewModel::onClearCheckedItems,
        onNavigateToMealPlan = onNavigateToMealPlan,
        modifier = modifier
    )
}

@Composable
fun ShoppingScreen(
    uiState: ShoppingUiState,
    onToggleChecked: (itemId: Int, isChecked: Boolean) -> Unit,
    onAddManualItem: (name: String, quantity: Float, unit: String, category: String) -> Unit,
    onUpdateItem: (ShoppingItemEntity) -> Unit,
    onDeleteItem: (ShoppingItemEntity) -> Unit,
    onClearCheckedItems: () -> Unit,
    onNavigateToMealPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showClearCheckedDialog by rememberSaveable { mutableStateOf(false) }
    var editingItemId by rememberSaveable { mutableStateOf<Int?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val allItems = remember(uiState.uncheckedByCategory, uiState.checkedItems) {
        uiState.uncheckedByCategory.values.flatten() + uiState.checkedItems
    }
    val editingItem = remember(allItems, editingItemId) {
        editingItemId?.let { id -> allItems.firstOrNull { it.itemId == id } }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        if (uiState.totalCount == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ShoppingHeader()

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EmptyStateView(
                            icon = Icons.Outlined.ShoppingCart,
                            title = "Danh sách đi chợ đang trống",
                            description = "Hãy lập Thực đơn tuần để tự động tổng hợp nguyên liệu, hoặc tự thêm món cần mua bên dưới.",
                            actionLabel = "Lập thực đơn tuần",
                            onActionClick = onNavigateToMealPlan
                        )

                        SoftPinkPillButton(
                            text = "Thêm nguyên liệu",
                            leadingIcon = Icons.Rounded.Add,
                            useDarkText = true,
                            onClick = { showAddDialog = true }
                        )
                    }
                }
            }
        } else {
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "header") {
                    ShoppingHeader()
                }

                item(key = "progress_summary") {
                    ShoppingProgressCard(
                        checkedCount = uiState.checkedCount,
                        totalCount = uiState.totalCount
                    )
                }

                uiState.uncheckedByCategory.forEach { (category, items) ->
                    if (items.isNotEmpty()) {
                        item(key = "category_$category") {
                            ShoppingCategoryCard(
                                title = category,
                                items = items,
                                isCheckedSection = false,
                                onToggleChecked = onToggleChecked,
                                onEditQuantity = { editingItemId = it.itemId },
                                onDeleteItem = { item ->
                                    onDeleteItem(item)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Đã xóa ${item.ingredientName}")
                                    }
                                }
                            )
                        }
                    }
                }

                if (uiState.checkedItems.isNotEmpty()) {
                    item(key = "checked_section") {
                        ShoppingCategoryCard(
                            title = "Đã mua",
                            items = uiState.checkedItems,
                            isCheckedSection = true,
                            onToggleChecked = onToggleChecked,
                            onEditQuantity = { editingItemId = it.itemId },
                            onDeleteItem = { item ->
                                onDeleteItem(item)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Đã xóa ${item.ingredientName}")
                                }
                            }
                        )
                    }
                }

                item(key = "bottom_actions") {
                    ShoppingActionRow(
                        checkedCount = uiState.checkedCount,
                        onClearCheckedClick = { showClearCheckedDialog = true },
                        onAddItemClick = { showAddDialog = true }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        Dialog(
            onDismissRequest = { showAddDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            AddShoppingItemDialogContent(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, quantity, unit, category ->
                    onAddManualItem(name, quantity, unit, category)
                    showAddDialog = false
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Đã thêm $name vào danh sách đi chợ")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }
    }

    if (editingItem != null) {
        Dialog(
            onDismissRequest = { editingItemId = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            QuickEditQuantityDialogContent(
                item = editingItem,
                onDismiss = { editingItemId = null },
                onConfirm = { newQuantity, newUnit ->
                    onUpdateItem(
                        editingItem.copy(
                            quantity = newQuantity,
                            unit = newUnit
                        )
                    )
                    editingItemId = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )
        }
    }

    if (showClearCheckedDialog) {
        SmartBiteConfirmDialog(
            title = "Xóa các mục đã mua?",
            message = "Tất cả ${uiState.checkedCount} nguyên liệu đã đánh dấu mua sẽ bị xóa khỏi danh sách.",
            confirmText = "Xóa đã mua",
            dismissText = "Hủy",
            icon = Icons.Outlined.DeleteSweep,
            onConfirm = {
                showClearCheckedDialog = false
                onClearCheckedItems()
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Đã xóa tất cả mục đã mua")
                }
            },
            onDismiss = { showClearCheckedDialog = false }
        )
    }
}

@Composable
private fun ShoppingHeader(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Danh sách đi chợ",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ShoppingProgressCard(
    checkedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val rawProgress = if (totalCount > 0) {
        (checkedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 400),
        label = "shopping_progress"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        text = "Đã mua $checkedCount/$totalCount nguyên liệu",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Gộp nguyên liệu trùng giữa các món",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Text(
                        text = "$checkedCount/$totalCount đã mua",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                if (animatedProgress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = animatedProgress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShoppingCategoryCard(
    title: String,
    items: List<ShoppingItemEntity>,
    isCheckedSection: Boolean,
    onToggleChecked: (itemId: Int, isChecked: Boolean) -> Unit,
    onEditQuantity: (ShoppingItemEntity) -> Unit,
    onDeleteItem: (ShoppingItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        color = if (isCheckedSection) {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isCheckedSection) {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCheckedSection) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${items.size} nguyên liệu",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
                    maxLines = 1
                )
            }

            items.forEach { item ->
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                )
                ShoppingItemRow(
                    item = item,
                    onToggleChecked = { onToggleChecked(item.itemId, !item.isChecked) },
                    onEditQuantity = { onEditQuantity(item) },
                    onDelete = { onDeleteItem(item) }
                )
            }
        }
    }
}

@Composable
private fun ShoppingItemRow(
    item: ShoppingItemEntity,
    onToggleChecked: () -> Unit,
    onEditQuantity: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isChecked = item.isChecked
    val formattedQty = buildString {
        append(SmartBiteFormatters.formatQuantity(item.quantity))
        if (item.unit.isNotBlank()) {
            append(" ")
            append(item.unit)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Checkbox, onClick = onToggleChecked)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ShoppingCheckbox(checked = isChecked)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.ingredientName,
                style = MaterialTheme.typography.titleSmall.copy(
                    textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (isChecked) {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.48f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (item.isManual || isChecked) {
                val metaLabel = when {
                    isChecked && item.isManual -> "${item.category} · Tự thêm"
                    isChecked -> item.category
                    else -> "Tự thêm"
                }
                Text(
                    text = metaLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary.copy(
                        alpha = if (isChecked) 0.65f else 1f
                    ),
                    maxLines = 1
                )
            }
        }

        // Quick edit quantity pill
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button, onClick = onEditQuantity),
            shape = RoundedCornerShape(10.dp),
            color = if (isChecked) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formattedQty,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isChecked) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    },
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Sửa số lượng ${item.ingredientName}",
                    tint = if (isChecked) {
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        // Delete item button
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Xóa ${item.ingredientName}",
                tint = if (isChecked) {
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ShoppingCheckbox(
    checked: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(shape)
            .then(
                if (checked) {
                    Modifier.background(MaterialTheme.colorScheme.primary)
                } else {
                    Modifier
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            width = 1.5.dp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            shape = shape
                        )
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Đã mua",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun ShoppingActionRow(
    checkedCount: Int,
    onClearCheckedClick: () -> Unit,
    onAddItemClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canClearChecked = checkedCount > 0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .weight(0.92f)
                .height(48.dp)
                .clip(CircleShape)
                .clickable(
                    enabled = canClearChecked,
                    role = Role.Button,
                    onClick = onClearCheckedClick
                ),
            shape = CircleShape,
            color = if (canClearChecked) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (canClearChecked) {
                    MaterialTheme.colorScheme.outline
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
            )
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (canClearChecked) "Xóa đã mua ($checkedCount)" else "Xóa đã mua",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (canClearChecked) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        PrimaryPillButton(
            text = "Thêm mới",
            leadingIcon = Icons.Rounded.Add,
            onClick = onAddItemClick,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1.08f)
                .height(48.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddShoppingItemDialogContent(
    onDismiss: () -> Unit,
    onConfirm: (name: String, quantity: Float, unit: String, category: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable { mutableStateOf("") }
    var quantityText by rememberSaveable { mutableStateOf("1") }
    var unit by rememberSaveable { mutableStateOf("g") }
    var selectedCategory by rememberSaveable { mutableStateOf(ShoppingCategories.first()) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val parsedQuantity = parseDecimalInput(quantityText)
    val isValid = name.trim().isNotEmpty() && parsedQuantity != null && parsedQuantity > 0f

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Thêm nguyên liệu",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Nhập thông tin nguyên liệu cần mua.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Tên nguyên liệu",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                DialogOutlinedInput(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    placeholder = "VD: Hành tây",
                    imeAction = ImeAction.Next
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Số lượng",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    DialogOutlinedInput(
                        value = quantityText,
                        onValueChange = {
                            quantityText = it
                            errorMessage = null
                        },
                        placeholder = "VD: 2",
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Đơn vị",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    DialogOutlinedInput(
                        value = unit,
                        onValueChange = { unit = it },
                        placeholder = "VD: củ",
                        imeAction = ImeAction.Done
                    )
                }
            }

            // Quick unit selector chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Chọn nhanh đơn vị",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShoppingUnits.forEach { presetUnit ->
                        val isSelected = unit.trim().equals(presetUnit, ignoreCase = true)
                        SelectableOptionChip(
                            label = presetUnit,
                            selected = isSelected,
                            onClick = { unit = presetUnit }
                        )
                    }
                }
            }

            // Category selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Nhóm khu vực",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShoppingCategories.forEach { category ->
                        SelectableOptionChip(
                            label = category,
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category }
                        )
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SoftPinkPillButton(
                    text = "Hủy",
                    onClick = onDismiss,
                    useDarkText = true,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(0.38f)
                        .height(48.dp)
                )

                PrimaryPillButton(
                    text = "Thêm mới",
                    enabled = isValid,
                    onClick = {
                        val qty = parseDecimalInput(quantityText)
                        if (name.isBlank()) {
                            errorMessage = "Vui lòng nhập tên nguyên liệu"
                        } else if (qty == null || qty <= 0f) {
                            errorMessage = "Số lượng phải lớn hơn 0"
                        } else {
                            onConfirm(
                                name.trim(),
                                qty,
                                unit.trim().ifBlank { "g" },
                                selectedCategory
                            )
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(0.62f)
                        .height(48.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickEditQuantityDialogContent(
    item: ShoppingItemEntity,
    onDismiss: () -> Unit,
    onConfirm: (newQuantity: Float, newUnit: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var quantityText by rememberSaveable(item.itemId) {
        mutableStateOf(SmartBiteFormatters.formatQuantity(item.quantity))
    }
    var unit by rememberSaveable(item.itemId) { mutableStateOf(item.unit) }

    val parsedQty = parseDecimalInput(quantityText)
    val step = remember(unit, parsedQty) {
        val cleanUnit = unit.trim().lowercase()
        if ((cleanUnit == "g" || cleanUnit == "ml") && (parsedQty ?: 0f) >= 50f) {
            50f
        } else {
            1f
        }
    }
    val isValid = parsedQty != null && parsedQty > 0f

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Sửa số lượng",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.ingredientName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable(role = Role.Button) {
                            val current = parseDecimalInput(quantityText) ?: item.quantity
                            val next = (current - step).coerceAtLeast(if (step >= 50f) 50f else 0.5f)
                            quantityText = SmartBiteFormatters.formatQuantity(next)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Giảm số lượng",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DialogOutlinedInput(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    placeholder = "Số lượng",
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable(role = Role.Button) {
                            val current = parseDecimalInput(quantityText) ?: item.quantity
                            val next = current + step
                            quantityText = SmartBiteFormatters.formatQuantity(next)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tăng số lượng",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Đơn vị",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShoppingUnits.forEach { presetUnit ->
                        SelectableOptionChip(
                            label = presetUnit,
                            selected = unit.trim().equals(presetUnit, ignoreCase = true),
                            onClick = { unit = presetUnit }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SoftPinkPillButton(
                    text = "Hủy",
                    onClick = onDismiss,
                    useDarkText = true,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                )
                PrimaryPillButton(
                    text = "Lưu",
                    enabled = isValid,
                    onClick = {
                        val qty = parseDecimalInput(quantityText)
                        if (qty != null && qty > 0f) {
                            onConfirm(qty, unit.trim().ifBlank { item.unit })
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                )
            }
        }
    }
}

@Composable
private fun DialogOutlinedInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Default
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onSurface
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                innerTextField()
            }
        }
    )
}

@Composable
private fun SelectableOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        },
        border = if (selected) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            },
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

private fun parseDecimalInput(raw: String): Float? {
    val normalized = raw.trim().replace(',', '.')
    return normalized.toFloatOrNull()
}

private val PreviewUncheckedByCategory = mapOf(
    "Rau củ" to listOf(
        ShoppingItemEntity(
            itemId = 1,
            ingredientName = "Rau cải ngọt",
            quantity = 300f,
            unit = "g",
            category = "Rau củ"
        ),
        ShoppingItemEntity(
            itemId = 2,
            ingredientName = "Cà chua",
            quantity = 4f,
            unit = "quả",
            category = "Rau củ"
        )
    ),
    "Thịt cá" to listOf(
        ShoppingItemEntity(
            itemId = 3,
            ingredientName = "Ức gà",
            quantity = 400f,
            unit = "g",
            category = "Thịt cá"
        ),
        ShoppingItemEntity(
            itemId = 4,
            ingredientName = "Cá hồi phi lê",
            quantity = 250f,
            unit = "g",
            category = "Thịt cá"
        )
    ),
    "Gia vị" to listOf(
        ShoppingItemEntity(
            itemId = 5,
            ingredientName = "Nước mắm",
            quantity = 100f,
            unit = "ml",
            category = "Gia vị"
        ),
        ShoppingItemEntity(
            itemId = 6,
            ingredientName = "Tỏi",
            quantity = 1f,
            unit = "củ",
            category = "Gia vị",
            isManual = true
        )
    )
)

private val PreviewCheckedItems = listOf(
    ShoppingItemEntity(
        itemId = 7,
        ingredientName = "Cà rốt",
        quantity = 300f,
        unit = "g",
        category = "Rau củ",
        isChecked = true
    ),
    ShoppingItemEntity(
        itemId = 8,
        ingredientName = "Tiêu đen",
        quantity = 20f,
        unit = "g",
        category = "Gia vị",
        isChecked = true
    )
)

@Preview(
    name = "Shopping Screen - Populated",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun ShoppingScreenPopulatedPreview() {
    SmartBiteTheme {
        ShoppingScreen(
            uiState = ShoppingUiState(
                uncheckedByCategory = PreviewUncheckedByCategory,
                checkedItems = PreviewCheckedItems,
                totalCount = 8,
                checkedCount = 2
            ),
            onToggleChecked = { _, _ -> },
            onAddManualItem = { _, _, _, _ -> },
            onUpdateItem = {},
            onDeleteItem = {},
            onClearCheckedItems = {},
            onNavigateToMealPlan = {}
        )
    }
}

@Preview(
    name = "Shopping Screen - Empty",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun ShoppingScreenEmptyPreview() {
    SmartBiteTheme {
        ShoppingScreen(
            uiState = ShoppingUiState(),
            onToggleChecked = { _, _ -> },
            onAddManualItem = { _, _, _, _ -> },
            onUpdateItem = {},
            onDeleteItem = {},
            onClearCheckedItems = {},
            onNavigateToMealPlan = {}
        )
    }
}

@Preview(
    name = "Add Shopping Item Dialog",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun AddShoppingItemDialogPreview() {
    SmartBiteTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            AddShoppingItemDialogContent(
                onDismiss = {},
                onConfirm = { _, _, _, _ -> }
            )
        }
    }
}
