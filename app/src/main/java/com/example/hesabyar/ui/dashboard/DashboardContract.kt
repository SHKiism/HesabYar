package com.example.hesabyar.ui.dashboard

import com.example.hesabyar.data.local.entity.Transaction

class DashboardContract {
    sealed class Intent {
        object LoadDashboardData : Intent()
    }

    data class State(
        val balance: Long = 0,
        val totalIncome: Long = 0,
        val totalExpense: Long = 0,
        val recentTransactions: List<Transaction> = emptyList(),
        val isLoading: Boolean = false
    )

    sealed class Effect {
        data class ShowError(val message: String) : Effect()
    }
}
