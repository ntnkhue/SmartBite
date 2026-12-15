package com.smartbite.app.di

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SelectedIngredientsStore {

    private val _selectedIds = MutableStateFlow<Set<Int>>(emptySet())
    val selectedIds: StateFlow<Set<Int>> = _selectedIds.asStateFlow()

    fun toggle(ingredientId: Int) {
        _selectedIds.update { current ->
            if (ingredientId in current) current - ingredientId else current + ingredientId
        }
    }

    fun clear() {
        _selectedIds.value = emptySet()
    }
}