package com.example.hesabyar.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.hesabyar.data.local.entity.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: Transaction)

    @Update
    suspend fun update(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY date DESC")
    fun getAllTransactions(userId: Long): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE userId = :userId AND title LIKE '%' || :query || '%' ORDER BY date DESC")
    fun searchTransactions(userId: Long, query: String): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE userId = :userId AND categoryId = :categoryId ORDER BY date DESC")
    fun getTransactionsByCategory(userId: Long, categoryId: Long): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE id = :id AND userId = :userId")
    suspend fun getTransactionById(id: Long, userId: Long): Transaction?

    @Query("SELECT * FROM transactions WHERE id = :id AND userId = :userId")
    fun getTransactionByIdFlow(id: Long, userId: Long): Flow<Transaction?>

    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND type = 'Income' AND date >= :startOfMonth")
    fun getTotalIncome(userId: Long, startOfMonth: Long): Flow<Long?>

    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND type = 'Expense' AND date >= :startOfMonth")
    fun getTotalExpense(userId: Long, startOfMonth: Long): Flow<Long?>
    
    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND type = 'Income'")
    fun getOverallTotalIncome(userId: Long): Flow<Long?>

    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND type = 'Expense'")
    fun getOverallTotalExpense(userId: Long): Flow<Long?>
}
