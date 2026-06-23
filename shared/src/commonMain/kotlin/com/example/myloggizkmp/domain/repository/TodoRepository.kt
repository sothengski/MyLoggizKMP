package com.example.myloggizkmp.domain.repository

import com.example.myloggizkmp.domain.model.Todo
import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    fun getTodos(): Flow<List<Todo>>
    suspend fun add(title: String, categoryId: Int? = null)
    suspend fun toggle(id: Int)
    suspend fun delete(id: Int)
}
