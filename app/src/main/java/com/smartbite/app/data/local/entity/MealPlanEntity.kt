package com.smartbite.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "meal_plans",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["recipeId"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["dayOfWeek", "mealType"]),
        Index(value = ["recipeId"])
    ]
)
data class MealPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val planId: Int = 0,
    val dayOfWeek: Int,       // 1 (Thứ 2) .. 7 (Chủ Nhật)
    val mealType: String,     // "BREAKFAST", "LUNCH", "DINNER"
    val recipeId: Int,
    val servings: Int = 1
)