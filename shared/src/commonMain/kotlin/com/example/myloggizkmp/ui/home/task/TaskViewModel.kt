package com.example.myloggizkmp.ui.home.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloggizkmp.domain.usecase.category.GetCategoriesUseCase
import com.example.myloggizkmp.domain.usecase.task.AddTaskUseCase
import com.example.myloggizkmp.domain.usecase.task.DeleteTaskUseCase
import com.example.myloggizkmp.domain.usecase.task.GetTasksUseCase
import com.example.myloggizkmp.domain.usecase.task.UpdateTaskUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TaskViewModel(
    private val getTasks: GetTasksUseCase,
    private val getCategories: GetCategoriesUseCase,
    private val addTask: AddTaskUseCase,
    private val updateTask: UpdateTaskUseCase,
    private val deleteTask: DeleteTaskUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(TaskState())
    val state: StateFlow<TaskState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(getTasks(), getCategories()) { tasks, categories ->
                _state.value.copy(tasks = tasks, categories = categories, isLoading = false)
            }.collect { combined ->
                _state.value = combined
            }
        }
    }

    fun dispatch(intent: TaskIntent) {
        when (intent) {
            is TaskIntent.UpdateSearch ->
                _state.update { it.copy(searchQuery = intent.query) }

            is TaskIntent.ToggleCategoryFilter -> {
                val current = _state.value.selectedCategoryIds.toMutableSet()
                if (intent.categoryId in current) current.remove(intent.categoryId)
                else current.add(intent.categoryId)

                // If all individual categories are now selected, revert to "All"
                val allIds = _state.value.categories.map { it.id }.toSet()
                val resolved = if (current.containsAll(allIds)) emptySet() else current
                _state.update { it.copy(selectedCategoryIds = resolved) }
            }

            TaskIntent.SelectAllCategories ->
                _state.update { it.copy(selectedCategoryIds = emptySet()) }

            is TaskIntent.SetStatusFilter ->
                _state.update { it.copy(statusFilter = intent.filter, showFilterDialog = false) }

            TaskIntent.ShowFilterDialog ->
                _state.update { it.copy(showFilterDialog = true) }

            TaskIntent.DismissFilterDialog ->
                _state.update { it.copy(showFilterDialog = false) }

            is TaskIntent.ToggleComplete -> {
                val task = _state.value.tasks.firstOrNull { it.id == intent.taskId } ?: return
                viewModelScope.launch { updateTask(task.copy(isComplete = !task.isComplete)) }
            }

            is TaskIntent.DeleteTask ->
                viewModelScope.launch { deleteTask(intent.taskId) }
        }
    }
}
