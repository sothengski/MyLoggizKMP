package com.example.myloggizkmp.ui.home.category.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloggizkmp.domain.usecase.category.DeleteCategoryUseCase
import com.example.myloggizkmp.domain.usecase.category.GetCategoryByIdUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoryDetailViewModel(
    private val categoryId: String,
    private val getCategoryById: GetCategoryByIdUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CategoryDetailState())
    val state: StateFlow<CategoryDetailState> = _state.asStateFlow()

    private val _navigateBack = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navigateBack: SharedFlow<Unit> = _navigateBack.asSharedFlow()

    init {
        viewModelScope.launch {
            getCategoryById(categoryId).collect { category ->
                _state.update { it.copy(category = category, isLoading = false) }
            }
        }
    }

    fun dispatch(intent: CategoryDetailIntent) {
        when (intent) {
            CategoryDetailIntent.ShowDeleteDialog ->
                _state.update { it.copy(showDeleteDialog = true) }
            CategoryDetailIntent.DismissDeleteDialog ->
                _state.update { it.copy(showDeleteDialog = false) }
            CategoryDetailIntent.ConfirmDelete ->
                viewModelScope.launch {
                    deleteCategory(categoryId)
                    _navigateBack.emit(Unit)
                }
        }
    }
}
