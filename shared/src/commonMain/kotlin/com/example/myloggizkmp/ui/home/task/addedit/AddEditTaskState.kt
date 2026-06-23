package com.example.myloggizkmp.ui.home.task.addedit

import com.example.myloggizkmp.domain.model.Category

data class AddEditTaskState(
    val isEditMode: Boolean = false,
    val name: String = "",
    val description: String = "",
    val selectedCategoryIds: Set<String> = emptySet(),
    val reminderText: String = "",
    val notifyMinutesBefore: Int? = null,
    val availableCategories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val nameError: String? = null,
)
