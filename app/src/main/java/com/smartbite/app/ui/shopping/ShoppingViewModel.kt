package com.smartbite.app.ui.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbite.app.data.local.entity.ShoppingItemEntity
import com.smartbite.app.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShoppingUiState(
    val uncheckedByCategory: Map<String, List<ShoppingItemEntity>> = emptyMap(),
    val checkedItems: List<ShoppingItemEntity> = emptyList(),
    val totalCount: Int = 0,
    val checkedCount: Int = 0
)

class ShoppingViewModel(
    private val shoppingRepository: ShoppingRepository
) : ViewModel() {

    private val categoryOrder = listOf("Rau củ", "Thịt cá", "Gia vị", "Khác")

    val uiState: StateFlow<ShoppingUiState> = shoppingRepository.observeAllShoppingItems()
        .map { items ->
            val (checked, unchecked) = items.partition { it.isChecked }
            val grouped = unchecked
                .groupBy { it.category.ifBlank { "Khác" } }
                .toList()
                .sortedBy { (cat, _) ->
                    val idx = categoryOrder.indexOf(cat)
                    if (idx == -1) categoryOrder.size else idx
                }
                .toMap()

            ShoppingUiState(
                uncheckedByCategory = grouped,
                checkedItems = checked,
                totalCount = items.size,
                checkedCount = checked.size
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ShoppingUiState()
        )

    fun onGenerateFromWeeklyPlan() {
        viewModelScope.launch {
            shoppingRepository.generateFromWeeklyPlan()
        }
    }

    fun onToggleChecked(itemId: Int, isChecked: Boolean) {
        viewModelScope.launch {
            shoppingRepository.toggleChecked(itemId, isChecked)
        }
    }

    fun onAddManualItem(name: String, quantity: Float, unit: String, category: String) {
        if (name.isBlank() || quantity <= 0f) return
        viewModelScope.launch {
            shoppingRepository.addManualItem(name, quantity, unit, category)
        }
    }

    fun onUpdateItem(item: ShoppingItemEntity) {
        viewModelScope.launch {
            shoppingRepository.updateItem(item)
        }
    }

    fun onDeleteItem(item: ShoppingItemEntity) {
        viewModelScope.launch {
            shoppingRepository.deleteItem(item)
        }
    }

    fun onClearCheckedItems() {
        viewModelScope.launch {
            shoppingRepository.clearCheckedItems()
        }
    }
}