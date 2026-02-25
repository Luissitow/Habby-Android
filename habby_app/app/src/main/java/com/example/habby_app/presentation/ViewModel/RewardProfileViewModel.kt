package com.example.habby_app.presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.ProfileRewardDomain
import com.example.habby_app.data.repository.MissionRepository
import com.example.habby_app.data.repository.RewardProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


/**
 * in this function handles user profile rewards and loading state
 */
@HiltViewModel
class RewardProfileViewModel @Inject constructor(
    private val repository: RewardProfileRepository
) : ViewModel() {

    private val _rewards = MutableStateFlow<List<ProfileRewardDomain>>(emptyList())
    val rewards: StateFlow<List<ProfileRewardDomain>> = _rewards

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading


    /**
     * in this function loads rewards for the current user
     */
    init {
        loadRewards()
    }

    /**
     * in this function fetches rewards from repository and updates state
     */
    fun loadRewards() {
        viewModelScope.launch {
            _isLoading.value = true
            _rewards.value = repository.getRewards()
            _isLoading.value = false
        }
    }

}