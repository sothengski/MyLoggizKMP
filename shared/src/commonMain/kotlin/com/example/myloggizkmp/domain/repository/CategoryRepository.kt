package com.example.myloggizkmp.domain.repository

import com.example.myloggizkmp.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getCategories(): Flow<List<Category>>
}
