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
import androidx.compose.ui.graphics.Color
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val financeRepository: FinanceRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val expenseColor = Color(0xFFBA1A1A)
    private val incomeColor = Color(0xFF2E7D32)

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
                    val totalVolume = totalIncome + totalExpense
                    
                    val breakdown = categories.flatMap { category ->
                        val categoryExpense = transactions
                            .filter { it.categoryId == category.id && it.type == "Expense" }
                            .sumOf { it.amount }
                        
                        val categoryIncome = transactions
                            .filter { it.categoryId == category.id && it.type == "Income" }
                            .sumOf { it.amount }

                        val stats = mutableListOf<StatsContract.CategoryStat>()
                        
                        if (categoryExpense > 0) {
                            stats.add(StatsContract.CategoryStat(
                                categoryName = category.name,
                                amount = categoryExpense,
                                percentage = if (totalVolume > 0) (categoryExpense / totalVolume).toFloat() else 0f,
                                color = expenseColor
                            ))
                        }
                        
                        if (categoryIncome > 0) {
                            stats.add(StatsContract.CategoryStat(
                                categoryName = "${category.name} (Income)",
                                amount = categoryIncome,
                                percentage = if (totalVolume > 0) (categoryIncome / totalVolume).toFloat() else 0f,
                                color = incomeColor
                            ))
                        }
                        
                        stats
                    }.sortedByDescending { it.amount }

                    StatsContract.State(
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        totalBalance = totalIncome - totalExpense,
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
