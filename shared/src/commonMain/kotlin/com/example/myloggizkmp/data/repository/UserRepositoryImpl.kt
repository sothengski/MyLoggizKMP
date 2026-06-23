package com.example.myloggizkmp.data.repository

import com.example.myloggizkmp.domain.model.User
import com.example.myloggizkmp.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class UserRepositoryImpl : UserRepository {

    private val _user = MutableStateFlow(User(name = "John Doe", email = "john@example.com"))

    override fun getUser(): Flow<User> = _user.asStateFlow()

    override suspend fun updateUser(user: User) {
        _user.update { user }
    }
}
