package com.example.myloggizkmp.ui.home.category

sealed class CategoryIntent {
    data class Select(val id: Int) : CategoryIntent()
    data object ClearSelection    : CategoryIntent()
}
