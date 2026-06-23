package com.example.myloggizkmp.domain.usecase.category

import com.example.myloggizkmp.domain.model.Category
import com.example.myloggizkmp.domain.repository.CategoryRepository

class UpdateCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(category: Category) = repository.update(category)
}
