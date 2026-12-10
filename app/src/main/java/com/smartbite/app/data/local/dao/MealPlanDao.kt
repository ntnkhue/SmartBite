package com.smartbite.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.smartbite.app.data.local.entity.MealPlanEntity
import com.smartbite.app.data.local.entity.MealPlanWithRecipe
import kotlinx.coroutines.flow.Flow

@Dao
interface MealPlanDao {

    @Transaction
    @Query("SELECT * FROM meal_plans ORDER BY dayOfWeek ASC, mealType ASC")
    fun observeAllMealPlansWithRecipe(): Flow<List<MealPlanWithRecipe>>

    @Transaction
    @Query("SELECT * FROM meal_plans WHERE dayOfWeek = :dayOfWeek ORDER BY mealType ASC")
    fun observeMealPlansByDay(dayOfWeek: Int): Flow<List<MealPlanWithRecipe>>

    @Query("SELECT * FROM meal_plans")
    suspend fun getAllMealPlansOnce(): List<MealPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlan(plan: MealPlanEntity): Long

    @Update
    suspend fun updateMealPlan(plan: MealPlanEntity)

    @Delete
    suspend fun deleteMealPlan(plan: MealPlanEntity)

    @Query("DELETE FROM meal_plans WHERE planId = :planId")
    suspend fun deleteMealPlanById(planId: Int)

    @Query("DELETE FROM meal_plans")
    suspend fun clearAllMealPlans()
}