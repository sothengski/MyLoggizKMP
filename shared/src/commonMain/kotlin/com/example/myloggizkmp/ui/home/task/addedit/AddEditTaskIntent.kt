package com.example.myloggizkmp.ui.home.task.addedit

sealed class AddEditTaskIntent {
    data class UpdateName(val name: String)                       : AddEditTaskIntent()
    data class UpdateDescription(val description: String)         : AddEditTaskIntent()
    data class ToggleCategory(val categoryId: String)             : AddEditTaskIntent()
    data class UpdateReminderText(val text: String)               : AddEditTaskIntent()
    data class SetNotifyMinutes(val minutes: Int?)                : AddEditTaskIntent()
    data object Save                                              : AddEditTaskIntent()
}
