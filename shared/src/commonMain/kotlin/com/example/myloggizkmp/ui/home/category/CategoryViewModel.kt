package com.example.myloggizkmp.ui.home.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloggizkmp.domain.usecase.category.DeleteCategoryUseCase
import com.example.myloggizkmp.domain.usecase.category.GetCategoriesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoryViewModel(
    private val getCategories: GetCategoriesUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CategoryState())
    val state: StateFlow<CategoryState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            getCategories().collect { categories ->
                _state.update { it.copy(categories = categories, isLoading = false) }
            }
        }
    }

    fun dispatch(intent: CategoryIntent) {
        when (intent) {
            is CategoryIntent.UpdateSearch ->
                _state.update { it.copy(searchQuery = intent.query) }

            is CategoryIntent.RequestDelete ->
                _state.update { it.copy(showDeleteDialog = true, pendingDeleteId = intent.categoryId) }

            CategoryIntent.DismissDeleteDialog ->
                _state.update { it.copy(showDeleteDialog = false, pendingDeleteId = null) }

            CategoryIntent.ConfirmDelete -> {
                val id = _state.value.pendingDeleteId ?: return
                viewModelScope.launch {
                    deleteCategory(id)
                    _state.update { it.copy(showDeleteDialog = false, pendingDeleteId = null) }
                }
            }
        }
    }
}
