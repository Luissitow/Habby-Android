package com.example.habby_app.presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.ProfileDomain
import com.example.habby_app.data.repository.MissionRepository
import com.example.habby_app.data.repository.LoginRepository
import com.example.habby_app.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Holds UI state for the profile screen and coordinates data fetching with repositories.
 * Exposes reactive stats and loading flags via StateFlow and triggers the initial load.
 *
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository,
    private val loginRepository: LoginRepository
) : ViewModel() {

    private val _stats = MutableStateFlow<List<ProfileDomain>>(emptyList()) // starts empty until first load
    val stats: StateFlow<List<ProfileDomain>> = _stats

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    /**
     * Starts the first stats fetch when the ViewModel is created.
     * Ensures the UI gets data without requiring an explicit user action.
     *
     */
    init {
        loadStats() // trigger initial fetch
    }

    /**
     * Retrieves stats from the repository and updates StateFlows.
     * Toggles loading state while the coroutine runs on viewModelScope.
     *
     */
    fun loadStats() {
        viewModelScope.launch { // launch coroutine in ViewModel scope
            _isLoading.value = true
            _stats.value = repository.getStats()
            _isLoading.value = false
        }
    }

    /**
     * Ends the current session through the login repository.
     * Clears persisted auth so the app returns to the login flow.
     *
     */
    fun logout() {
        loginRepository.logout()
    }
}
