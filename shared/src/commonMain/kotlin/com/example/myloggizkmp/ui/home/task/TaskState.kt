package com.example.myloggizkmp.ui.home.task

import com.example.myloggizkmp.domain.model.Category
import com.example.myloggizkmp.domain.model.Task

enum class TaskStatusFilter { All, Pending, Completed }

data class TaskState(
    val tasks: List<Task> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedCategoryIds: Set<String> = emptySet(), // empty = All
    val statusFilter: TaskStatusFilter = TaskStatusFilter.All,
    val showFilterDialog: Boolean = false,
) {
    val filteredTasks: List<Task>
        get() {
            var result = tasks
            if (searchQuery.isNotBlank()) {
                result = result.filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true)
                }
            }
            if (selectedCategoryIds.isNotEmpty()) {
                result = result.filter { task ->
                    task.categoryIds.any { it in selectedCategoryIds }
                }
            }
            result = when (statusFilter) {
                TaskStatusFilter.All       -> result
                TaskStatusFilter.Pending   -> result.filter { !it.isComplete }
                TaskStatusFilter.Completed -> result.filter { it.isComplete }
            }
            return result
        }

    val isAllCategoriesSelected: Boolean get() = selectedCategoryIds.isEmpty()
}
