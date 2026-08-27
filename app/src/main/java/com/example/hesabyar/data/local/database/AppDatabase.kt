package com.example.hesabyar.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.hesabyar.data.local.dao.CategoryDao
import com.example.hesabyar.data.local.dao.TransactionDao
import com.example.hesabyar.data.local.dao.UserDao
import com.example.hesabyar.data.local.entity.Category
import com.example.hesabyar.data.local.entity.Transaction
import com.example.hesabyar.data.local.entity.User

@Database(entities = [User::class, Category::class, Transaction::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, callback: Callback? = null): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val builder = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hesabyar_database"
                ).fallbackToDestructiveMigration(true)
                if (callback != null) {
                    builder.addCallback(callback)
                }
                val instance = builder.build()
                INSTANCE = instance
                instance
            }
        }
    }
}
