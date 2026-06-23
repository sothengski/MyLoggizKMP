package com.example.myloggizkmp.ui.auth.forgot

sealed class ForgotPasswordIntent {
    data class UpdateEmail(val email: String) : ForgotPasswordIntent()
    data object Submit                        : ForgotPasswordIntent()
}
