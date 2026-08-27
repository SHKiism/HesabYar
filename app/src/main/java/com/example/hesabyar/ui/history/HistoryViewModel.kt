package com.example.hesabyar.ui.history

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
class HistoryViewModel @Inject constructor(
    private val financeRepository: FinanceRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _state = MutableStateFlow(HistoryContract.State())
    val state: StateFlow<HistoryContract.State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<HistoryContract.Effect>()
    val effect: SharedFlow<HistoryContract.Effect> = _effect.asSharedFlow()

    init {
        handleIntent(HistoryContract.Intent.LoadHistory)
    }

    fun handleIntent(intent: HistoryContract.Intent) {
        when (intent) {
            is HistoryContract.Intent.LoadHistory -> loadHistory()
            is HistoryContract.Intent.SearchChanged -> {
                _state.value = _state.value.copy(searchQuery = intent.query)
                loadHistory()
            }
            is HistoryContract.Intent.FilterSelected -> {
                _state.value = _state.value.copy(selectedCategoryId = intent.categoryId)
                loadHistory()
            }
            is HistoryContract.Intent.DeleteTransaction -> deleteTransaction(intent.transactionId)
        }
    }

    private fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            try {
                val transaction = _state.value.transactions.find { it.id == id }
                if (transaction != null) {
                    financeRepository.deleteTransaction(transaction)
                }
            } catch (e: Exception) {
                _effect.emit(HistoryContract.Effect.ShowError("Failed to delete transaction: ${e.localizedMessage}"))
            }
        }
    }

    private fun loadHistory() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            
            try {
                val userId = preferenceManager.getLoggedInUserId()
                val transactionsFlow = if (_state.value.searchQuery.isNotBlank()) {
                    financeRepository.searchTransactions(userId, _state.value.searchQuery)
                } else if (_state.value.selectedCategoryId != null) {
                    financeRepository.getTransactionsByCategory(userId, _state.value.selectedCategoryId!!)
                } else {
                    financeRepository.getAllTransactions(userId)
                }

                combine(
                    transactionsFlow,
                    financeRepository.getAllActiveCategories()
                ) { transactions, categories ->
                    _state.value.copy(
                        transactions = transactions,
                        categories = categories,
                        isLoading = false
                    )
                }.collect { newState ->
                    _state.value = newState
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(HistoryContract.Effect.ShowError("Failed to load history: ${e.localizedMessage}"))
            }
        }
    }
}
