package com.example.myloggizkmp.data.repository

import com.example.myloggizkmp.domain.model.BaseModel
import com.example.myloggizkmp.domain.model.Task
import com.example.myloggizkmp.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

// Replace with SQLDelight-backed implementation for persistence.
class TaskRepositoryImpl : TaskRepository {

    private val _tasks = MutableStateFlow(
        listOf(
            Task(id = "1", name = "Buy groceries", description = "Milk, bread, eggs", categoryIds = listOf("2")),
            Task(id = "2", name = "Read Clean Architecture", description = "Chapter 1-3", isComplete = true, categoryIds = listOf("4")),
            Task(id = "3", name = "Exercise for 30 minutes", categoryIds = listOf("3")),
        )
    )

    override fun getTasks(): Flow<List<Task>> = _tasks.asStateFlow()

    override fun getTaskById(id: String): Flow<Task?> =
        _tasks.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun add(task: Task) {
        _tasks.update { it + task }
    }

    override suspend fun update(task: Task) {
        _tasks.update { list ->
            list.map { if (it.id == task.id) task.copy(base = task.base.markUpdated()) else it }
        }
    }

    override suspend fun delete(id: String) {
        _tasks.update { list -> list.filter { it.id != id } }
    }

    override fun search(query: String): Flow<List<Task>> =
        _tasks.map { list ->
            if (query.isBlank()) list
            else list.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
            }
        }
}
