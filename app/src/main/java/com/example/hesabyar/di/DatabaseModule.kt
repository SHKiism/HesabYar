package com.example.hesabyar.di

import android.content.Context
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.hesabyar.R
import com.example.hesabyar.data.local.dao.CategoryDao
import com.example.hesabyar.data.local.dao.TransactionDao
import com.example.hesabyar.data.local.dao.UserDao
import com.example.hesabyar.data.local.database.AppDatabase
import com.example.hesabyar.data.repository.FinanceRepository
import com.example.hesabyar.data.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return AppDatabase.getDatabase(context, object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Seed default categories
                val categories = listOf(
                    Triple(context.getString(R.string.cat_food), "restaurant", "Expense"),
                    Triple(context.getString(R.string.cat_transport), "directions_car", "Expense"),
                    Triple(context.getString(R.string.cat_rent), "home", "Expense"),
                    Triple(context.getString(R.string.cat_shopping), "shopping_bag", "Expense"),
                    Triple(context.getString(R.string.cat_entertainment), "movie", "Expense"),
                    Triple(context.getString(R.string.cat_health), "medical_services", "Expense"),
                    Triple(context.getString(R.string.cat_salary), "payments", "Income"),
                    Triple(context.getString(R.string.cat_gift), "card_giftcard", "Income"),
                    Triple(context.getString(R.string.cat_interest), "trending_up", "Income"),
                    Triple(context.getString(R.string.cat_other), "category", "Expense")
                )

                categories.forEach { (name, icon, type) ->
                    db.execSQL(
                        "INSERT INTO categories (name, iconName, type, isDeleted) VALUES ('$name', '$icon', '$type', 0)"
                    )
                }
            }
        })
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    @Singleton
    fun provideUserRepository(userDao: UserDao): UserRepository {
        return UserRepository(userDao)
    }

    @Provides
    @Singleton
    fun provideFinanceRepository(
        categoryDao: CategoryDao,
        transactionDao: TransactionDao
    ): FinanceRepository {
        return FinanceRepository(categoryDao, transactionDao)
    }
}
