package com.example.myloggizkmp.ui.auth

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    // null = no error; non-null = error message key resolved by the UI layer
    val emailError: LoginFieldError? = null,
    val passwordError: LoginFieldError? = null,
)

// Error types kept as enum so the UI can map them to localised strings.
enum class LoginFieldError { Required, PasswordTooShort }
