package com.smartbite.app.util

import android.annotation.SuppressLint
import android.content.Context
import com.smartbite.app.domain.model.MacroSummary
import java.util.Locale

data class MacroPercentages(
    val proteinPercent: Float,
    val carbsPercent: Float,
    val fatPercent: Float
)

object SmartBiteFormatters {

    /**
     * 3.0f -> "3", 0.5f -> "0.5", 1.25f -> "1.25"
     */
    fun formatQuantity(quantity: Float): String {
        return if (quantity % 1f == 0f) {
            quantity.toInt().toString()
        } else {
            String.format(Locale.US, "%.2f", quantity).trimEnd('0').trimEnd('.')
        }
    }

    fun dayOfWeekLabel(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Thứ 2"
        2 -> "Thứ 3"
        3 -> "Thứ 4"
        4 -> "Thứ 5"
        5 -> "Thứ 6"
        6 -> "Thứ 7"
        7 -> "Chủ Nhật"
        else -> "Ngày $dayOfWeek"
    }

    /**
     * Nhãn rút gọn dùng cho trục X biểu đồ cột Vico (T2..CN)
     */
    fun dayOfWeekShortLabel(dayOfWeek: Int): String = when (dayOfWeek) {
        in 1..6 -> "T${dayOfWeek + 1}"
        7 -> "CN"
        else -> ""
    }

    fun mealTypeLabel(mealType: String): String = when (mealType.uppercase()) {
        "BREAKFAST" -> "Bữa sáng"
        "LUNCH" -> "Bữa trưa"
        "DINNER" -> "Bữa tối"
        else -> mealType
    }

    /**
     * Tìm ID tài nguyên ảnh trong res/drawable theo imageResName (trả về 0 nếu chưa có ảnh)
     */
    @SuppressLint("DiscouragedApi")
    fun resolveDrawableResId(context: Context, imageResName: String): Int {
        if (imageResName.isBlank()) return 0
        return context.resources.getIdentifier(
            imageResName.trim(),
            "drawable",
            context.packageName
        )
    }

    /**
     * Tính tỷ lệ % cơ cấu Macro theo gram, trả về 0% nếu tuần chưa có bữa ăn
     */
    fun calculateMacroPercentages(summary: MacroSummary): MacroPercentages {
        val total = summary.totalProtein + summary.totalCarbs + summary.totalFat
        if (total <= 0f) return MacroPercentages(0f, 0f, 0f)
        return MacroPercentages(
            proteinPercent = (summary.totalProtein / total) * 100f,
            carbsPercent = (summary.totalCarbs / total) * 100f,
            fatPercent = (summary.totalFat / total) * 100f
        )
    }
}