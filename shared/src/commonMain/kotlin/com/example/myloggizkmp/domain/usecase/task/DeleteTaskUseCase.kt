package com.example.myloggizkmp.domain.usecase.task

import com.example.myloggizkmp.domain.repository.TaskRepository

class DeleteTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(id: String) = repository.delete(id)
}
