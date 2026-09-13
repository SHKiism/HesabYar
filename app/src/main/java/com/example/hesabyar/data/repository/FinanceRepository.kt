package com.example.hesabyar.data.repository

import com.example.hesabyar.data.local.dao.CategoryDao
import com.example.hesabyar.data.local.dao.TransactionDao
import com.example.hesabyar.data.local.entity.Category
import com.example.hesabyar.data.local.entity.Transaction
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FinanceRepository @Inject constructor(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao
) {
    // Categories
    fun getAllActiveCategories(): Flow<List<Category>> = categoryDao.getAllActiveCategories()
    suspend fun insertCategory(category: Category) = categoryDao.insert(category)
    suspend fun updateCategory(category: Category) = categoryDao.update(category)
    suspend fun softDeleteCategory(id: Long) = categoryDao.softDelete(id)
    suspend fun getCategoryById(id: Long) = categoryDao.getCategoryById(id)
    
    suspend fun getAllCategoriesOnce(): List<Category> = categoryDao.getAllCategoriesOnce()

    // Transactions
    fun getAllTransactions(userId: Long): Flow<List<Transaction>> = transactionDao.getAllTransactions(userId)
    fun searchTransactions(userId: Long, query: String): Flow<List<Transaction>> = transactionDao.searchTransactions(userId, query)
    fun getTransactionsByCategory(userId: Long, categoryId: Long): Flow<List<Transaction>> = transactionDao.getTransactionsByCategory(userId, categoryId)
    suspend fun insertTransaction(transaction: Transaction) = transactionDao.insert(transaction)
    suspend fun updateTransaction(transaction: Transaction) = transactionDao.update(transaction)
    suspend fun deleteTransaction(transaction: Transaction) = transactionDao.delete(transaction)
    suspend fun getTransactionById(id: Long, userId: Long) = transactionDao.getTransactionById(id, userId)
    fun getTransactionByIdFlow(id: Long, userId: Long): Flow<Transaction?> = transactionDao.getTransactionByIdFlow(id, userId)

    fun getTotalIncome(userId: Long, startOfMonth: Long): Flow<Long?> = transactionDao.getTotalIncome(userId, startOfMonth)
    fun getTotalExpense(userId: Long, startOfMonth: Long): Flow<Long?> = transactionDao.getTotalExpense(userId, startOfMonth)
    fun getOverallTotalIncome(userId: Long): Flow<Long?> = transactionDao.getOverallTotalIncome(userId)
    fun getOverallTotalExpense(userId: Long): Flow<Long?> = transactionDao.getOverallTotalExpense(userId)
}
