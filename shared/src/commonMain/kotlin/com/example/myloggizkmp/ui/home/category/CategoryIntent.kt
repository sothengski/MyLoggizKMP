package com.example.myloggizkmp.ui.home.category

sealed class CategoryIntent {
    data class UpdateSearch(val query: String)        : CategoryIntent()
    data class RequestDelete(val categoryId: String)  : CategoryIntent()
    data object DismissDeleteDialog                   : CategoryIntent()
    data object ConfirmDelete                         : CategoryIntent()
}
