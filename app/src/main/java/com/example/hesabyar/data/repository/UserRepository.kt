package com.example.hesabyar.data.repository

import com.example.hesabyar.data.local.dao.UserDao
import com.example.hesabyar.data.local.entity.User
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserRepository @Inject constructor(private val userDao: UserDao) {
    
    suspend fun insertUser(user: User): Long {
        return userDao.insert(user)
    }

    suspend fun updateUser(user: User) {
        userDao.update(user)
    }

    suspend fun login(email: String, password: String): User? {
        return userDao.login(email, password)
    }

    suspend fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)
    }

    suspend fun getUserById(id: Long): User? {
        return userDao.getUserById(id)
    }

    fun getUserByIdFlow(id: Long): Flow<User?> {
        return userDao.getUserByIdFlow(id)
    }
}
