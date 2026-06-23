package com.example.myloggizkmp.domain.repository

import com.example.myloggizkmp.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getCategories(): Flow<List<Category>>
    fun getCategoryById(id: String): Flow<Category?>
    suspend fun add(category: Category)
    suspend fun update(category: Category)
    suspend fun delete(id: String)
    fun search(query: String): Flow<List<Category>>
}
