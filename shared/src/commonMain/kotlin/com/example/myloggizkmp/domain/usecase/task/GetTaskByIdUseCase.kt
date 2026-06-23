package com.example.myloggizkmp.domain.usecase.task

import com.example.myloggizkmp.domain.model.Task
import com.example.myloggizkmp.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

class GetTaskByIdUseCase(private val repository: TaskRepository) {
    operator fun invoke(id: String): Flow<Task?> = repository.getTaskById(id)
}
