package com.example.myloggizkmp.data.repository

import com.example.myloggizkmp.domain.model.Todo
import com.example.myloggizkmp.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// In-memory implementation — swap for SQLDelight when you add a database.
class InMemoryTodoRepository : TodoRepository {
    private val _todos = MutableStateFlow(
        listOf(
            Todo(1, "Buy groceries"),
            Todo(2, "Read a book", isDone = true),
            Todo(3, "Exercise for 30 minutes"),
        )
    )

    override fun getTodos(): Flow<List<Todo>> = _todos.asStateFlow()

    override suspend fun add(title: String, categoryId: Int?) {
        _todos.update { list ->
            val nextId = (list.maxOfOrNull { it.id } ?: 0) + 1
            list + Todo(id = nextId, title = title, categoryId = categoryId)
        }
    }

    override suspend fun toggle(id: Int) {
        _todos.update { list ->
            list.map { if (it.id == id) it.copy(isDone = !it.isDone) else it }
        }
    }

    override suspend fun delete(id: Int) {
        _todos.update { list -> list.filter { it.id != id } }
    }
}
