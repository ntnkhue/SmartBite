package com.smartbite.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ingredients",
    indices = [
        Index(value = ["name"], unique = true)
    ]
)
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true)
    val ingredientId: Int = 0,
    val name: String,
    val category: String // Rau củ, Thịt cá, Gia vị, Khác
)