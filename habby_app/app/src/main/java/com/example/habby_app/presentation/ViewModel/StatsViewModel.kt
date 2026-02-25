package com.example.habby_app.presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.StatsDomain
import com.example.habby_app.data.repository.StatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * View model for the stats section
 * Injects the loadStats() function to get the user stats
 */
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: StatsRepository
) : ViewModel() {

    private val _stats = MutableStateFlow<StatsDomain?>(null)
    val stats: StateFlow<StatsDomain?> = _stats
    // State flow for the stats result

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    // State flow for the loaading function

    init {
        loadStats()
    }

    /**
     * Function to load the current stats of the user
     * Calls the repository to get the stats
     */
    fun loadStats() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _stats.value = repository.getStats()
            } catch (e: Exception) {
                _stats.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }
}