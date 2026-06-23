package com.example.myloggizkmp.ui.home.todo

import com.example.myloggizkmp.domain.model.Todo

data class TodoState(
    val todos: List<Todo> = emptyList(),
    val isLoading: Boolean = true,
    val showAddDialog: Boolean = false,
    val newTodoTitle: String = "",
)
