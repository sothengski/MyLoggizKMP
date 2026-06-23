package com.example.myloggizkmp.ui.home.category

import com.example.myloggizkmp.domain.model.Category

data class CategoryState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val showDeleteDialog: Boolean = false,
    val pendingDeleteId: String? = null,
) {
    val filteredCategories: List<Category>
        get() = if (searchQuery.isBlank()) categories
        else categories.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
        }
}
