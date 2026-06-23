package com.example.myloggizkmp.ui.home.todo

sealed class TodoIntent {
    data object OpenAddDialog   : TodoIntent()
    data object CloseAddDialog  : TodoIntent()
    data class  UpdateTitle(val text: String) : TodoIntent()
    data object ConfirmAdd      : TodoIntent()
    data class  Toggle(val id: Int)  : TodoIntent()
    data class  Delete(val id: Int)  : TodoIntent()
}
