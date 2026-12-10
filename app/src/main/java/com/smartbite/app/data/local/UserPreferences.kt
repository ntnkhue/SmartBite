package com.smartbite.app.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserPreferences(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _dailyCalorieGoal = MutableStateFlow(
        prefs.getInt(KEY_DAILY_CALORIE_GOAL, DEFAULT_CALORIE_GOAL)
    )
    val dailyCalorieGoal: StateFlow<Int> = _dailyCalorieGoal.asStateFlow()

    fun setDailyCalorieGoal(goal: Int) {
        val validGoal = goal.coerceIn(800, 6000)
        prefs.edit().putInt(KEY_DAILY_CALORIE_GOAL, validGoal).apply()
        _dailyCalorieGoal.value = validGoal
    }

    companion object {
        private const val PREFS_NAME = "smartbite_prefs"
        private const val KEY_DAILY_CALORIE_GOAL = "daily_calorie_goal"
        const val DEFAULT_CALORIE_GOAL = 2000
    }
}