package com.example.hesabyar.ui.stats

import androidx.compose.ui.graphics.Color

class StatsContract {
    sealed class Intent {
        object LoadStats : Intent()
    }

    data class State(
        val totalIncome: Long = 0,
        val totalExpense: Long = 0,
        val totalBalance: Long = 0,
        val categoryBreakdown: List<CategoryStat> = emptyList(),
        val isLoading: Boolean = false
    )

    data class CategoryStat(
        val categoryName: String,
        val amount: Long,
        val percentage: Float,
        val color: Color,
        val limit: Long = 1000000 // 1,000,000 Toman as default limit? or something else
    )

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
    }
}
