package com.example.myloggizkmp.domain.usecase.category

import com.example.myloggizkmp.domain.repository.CategoryRepository

class DeleteCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(id: String) = repository.delete(id)
}
