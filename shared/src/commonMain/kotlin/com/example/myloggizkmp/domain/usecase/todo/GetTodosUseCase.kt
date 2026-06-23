package com.example.myloggizkmp.domain.usecase.todo

import com.example.myloggizkmp.domain.model.Todo
import com.example.myloggizkmp.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow

class GetTodosUseCase(private val repository: TodoRepository) {
    operator fun invoke(): Flow<List<Todo>> = repository.getTodos()
}
