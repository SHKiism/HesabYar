package com.example.hesabyar.ui.transaction

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hesabyar.R
import com.example.hesabyar.data.local.entity.Category
import com.example.hesabyar.data.local.entity.Transaction
import com.example.hesabyar.data.local.prefs.PreferenceManager
import com.example.hesabyar.data.repository.FinanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val financeRepository: FinanceRepository,
    private val preferenceManager: PreferenceManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(AddTransactionContract.State())
    val state: StateFlow<AddTransactionContract.State> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<AddTransactionContract.Effect>()
    val effect: SharedFlow<AddTransactionContract.Effect> = _effect.asSharedFlow()

    init {
        handleIntent(AddTransactionContract.Intent.LoadCategories)
    }

    fun handleIntent(intent: AddTransactionContract.Intent) {
        when (intent) {
            is AddTransactionContract.Intent.LoadCategories -> loadCategories()
            is AddTransactionContract.Intent.LoadTransaction -> loadTransaction(intent.id)
            is AddTransactionContract.Intent.TypeChanged -> {
                _state.value = _state.value.copy(
                    type = intent.type,
                    categoryId = _state.value.categories.firstOrNull { it.type == intent.type }?.id
                )
            }
            is AddTransactionContract.Intent.TitleChanged -> _state.value = _state.value.copy(title = intent.title)
            is AddTransactionContract.Intent.AmountChanged -> _state.value = _state.value.copy(amount = intent.amount)
            is AddTransactionContract.Intent.CategorySelected -> _state.value = _state.value.copy(categoryId = intent.categoryId)
            is AddTransactionContract.Intent.DateChanged -> _state.value = _state.value.copy(date = intent.date)
            is AddTransactionContract.Intent.NoteChanged -> _state.value = _state.value.copy(note = intent.note)
            is AddTransactionContract.Intent.SaveTransaction -> saveTransaction()
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                // Check if categories are empty and seed if necessary
                val existingCategories = financeRepository.getAllCategoriesOnce()
                if (existingCategories.isEmpty()) {
                    val defaults = listOf(
                        Category(name = context.getString(R.string.cat_food), iconName = "restaurant", type = "Expense"),
                        Category(name = context.getString(R.string.cat_transport), iconName = "directions_car", type = "Expense"),
                        Category(name = context.getString(R.string.cat_rent), iconName = "home", type = "Expense"),
                        Category(name = context.getString(R.string.cat_shopping), iconName = "shopping_bag", type = "Expense"),
                        Category(name = context.getString(R.string.cat_entertainment), iconName = "movie", type = "Expense"),
                        Category(name = context.getString(R.string.cat_health), iconName = "medical_services", type = "Expense"),
                        Category(name = context.getString(R.string.cat_salary), iconName = "payments", type = "Income"),
                        Category(name = context.getString(R.string.cat_gift), iconName = "card_giftcard", type = "Income"),
                        Category(name = context.getString(R.string.cat_interest), iconName = "trending_up", type = "Income"),
                        Category(name = context.getString(R.string.cat_other), iconName = "category", type = "Expense")
                    )
                    defaults.forEach { financeRepository.insertCategory(it) }
                }

                financeRepository.getAllActiveCategories().collect { categories ->
                    _state.value = _state.value.copy(
                        categories = categories,
                        categoryId = _state.value.categoryId ?: categories.firstOrNull { it.type == _state.value.type }?.id
                    )
                }
            } catch (e: Exception) {
                _effect.emit(AddTransactionContract.Effect.ShowError("Failed to load categories: ${e.localizedMessage}"))
            }
        }
    }

    private fun loadTransaction(id: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val userId = preferenceManager.getLoggedInUserId()
                val transaction = financeRepository.getTransactionById(id, userId)
                if (transaction != null) {
                    _state.value = _state.value.copy(
                        transactionId = transaction.id,
                        title = transaction.title,
                        amount = transaction.amount.toString(),
                        type = transaction.type,
                        categoryId = transaction.categoryId,
                        date = transaction.date,
                        note = transaction.note ?: "",
                        isLoading = false
                    )
                } else {
                    _state.value = _state.value.copy(isLoading = false)
                    _effect.emit(AddTransactionContract.Effect.ShowError("Transaction not found"))
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(AddTransactionContract.Effect.ShowError("Error loading transaction: ${e.localizedMessage}"))
            }
        }
    }

    private fun saveTransaction() {
        val title = _state.value.title.trim()
        val amount = _state.value.amount.toDoubleOrNull()
        val categoryId = _state.value.categoryId

        if (title.isBlank()) {
            viewModelScope.launch { _effect.emit(AddTransactionContract.Effect.ShowError("Title cannot be empty")) }
            return
        }
        if (amount == null || amount <= 0) {
            viewModelScope.launch { _effect.emit(AddTransactionContract.Effect.ShowError("Please enter a valid amount")) }
            return
        }
        if (categoryId == null) {
            viewModelScope.launch { _effect.emit(AddTransactionContract.Effect.ShowError("Please select a category")) }
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val userId = preferenceManager.getLoggedInUserId()
                val transaction = Transaction(
                    id = _state.value.transactionId ?: 0,
                    userId = userId,
                    title = title,
                    amount = amount,
                    categoryId = categoryId,
                    date = _state.value.date,
                    type = _state.value.type,
                    note = _state.value.note
                )
                if (_state.value.transactionId == null) {
                    financeRepository.insertTransaction(transaction)
                } else {
                    financeRepository.updateTransaction(transaction)
                }
                _state.value = _state.value.copy(isLoading = false, isSaved = true)
                _effect.emit(AddTransactionContract.Effect.NavigateBack)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false)
                _effect.emit(AddTransactionContract.Effect.ShowError("Failed to save: ${e.localizedMessage}"))
            }
        }
    }
}
