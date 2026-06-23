package com.example.myloggizkmp.domain.repository

import com.example.myloggizkmp.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getTasks(): Flow<List<Task>>
    fun getTaskById(id: String): Flow<Task?>
    suspend fun add(task: Task)
    suspend fun update(task: Task)
    suspend fun delete(id: String)
    fun search(query: String): Flow<List<Task>>
}
