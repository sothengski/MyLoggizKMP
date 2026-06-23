package com.example.myloggizkmp.ui.home.task.detail

sealed class TaskDetailIntent {
    data object ToggleComplete       : TaskDetailIntent()
    data object ShowDeleteDialog     : TaskDetailIntent()
    data object DismissDeleteDialog  : TaskDetailIntent()
    data object ConfirmDelete        : TaskDetailIntent()
}
