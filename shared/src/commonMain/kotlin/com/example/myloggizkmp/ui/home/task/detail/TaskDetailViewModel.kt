package com.example.myloggizkmp.ui.home.task.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloggizkmp.domain.usecase.task.DeleteTaskUseCase
import com.example.myloggizkmp.domain.usecase.task.GetTaskByIdUseCase
import com.example.myloggizkmp.domain.usecase.task.UpdateTaskUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TaskDetailViewModel(
    private val taskId: String,
    private val getTaskById: GetTaskByIdUseCase,
    private val updateTask: UpdateTaskUseCase,
    private val deleteTask: DeleteTaskUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TaskDetailState())
    val state: StateFlow<TaskDetailState> = _state.asStateFlow()

    private val _navigateBack = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navigateBack: SharedFlow<Unit> = _navigateBack.asSharedFlow()

    init {
        viewModelScope.launch {
            getTaskById(taskId).collect { task ->
                _state.update { it.copy(task = task, isLoading = false) }
            }
        }
    }

    fun dispatch(intent: TaskDetailIntent) {
        when (intent) {
            TaskDetailIntent.ToggleComplete -> {
                val task = _state.value.task ?: return
                viewModelScope.launch { updateTask(task.copy(isComplete = !task.isComplete)) }
            }
            TaskDetailIntent.ShowDeleteDialog ->
                _state.update { it.copy(showDeleteDialog = true) }
            TaskDetailIntent.DismissDeleteDialog ->
                _state.update { it.copy(showDeleteDialog = false) }
            TaskDetailIntent.ConfirmDelete ->
                viewModelScope.launch {
                    deleteTask(taskId)
                    _navigateBack.emit(Unit)
                }
        }
    }
}
