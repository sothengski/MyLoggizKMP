package com.example.myloggizkmp.di

import com.example.myloggizkmp.data.repository.CategoryRepositoryImpl
import com.example.myloggizkmp.data.repository.TaskRepositoryImpl
import com.example.myloggizkmp.data.repository.UserRepositoryImpl
import com.example.myloggizkmp.domain.repository.CategoryRepository
import com.example.myloggizkmp.domain.repository.TaskRepository
import com.example.myloggizkmp.domain.repository.UserRepository
import com.example.myloggizkmp.domain.usecase.category.AddCategoryUseCase
import com.example.myloggizkmp.domain.usecase.category.DeleteCategoryUseCase
import com.example.myloggizkmp.domain.usecase.category.GetCategoriesUseCase
import com.example.myloggizkmp.domain.usecase.category.GetCategoryByIdUseCase
import com.example.myloggizkmp.domain.usecase.category.SearchCategoriesUseCase
import com.example.myloggizkmp.domain.usecase.category.UpdateCategoryUseCase
import com.example.myloggizkmp.domain.usecase.task.AddTaskUseCase
import com.example.myloggizkmp.domain.usecase.task.DeleteTaskUseCase
import com.example.myloggizkmp.domain.usecase.task.GetTaskByIdUseCase
import com.example.myloggizkmp.domain.usecase.task.GetTasksUseCase
import com.example.myloggizkmp.domain.usecase.task.UpdateTaskUseCase
import com.example.myloggizkmp.domain.usecase.user.GetUserUseCase
import com.example.myloggizkmp.domain.usecase.user.UpdateUserUseCase
import com.example.myloggizkmp.ui.auth.LoginViewModel
import com.example.myloggizkmp.ui.auth.signup.SignupViewModel
import com.example.myloggizkmp.ui.auth.forgot.ForgotPasswordViewModel
import com.example.myloggizkmp.ui.home.category.CategoryViewModel
import com.example.myloggizkmp.ui.home.category.addedit.AddEditCategoryViewModel
import com.example.myloggizkmp.ui.home.category.detail.CategoryDetailViewModel
import com.example.myloggizkmp.ui.home.settings.SettingsViewModel
import com.example.myloggizkmp.ui.home.task.TaskViewModel
import com.example.myloggizkmp.ui.home.task.addedit.AddEditTaskViewModel
import com.example.myloggizkmp.ui.home.task.detail.TaskDetailViewModel

object AppModule {

    // Repositories (singletons — shared state across screens)
    private val taskRepository: TaskRepository by lazy { TaskRepositoryImpl() }
    private val categoryRepository: CategoryRepository by lazy { CategoryRepositoryImpl() }
    private val userRepository: UserRepository by lazy { UserRepositoryImpl() }

    // Use-case factories
    private fun getTasksUseCase()      = GetTasksUseCase(taskRepository)
    private fun getTaskByIdUseCase()   = GetTaskByIdUseCase(taskRepository)
    private fun addTaskUseCase()       = AddTaskUseCase(taskRepository)
    private fun updateTaskUseCase()    = UpdateTaskUseCase(taskRepository)
    private fun deleteTaskUseCase()    = DeleteTaskUseCase(taskRepository)

    private fun getCategoriesUseCase()    = GetCategoriesUseCase(categoryRepository)
    private fun getCategoryByIdUseCase()  = GetCategoryByIdUseCase(categoryRepository)
    private fun addCategoryUseCase()      = AddCategoryUseCase(categoryRepository)
    private fun updateCategoryUseCase()   = UpdateCategoryUseCase(categoryRepository)
    private fun deleteCategoryUseCase()   = DeleteCategoryUseCase(categoryRepository)
    private fun searchCategoriesUseCase() = SearchCategoriesUseCase(categoryRepository)

    private fun getUserUseCase()    = GetUserUseCase(userRepository)
    private fun updateUserUseCase() = UpdateUserUseCase(userRepository)

    // ViewModel factories (one new instance per call — each screen owns its ViewModel)
    fun loginViewModel() = LoginViewModel()

    fun signupViewModel() = SignupViewModel()

    fun forgotPasswordViewModel() = ForgotPasswordViewModel()

    fun taskViewModel() = TaskViewModel(
        getTasks       = getTasksUseCase(),
        getCategories  = getCategoriesUseCase(),
        addTask        = addTaskUseCase(),
        updateTask     = updateTaskUseCase(),
        deleteTask     = deleteTaskUseCase(),
    )

    fun taskDetailViewModel(taskId: String) = TaskDetailViewModel(
        taskId    = taskId,
        getTaskById = getTaskByIdUseCase(),
        updateTask  = updateTaskUseCase(),
        deleteTask  = deleteTaskUseCase(),
    )

    fun addEditTaskViewModel(taskId: String?) = AddEditTaskViewModel(
        taskId          = taskId,
        getTaskById     = getTaskByIdUseCase(),
        getCategories   = getCategoriesUseCase(),
        addTask         = addTaskUseCase(),
        updateTask      = updateTaskUseCase(),
    )

    fun categoryViewModel() = CategoryViewModel(
        getCategories   = getCategoriesUseCase(),
        deleteCategory  = deleteCategoryUseCase(),
    )

    fun categoryDetailViewModel(categoryId: String) = CategoryDetailViewModel(
        categoryId        = categoryId,
        getCategoryById   = getCategoryByIdUseCase(),
        deleteCategory    = deleteCategoryUseCase(),
    )

    fun addEditCategoryViewModel(categoryId: String?) = AddEditCategoryViewModel(
        categoryId        = categoryId,
        getCategoryById   = getCategoryByIdUseCase(),
        addCategory       = addCategoryUseCase(),
        updateCategory    = updateCategoryUseCase(),
    )

    fun settingsViewModel() = SettingsViewModel(
        getUser    = getUserUseCase(),
        updateUser = updateUserUseCase(),
    )
}
