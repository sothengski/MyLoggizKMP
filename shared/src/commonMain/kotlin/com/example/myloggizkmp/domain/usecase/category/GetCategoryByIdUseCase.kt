package com.example.myloggizkmp.domain.usecase.category

import com.example.myloggizkmp.domain.model.Category
import com.example.myloggizkmp.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow

class GetCategoryByIdUseCase(private val repository: CategoryRepository) {
    operator fun invoke(id: String): Flow<Category?> = repository.getCategoryById(id)
}
