package com.smartbite.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.smartbite.app.data.local.entity.MealPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealPlanDao {
    @Query("SELECT * FROM meal_plans ORDER BY dayOfWeek ASC, mealType ASC")
    fun observeAllMealPlans(): Flow<List<MealPlanEntity>>

    @Query("SELECT * FROM meal_plans WHERE dayOfWeek = :dayOfWeek")
    fun observeMealPlansByDay(dayOfWeek: Int): Flow<List<MealPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlan(mealPlan: MealPlanEntity): Long

    @Query("UPDATE meal_plans SET servings = :servings WHERE planId = :planId")
    suspend fun updateServings(planId: Int, servings: Int)

    @Query("DELETE FROM meal_plans WHERE planId = :planId")
    suspend fun deleteMealPlan(planId: Int)

    @Query("DELETE FROM meal_plans")
    suspend fun clearAllMealPlans()
}