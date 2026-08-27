package com.example.hesabyar.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hesabyar.data.local.prefs.PreferenceManager
import com.example.hesabyar.data.repository.FinanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val financeRepository: FinanceRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _state = MutableStateFlow(StatsContract.State())
    val state: StateFlow<StatsContract.State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<StatsContract.Effect>()
    val effect: SharedFlow<StatsContract.Effect> = _effect.asSharedFlow()

    init {
        handleIntent(StatsContract.Intent.LoadStats)
    }

    fun handleIntent(intent: StatsContract.Intent) {
        when (intent) {
            is StatsContract.Intent.LoadStats -> loadStats()
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            
            try {
                val userId = preferenceManager.getLoggedInUserId()
                combine(
                    financeRepository.getOverallTotalIncome(userId),
                    financeRepository.getOverallTotalExpense(userId),
                    financeRepository.getAllTransactions(userId),
                    financeRepository.getAllActiveCategories()
                ) { income, expense, transactions, categories ->
                    val totalIncome = income ?: 0.0
                    val totalExpense = expense ?: 0.0
                    
                    val breakdown = categories.map { category ->
                        val categoryAmount = transactions
                            .filter { it.categoryId == category.id && it.type == "Expense" }
                            .sumOf { it.amount }
                        
                        StatsContract.CategoryStat(
                            categoryName = category.name,
                            amount = categoryAmount,
                            percentage = if (totalExpense > 0) (categoryAmount / totalExpense).toFloat() else 0f
                        )
                    }.filter { it.amount > 0 }

                    StatsContract.State(
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        categoryBreakdown = breakdown,
                        isLoading = false
                    )
                }.collect { newState ->
                    _state.value = newState
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(StatsContract.Effect.ShowError("Failed to load statistics: ${e.localizedMessage}"))
            }
        }
    }
}
