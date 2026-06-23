package com.example.myloggizkmp.ui.home.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloggizkmp.domain.usecase.category.GetCategoriesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoryViewModel(
    private val getCategories: GetCategoriesUseCase,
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
            is CategoryIntent.Select ->
                _state.update { it.copy(selectedId = intent.id) }

            CategoryIntent.ClearSelection ->
                _state.update { it.copy(selectedId = null) }
        }
    }
}
