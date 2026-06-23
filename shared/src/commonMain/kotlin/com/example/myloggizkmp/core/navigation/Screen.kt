package com.example.myloggizkmp.core.navigation

sealed class Screen {
    data object Splash         : Screen()
    data object Login          : Screen()
    data object Signup         : Screen()
    data object ForgotPassword : Screen()
    data object Home           : Screen()
    data class TaskDetail(val taskId: String)           : Screen()
    data class AddEditTask(val taskId: String? = null)  : Screen()
    data class CategoryDetail(val categoryId: String)           : Screen()
    data class AddEditCategory(val categoryId: String? = null)  : Screen()
}

object DeepLinks {
    const val SCHEME     = "myloggiz"
    const val HOST_LOGIN = "login"
    const val HOST_HOME  = "home"
}
