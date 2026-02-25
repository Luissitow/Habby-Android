package com.example.habby_app.presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.LeaderBoardDomain
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.data.repository.LeaderboardRepository
import com.example.habby_app.data.repository.MissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * in this function handles fetching and storing leaderboard data for the UI
 */
@HiltViewModel
class LeaderboardViewModel

@Inject constructor(
    private val repository: LeaderboardRepository
) : ViewModel() {

    private val _leaderboard = MutableStateFlow<List<LeaderBoardDomain>>(emptyList())
    val leaderboard: StateFlow<List<LeaderBoardDomain>> = _leaderboard

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading


    /**
     * in this function loads leaderboard data from repository and updates state
     */
    init {
        loadMissions()
    }


    /**
     * in this function fetches leaderboard and updates loading state
     */
    fun loadMissions() {
        viewModelScope.launch {
            _isLoading.value = true
            _leaderboard.value = repository.getLeaderboard()
            _isLoading.value = false
        }
    }


}