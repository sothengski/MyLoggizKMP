package com.example.myloggizkmp.domain.repository

import com.example.myloggizkmp.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUser(): Flow<User>
    suspend fun updateUser(user: User)
}
