package com.example.myloggizkmp.domain.usecase.user

import com.example.myloggizkmp.domain.model.User
import com.example.myloggizkmp.domain.repository.UserRepository

class UpdateUserUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(user: User) = repository.updateUser(user)
}
