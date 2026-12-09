package com.smartbite.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recipes",
    indices = [
        Index(value = ["category"]),
        Index(value = ["isFavorite"])
    ]
)
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val recipeId: Int = 0,
    val name: String,
    val description: String,
    val imageResName: String,
    val prepTimeMinutes: Int,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val category: String,         // Bữa sáng, Món chính, Healthy, Nấu nhanh
    val instructionsJson: String, // Lưu mảng JSON các bước nấu
    val isFavorite: Boolean = false
)