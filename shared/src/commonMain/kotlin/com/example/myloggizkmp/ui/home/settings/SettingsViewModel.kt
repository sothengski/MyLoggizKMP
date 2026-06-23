package com.example.myloggizkmp.ui.home.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myloggizkmp.domain.model.User
import com.example.myloggizkmp.domain.usecase.user.GetUserUseCase
import com.example.myloggizkmp.domain.usecase.user.UpdateUserUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsState(
    val user: User = User(),
    val isLoading: Boolean = true,
    val showEditProfile: Boolean = false,
    val editName: String = "",
    val editEmail: String = "",
)

sealed class SettingsIntent {
    data object OpenEditProfile                         : SettingsIntent()
    data object DismissEditProfile                      : SettingsIntent()
    data class UpdateEditName(val name: String)         : SettingsIntent()
    data class UpdateEditEmail(val email: String)       : SettingsIntent()
    data object SaveProfile                             : SettingsIntent()
}

class SettingsViewModel(
    private val getUser: GetUserUseCase,
    private val updateUser: UpdateUserUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            getUser().collect { user ->
                _state.update { it.copy(user = user, isLoading = false) }
            }
        }
    }

    fun dispatch(intent: SettingsIntent) {
        when (intent) {
            SettingsIntent.OpenEditProfile ->
                _state.update { it.copy(showEditProfile = true, editName = it.user.name, editEmail = it.user.email) }
            SettingsIntent.DismissEditProfile ->
                _state.update { it.copy(showEditProfile = false) }
            is SettingsIntent.UpdateEditName ->
                _state.update { it.copy(editName = intent.name) }
            is SettingsIntent.UpdateEditEmail ->
                _state.update { it.copy(editEmail = intent.email) }
            SettingsIntent.SaveProfile ->
                viewModelScope.launch {
                    val updated = _state.value.user.copy(
                        name = _state.value.editName,
                        email = _state.value.editEmail,
                    )
                    updateUser(updated)
                    _state.update { it.copy(showEditProfile = false) }
                }
        }
    }
}
