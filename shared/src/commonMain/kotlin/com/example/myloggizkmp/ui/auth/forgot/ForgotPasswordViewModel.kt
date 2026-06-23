package com.example.myloggizkmp.ui.auth.forgot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ForgotPasswordViewModel : ViewModel() {

    private val _state = MutableStateFlow(ForgotPasswordState())
    val state: StateFlow<ForgotPasswordState> = _state.asStateFlow()

    fun dispatch(intent: ForgotPasswordIntent) {
        when (intent) {
            is ForgotPasswordIntent.UpdateEmail ->
                _state.update { it.copy(email = intent.email, emailError = null, successMessage = null) }
            ForgotPasswordIntent.Submit -> submit()
        }
    }

    private fun submit() {
        val s = _state.value
        if (s.email.isBlank() || !s.email.contains("@")) {
            _state.update { it.copy(emailError = "Enter a valid email address") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            delay(1000)
            _state.update { it.copy(isLoading = false, successMessage = "Reset link sent! Check your email.") }
        }
    }
}
