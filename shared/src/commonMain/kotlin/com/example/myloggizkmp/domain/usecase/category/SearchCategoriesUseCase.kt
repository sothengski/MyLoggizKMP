package com.example.myloggizkmp.domain.usecase.category

import com.example.myloggizkmp.domain.model.Category
import com.example.myloggizkmp.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow

class SearchCategoriesUseCase(private val repository: CategoryRepository) {
    operator fun invoke(query: String): Flow<List<Category>> = repository.search(query)
}
