package com.example.myloggizkmp.di

import com.example.myloggizkmp.data.repository.InMemoryCategoryRepository
import com.example.myloggizkmp.data.repository.InMemoryTodoRepository
import com.example.myloggizkmp.domain.repository.CategoryRepository
import com.example.myloggizkmp.domain.repository.TodoRepository
import com.example.myloggizkmp.domain.usecase.category.GetCategoriesUseCase
import com.example.myloggizkmp.domain.usecase.todo.AddTodoUseCase
import com.example.myloggizkmp.domain.usecase.todo.DeleteTodoUseCase
import com.example.myloggizkmp.domain.usecase.todo.GetTodosUseCase
import com.example.myloggizkmp.domain.usecase.todo.ToggleTodoUseCase
import com.example.myloggizkmp.ui.auth.LoginViewModel
import com.example.myloggizkmp.ui.home.category.CategoryViewModel
import com.example.myloggizkmp.ui.home.todo.TodoViewModel

// Manual DI — a single object that owns all singletons and wires the graph.
// Replace with Koin / Kodein if the project grows and needs scoped lifetimes.
object AppModule {

    // ── Repositories (singletons) ────────────────────────────────────────────
    private val todoRepository: TodoRepository by lazy { InMemoryTodoRepository() }
    private val categoryRepository: CategoryRepository by lazy { InMemoryCategoryRepository() }

    // ── Use-case factories ───────────────────────────────────────────────────
    private fun getTodosUseCase()      = GetTodosUseCase(todoRepository)
    private fun addTodoUseCase()       = AddTodoUseCase(todoRepository)
    private fun toggleTodoUseCase()    = ToggleTodoUseCase(todoRepository)
    private fun deleteTodoUseCase()    = DeleteTodoUseCase(todoRepository)
    private fun getCategoriesUseCase() = GetCategoriesUseCase(categoryRepository)

    // ── ViewModel factories ──────────────────────────────────────────────────
    fun todoViewModel() = TodoViewModel(
        getTodos   = getTodosUseCase(),
        addTodo    = addTodoUseCase(),
        toggleTodo = toggleTodoUseCase(),
        deleteTodo = deleteTodoUseCase(),
    )

    fun categoryViewModel() = CategoryViewModel(
        getCategories = getCategoriesUseCase(),
    )

    fun loginViewModel() = LoginViewModel()
}
