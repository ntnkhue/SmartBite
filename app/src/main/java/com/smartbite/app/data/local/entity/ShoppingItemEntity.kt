package com.smartbite.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "shopping_items",
    indices = [
        Index(value = ["category"]),
        Index(value = ["isChecked"])
    ]
)
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true)
    val itemId: Int = 0,
    val ingredientName: String,
    val quantity: Float,
    val unit: String,
    val category: String,
    val isChecked: Boolean = false,
    val isManual: Boolean = false
)