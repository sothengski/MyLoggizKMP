package com.example.myloggizkmp.ui.home.category.detail

sealed class CategoryDetailIntent {
    data object ShowDeleteDialog    : CategoryDetailIntent()
    data object DismissDeleteDialog : CategoryDetailIntent()
    data object ConfirmDelete       : CategoryDetailIntent()
}
