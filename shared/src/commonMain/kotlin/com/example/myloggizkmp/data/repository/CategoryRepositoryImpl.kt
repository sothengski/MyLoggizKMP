package com.example.myloggizkmp.data.repository

import com.example.myloggizkmp.domain.model.Category
import com.example.myloggizkmp.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

// Replace with SQLDelight-backed implementation for persistence.
class CategoryRepositoryImpl : CategoryRepository {

    private val _categories = MutableStateFlow(
        listOf(
            Category(id = "1", name = "Work",      description = "Work-related tasks",  color = "#3F51B5", iconThumbnail = "💼"),
            Category(id = "2", name = "Personal",  description = "Personal errands",    color = "#E91E63", iconThumbnail = "👤"),
            Category(id = "3", name = "Health",    description = "Fitness & wellness",  color = "#4CAF50", iconThumbnail = "💪"),
            Category(id = "4", name = "Education", description = "Learning & reading",  color = "#FF9800", iconThumbnail = "📚"),
            Category(id = "5", name = "Shopping",  description = "Things to buy",       color = "#9C27B0", iconThumbnail = "🛒"),
        )
    )

    override fun getCategories(): Flow<List<Category>> = _categories.asStateFlow()

    override fun getCategoryById(id: String): Flow<Category?> =
        _categories.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun add(category: Category) {
        _categories.update { it + category }
    }

    override suspend fun update(category: Category) {
        _categories.update { list ->
            list.map { if (it.id == category.id) category.copy(base = category.base.markUpdated()) else it }
        }
    }

    override suspend fun delete(id: String) {
        _categories.update { list -> list.filter { it.id != id } }
    }

    override fun search(query: String): Flow<List<Category>> =
        _categories.map { list ->
            if (query.isBlank()) list
            else list.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
            }
        }
}
