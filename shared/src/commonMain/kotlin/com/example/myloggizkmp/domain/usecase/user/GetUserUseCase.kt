package com.example.myloggizkmp.domain.usecase.user

import com.example.myloggizkmp.domain.model.User
import com.example.myloggizkmp.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow

class GetUserUseCase(private val repository: UserRepository) {
    operator fun invoke(): Flow<User> = repository.getUser()
}
