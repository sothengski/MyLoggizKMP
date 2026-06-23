package com.example.myloggizkmp.domain.model

data class Todo(
    val id: Int,
    val title: String,
    val isDone: Boolean = false,
    val categoryId: Int? = null,
)
