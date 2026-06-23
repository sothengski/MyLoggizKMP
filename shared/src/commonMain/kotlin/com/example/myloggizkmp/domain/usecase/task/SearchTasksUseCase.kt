package com.example.myloggizkmp.domain.usecase.task

import com.example.myloggizkmp.domain.model.Task
import com.example.myloggizkmp.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

class SearchTasksUseCase(private val repository: TaskRepository) {
    operator fun invoke(query: String): Flow<List<Task>> = repository.search(query)
}
