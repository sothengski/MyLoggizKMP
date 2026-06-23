package com.example.myloggizkmp.data.repository

import com.example.myloggizkmp.domain.model.Category
import com.example.myloggizkmp.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// In-memory implementation — swap for SQLDelight/Ktor when you add persistence.
class InMemoryCategoryRepository : CategoryRepository {
    private val categories = listOf(
        Category(1, "Work",      "💼"),
        Category(2, "Personal",  "👤"),
        Category(3, "Shopping",  "🛒"),
        Category(4, "Health",    "💪"),
        Category(5, "Education", "📚"),
        Category(6, "Finance",   "💰"),
        Category(7, "Travel",    "✈️"),
        Category(8, "Food",      "🍔"),
    )

    override fun getCategories(): Flow<List<Category>> = flowOf(categories)
}
