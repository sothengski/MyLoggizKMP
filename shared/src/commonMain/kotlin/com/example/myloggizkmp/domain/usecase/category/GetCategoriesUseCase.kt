package com.example.myloggizkmp.domain.usecase.category

import com.example.myloggizkmp.domain.model.Category
import com.example.myloggizkmp.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow

class GetCategoriesUseCase(private val repository: CategoryRepository) {
    operator fun invoke(): Flow<List<Category>> = repository.getCategories()
}
