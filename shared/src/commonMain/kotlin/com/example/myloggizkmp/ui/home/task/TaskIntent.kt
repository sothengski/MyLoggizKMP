package com.example.myloggizkmp.ui.home.task

sealed class TaskIntent {
    data class UpdateSearch(val query: String)              : TaskIntent()
    data class ToggleCategoryFilter(val categoryId: String) : TaskIntent()
    data object SelectAllCategories                        : TaskIntent()
    data class SetStatusFilter(val filter: TaskStatusFilter): TaskIntent()
    data object ShowFilterDialog                           : TaskIntent()
    data object DismissFilterDialog                        : TaskIntent()
    data class ToggleComplete(val taskId: String)          : TaskIntent()
    data class DeleteTask(val taskId: String)              : TaskIntent()
}
