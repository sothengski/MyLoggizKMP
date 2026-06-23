package com.example.myloggizkmp.ui.home.category.detail

import com.example.myloggizkmp.domain.model.Category

data class CategoryDetailState(
    val category: Category? = null,
    val isLoading: Boolean = true,
    val showDeleteDialog: Boolean = false,
)
