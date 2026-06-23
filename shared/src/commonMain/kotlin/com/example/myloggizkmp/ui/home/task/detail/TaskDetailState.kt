package com.example.myloggizkmp.ui.home.task.detail

import com.example.myloggizkmp.domain.model.Task

data class TaskDetailState(
    val task: Task? = null,
    val isLoading: Boolean = true,
    val showDeleteDialog: Boolean = false,
)
