package com.example.myloggizkmp.domain.usecase.todo

import com.example.myloggizkmp.domain.repository.TodoRepository

class DeleteTodoUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke(id: Int) = repository.delete(id)
}
