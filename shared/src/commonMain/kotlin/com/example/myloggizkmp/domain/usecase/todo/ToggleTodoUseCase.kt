package com.example.myloggizkmp.domain.usecase.todo

import com.example.myloggizkmp.domain.repository.TodoRepository

class ToggleTodoUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke(id: Int) = repository.toggle(id)
}
