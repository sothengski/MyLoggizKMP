package com.example.myloggizkmp.ui.auth.signup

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

class SignupViewModel : ViewModel() {

    private val _state = MutableStateFlow(SignupState())
    val state: StateFlow<SignupState> = _state.asStateFlow()

    private val _signupSuccess = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val signupSuccess: SharedFlow<Unit> = _signupSuccess.asSharedFlow()

    fun dispatch(intent: SignupIntent) {
        when (intent) {
            is SignupIntent.UpdateName ->
                _state.update { it.copy(name = intent.name, nameError = null) }
            is SignupIntent.UpdateEmail ->
                _state.update { it.copy(email = intent.email, emailError = null) }
            is SignupIntent.UpdatePassword ->
                _state.update { it.copy(password = intent.password, passwordError = null) }
            is SignupIntent.UpdateConfirmPassword ->
                _state.update { it.copy(confirmPassword = intent.confirmPassword, confirmPasswordError = null) }
            SignupIntent.Submit -> validate()
        }
    }

    private fun validate() {
        val s = _state.value
        val nameErr = if (s.name.isBlank()) "Name is required" else null
        val emailErr = when {
            s.email.isBlank() -> "Email is required"
            !s.email.contains("@") -> "Enter a valid email"
            else -> null
        }
        val passErr = if (s.password.length < 6) "Password must be at least 6 characters" else null
        val confirmErr = if (s.password != s.confirmPassword) "Passwords do not match" else null

        if (nameErr != null || emailErr != null || passErr != null || confirmErr != null) {
            _state.update {
                it.copy(
                    nameError = nameErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    confirmPasswordError = confirmErr,
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            delay(800)
            _state.update { it.copy(isLoading = false) }
            _signupSuccess.emit(Unit)
        }
    }
}
