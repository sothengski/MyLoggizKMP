package com.example.myloggizkmp.ui.home.category.addedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloggizkmp.domain.model.Category
import com.example.myloggizkmp.domain.usecase.category.AddCategoryUseCase
import com.example.myloggizkmp.domain.usecase.category.GetCategoryByIdUseCase
import com.example.myloggizkmp.domain.usecase.category.UpdateCategoryUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddEditCategoryViewModel(
    private val categoryId: String?,
    private val getCategoryById: GetCategoryByIdUseCase,
    private val addCategory: AddCategoryUseCase,
    private val updateCategory: UpdateCategoryUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditCategoryState(isEditMode = categoryId != null))
    val state: StateFlow<AddEditCategoryState> = _state.asStateFlow()

    private val _navigateBack = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navigateBack: SharedFlow<Unit> = _navigateBack.asSharedFlow()

    private var originalCategory: Category? = null

    init {
        if (categoryId != null) {
            viewModelScope.launch {
                getCategoryById(categoryId).collect { category ->
                    if (category != null && originalCategory == null) {
                        originalCategory = category
                        _state.update {
                            it.copy(
                                name = category.name,
                                description = category.description,
                                color = category.color,
                                iconThumbnail = category.iconThumbnail,
                                isLoading = false,
                            )
                        }
                    }
                }
            }
        }
    }

    fun dispatch(intent: AddEditCategoryIntent) {
        when (intent) {
            is AddEditCategoryIntent.UpdateName ->
                _state.update { it.copy(name = intent.name, nameError = null) }
            is AddEditCategoryIntent.UpdateDescription ->
                _state.update { it.copy(description = intent.description) }
            is AddEditCategoryIntent.SelectColor ->
                _state.update { it.copy(color = intent.color) }
            is AddEditCategoryIntent.SelectIcon ->
                _state.update { it.copy(iconThumbnail = intent.icon) }
            AddEditCategoryIntent.Save -> save()
        }
    }

    private fun save() {
        val s = _state.value
        if (s.name.isBlank()) {
            _state.update { it.copy(nameError = "Category name is required") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            val category = if (categoryId != null) {
                (originalCategory ?: Category(id = categoryId, name = s.name)).copy(
                    name = s.name,
                    description = s.description,
                    color = s.color,
                    iconThumbnail = s.iconThumbnail,
                )
            } else {
                Category(name = s.name, description = s.description, color = s.color, iconThumbnail = s.iconThumbnail)
            }
            if (categoryId != null) updateCategory(category) else addCategory(category)
            _navigateBack.emit(Unit)
        }
    }
}
