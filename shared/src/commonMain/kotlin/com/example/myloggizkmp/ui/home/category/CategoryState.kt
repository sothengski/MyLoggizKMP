package com.example.myloggizkmp.ui.home.category

import com.example.myloggizkmp.domain.model.Category

data class CategoryState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val selectedId: Int? = null,
)
