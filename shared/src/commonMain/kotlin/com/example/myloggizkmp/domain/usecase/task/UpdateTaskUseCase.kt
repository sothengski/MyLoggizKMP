package com.example.myloggizkmp.domain.usecase.task

import com.example.myloggizkmp.domain.model.Task
import com.example.myloggizkmp.domain.repository.TaskRepository

class UpdateTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task) = repository.update(task)
}
