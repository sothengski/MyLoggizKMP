package com.example.myloggizkmp.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    // One-shot event consumed by the UI to trigger navigation.
    private val _loginSuccess = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loginSuccess: SharedFlow<Unit> = _loginSuccess.asSharedFlow()

    fun dispatch(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.UpdateEmail ->
                _state.update { it.copy(email = intent.email, emailError = null) }

            is LoginIntent.UpdatePassword ->
                _state.update { it.copy(password = intent.password, passwordError = null) }

            LoginIntent.Submit -> validate()
        }
    }

    private fun validate() {
        val s = _state.value
        val emailErr  = if (s.email.isBlank()) LoginFieldError.Required else null
        val passErr   = if (s.password.length < 6) LoginFieldError.PasswordTooShort else null

        if (emailErr != null || passErr != null) {
            _state.update { it.copy(emailError = emailErr, passwordError = passErr) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            delay(600) // simulate network round-trip
            _state.update { it.copy(isLoading = false) }
            _loginSuccess.emit(Unit)
        }
    }
}
