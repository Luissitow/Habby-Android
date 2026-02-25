package com.example.habby_app.presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.UserDomain
import com.example.habby_app.data.repository.AuthManager
import com.example.habby_app.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**

This ViewModel manages the state and business logic for user settings and profile editing functionality

SettingsViewModel handles user data updates, password changes, and UI state management for settings screens
*
 */

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authManager: AuthManager,
    private val profileRepository: ProfileRepository
): ViewModel() {

    private val _user = MutableStateFlow<UserDomain?>(null)
    val user: StateFlow<UserDomain?> = _user

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _passwordChanged = MutableStateFlow(false)
    val passwordChanged: StateFlow<Boolean> = _passwordChanged

    // Ephemeral events for UI (snackbars) - SharedFlow prevents re-emission on recomposition
    sealed class UiEvent {
        data class Success(val message: String): UiEvent()
        data class Error(val message: String): UiEvent()
    }
    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents: SharedFlow<UiEvent> = _uiEvents

    init {
        loadUser()
    }

    /**
    
    This function loads current user data from the authentication manager
    
    loadUser retrieves user information and updates the UI state
    *
     */
    fun loadUser() {
        _user.value = authManager.getUser()
    }

    /**
    
    This function updates user profile information with validation and error handling
    
    updateUser sends profile data to repository and manages loading states and UI events
    *
     */
    fun updateUser(name: String, email: String, gender: String?, dateOfBirth: String?) {
        val current = _user.value ?: return
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            _error.value = null
            val result = profileRepository.updateUser(name, email, gender, dateOfBirth)
            result.onSuccess { updated ->
                _user.value = updated
                _uiEvents.emit(UiEvent.Success("Profile updated"))
            }.onFailure { e ->
                _error.value = e.message
                _uiEvents.emit(UiEvent.Error(e.message ?: "Error updating"))
            }
            _isSaving.value = false
        }
    }

    /**
    
    This function changes user password with validation and loading state management
    
    changePassword sends new password to repository and emits UI events for user feedback
    *
     */
    fun changePassword(newPassword: String) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            _error.value = null
            _passwordChanged.value = false
            val result = profileRepository.changePassword(newPassword)
            result.onSuccess {
                _passwordChanged.value = true
                _uiEvents.emit(UiEvent.Success("Password changed"))
            }.onFailure { e ->
                _error.value = e.message
                _uiEvents.emit(UiEvent.Error(e.message ?: "Error changing password"))
            }
            _isSaving.value = false
        }
    }
}
