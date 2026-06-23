package com.example.myloggizkmp.ui.auth.forgot

data class ForgotPasswordState(
    val email: String = "",
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val successMessage: String? = null,
)
