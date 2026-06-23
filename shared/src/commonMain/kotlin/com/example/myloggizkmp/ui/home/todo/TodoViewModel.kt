package com.example.myloggizkmp.ui.home.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloggizkmp.domain.usecase.todo.AddTodoUseCase
import com.example.myloggizkmp.domain.usecase.todo.DeleteTodoUseCase
import com.example.myloggizkmp.domain.usecase.todo.GetTodosUseCase
import com.example.myloggizkmp.domain.usecase.todo.ToggleTodoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TodoViewModel(
    private val getTodos:   GetTodosUseCase,
    private val addTodo:    AddTodoUseCase,
    private val toggleTodo: ToggleTodoUseCase,
    private val deleteTodo: DeleteTodoUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TodoState())
    val state: StateFlow<TodoState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            getTodos().collect { todos ->
                _state.update { it.copy(todos = todos, isLoading = false) }
            }
        }
    }

    fun dispatch(intent: TodoIntent) {
        when (intent) {
            TodoIntent.OpenAddDialog ->
                _state.update { it.copy(showAddDialog = true) }

            TodoIntent.CloseAddDialog ->
                _state.update { it.copy(showAddDialog = false, newTodoTitle = "") }

            is TodoIntent.UpdateTitle ->
                _state.update { it.copy(newTodoTitle = intent.text) }

            TodoIntent.ConfirmAdd -> {
                val title = _state.value.newTodoTitle.trim()
                if (title.isBlank()) return
                viewModelScope.launch {
                    addTodo(title)
                    _state.update { it.copy(showAddDialog = false, newTodoTitle = "") }
                }
            }

            is TodoIntent.Toggle ->
                viewModelScope.launch { toggleTodo(intent.id) }

            is TodoIntent.Delete ->
                viewModelScope.launch { deleteTodo(intent.id) }
        }
    }
}
