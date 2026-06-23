package com.example.myloggizkmp.domain.usecase.todo

import com.example.myloggizkmp.domain.repository.TodoRepository

class AddTodoUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke(title: String, categoryId: Int? = null) =
        repository.add(title, categoryId)
}
