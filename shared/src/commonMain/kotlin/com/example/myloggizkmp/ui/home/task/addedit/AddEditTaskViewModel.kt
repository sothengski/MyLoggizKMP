package com.example.myloggizkmp.ui.home.task.addedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloggizkmp.domain.model.Task
import com.example.myloggizkmp.domain.usecase.category.GetCategoriesUseCase
import com.example.myloggizkmp.domain.usecase.task.AddTaskUseCase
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

class AddEditTaskViewModel(
    private val taskId: String?,
    private val getTaskById: GetTaskByIdUseCase,
    private val getCategories: GetCategoriesUseCase,
    private val addTask: AddTaskUseCase,
    private val updateTask: UpdateTaskUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditTaskState(isEditMode = taskId != null))
    val state: StateFlow<AddEditTaskState> = _state.asStateFlow()

    private val _navigateBack = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navigateBack: SharedFlow<Unit> = _navigateBack.asSharedFlow()

    private var originalTask: Task? = null

    init {
        viewModelScope.launch {
            getCategories().collect { categories ->
                _state.update { it.copy(availableCategories = categories) }
            }
        }
        if (taskId != null) {
            viewModelScope.launch {
                getTaskById(taskId).collect { task ->
                    if (task != null && originalTask == null) {
                        originalTask = task
                        _state.update {
                            it.copy(
                                name = task.name,
                                description = task.description,
                                selectedCategoryIds = task.categoryIds.toSet(),
                                reminderText = task.reminderDateTime?.toString() ?: "",
                                notifyMinutesBefore = task.notificationMinutesBefore,
                                isLoading = false,
                            )
                        }
                    }
                }
            }
        }
    }

    fun dispatch(intent: AddEditTaskIntent) {
        when (intent) {
            is AddEditTaskIntent.UpdateName ->
                _state.update { it.copy(name = intent.name, nameError = null) }
            is AddEditTaskIntent.UpdateDescription ->
                _state.update { it.copy(description = intent.description) }
            is AddEditTaskIntent.ToggleCategory -> {
                val current = _state.value.selectedCategoryIds.toMutableSet()
                if (intent.categoryId in current) current.remove(intent.categoryId)
                else current.add(intent.categoryId)
                _state.update { it.copy(selectedCategoryIds = current) }
            }
            is AddEditTaskIntent.UpdateReminderText ->
                _state.update { it.copy(reminderText = intent.text) }
            is AddEditTaskIntent.SetNotifyMinutes ->
                _state.update { it.copy(notifyMinutesBefore = intent.minutes) }
            AddEditTaskIntent.Save -> save()
        }
    }

    private fun save() {
        val s = _state.value
        if (s.name.isBlank()) {
            _state.update { it.copy(nameError = "Task name is required") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            val task = if (taskId != null) {
                (originalTask ?: Task(id = taskId, name = s.name)).copy(
                    name = s.name,
                    description = s.description,
                    categoryIds = s.selectedCategoryIds.toList(),
                    notificationMinutesBefore = s.notifyMinutesBefore,
                )
            } else {
                Task(
                    name = s.name,
                    description = s.description,
                    categoryIds = s.selectedCategoryIds.toList(),
                    notificationMinutesBefore = s.notifyMinutesBefore,
                )
            }
            if (taskId != null) updateTask(task) else addTask(task)
            _navigateBack.emit(Unit)
        }
    }
}
