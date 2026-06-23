package com.example.myloggizkmp.ui.home.category.addedit

data class AddEditCategoryState(
    val isEditMode: Boolean = false,
    val name: String = "",
    val description: String = "",
    val color: String = "#2196F3",
    val iconThumbnail: String = "📁",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val nameError: String? = null,
)
