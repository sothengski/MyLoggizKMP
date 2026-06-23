package com.example.myloggizkmp.ui.home.category.addedit

sealed class AddEditCategoryIntent {
    data class UpdateName(val name: String)              : AddEditCategoryIntent()
    data class UpdateDescription(val description: String): AddEditCategoryIntent()
    data class SelectColor(val color: String)            : AddEditCategoryIntent()
    data class SelectIcon(val icon: String)              : AddEditCategoryIntent()
    data object Save                                     : AddEditCategoryIntent()
}
