package com.example.myloggizkmp.ui.auth.signup

sealed class SignupIntent {
    data class UpdateName(val name: String)                        : SignupIntent()
    data class UpdateEmail(val email: String)                      : SignupIntent()
    data class UpdatePassword(val password: String)                : SignupIntent()
    data class UpdateConfirmPassword(val confirmPassword: String)  : SignupIntent()
    data object Submit                                             : SignupIntent()
}
