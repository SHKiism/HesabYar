package com.example.hesabyar.ui.dashboard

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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val financeRepository: FinanceRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardContract.State())
    val state: StateFlow<DashboardContract.State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<DashboardContract.Effect>()
    val effect: SharedFlow<DashboardContract.Effect> = _effect.asSharedFlow()

    init {
        handleIntent(DashboardContract.Intent.LoadDashboardData)
    }

    fun handleIntent(intent: DashboardContract.Intent) {
        when (intent) {
            is DashboardContract.Intent.LoadDashboardData -> loadData()
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            
            try {
                val userId = preferenceManager.getLoggedInUserId()
                combine(
                    financeRepository.getOverallTotalIncome(userId),
                    financeRepository.getOverallTotalExpense(userId),
                    financeRepository.getAllTransactions(userId)
                ) { income, expense, transactions ->
                    val totalIncome = income ?: 0.0
                    val totalExpense = expense ?: 0.0
                    DashboardContract.State(
                        balance = totalIncome - totalExpense,
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        recentTransactions = transactions.take(5),
                        isLoading = false
                    )
                }.collect { newState ->
                    _state.value = newState
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(DashboardContract.Effect.ShowError("Failed to load dashboard: ${e.localizedMessage}"))
            }
        }
    }
}
