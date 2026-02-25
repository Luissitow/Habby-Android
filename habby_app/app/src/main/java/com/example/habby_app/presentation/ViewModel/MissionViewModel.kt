package com.example.habby_app.presentation.ViewModel.MissionViewModel

import com.example.habby_app.data.repository.MissionRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.MissionDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 *
 *
 * Viewmodel that manages the mission information
 *
 *
 * repository Provides the Mission Data
 * Create a ViewModel with MissionRepository
 *
 */

@HiltViewModel
class MissionViewModel @Inject constructor(
    private val repository: MissionRepository
) : ViewModel() {

    //Saves Missions of the MissionDomain type
    private val _missions = MutableStateFlow<List<MissionDomain>>(emptyList())
    val missions: StateFlow<List<MissionDomain>> = _missions

    //Saves the loading state in a boolean type
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    //Save the mission if it is in progress to be completed
    private val _isCompletingMission = MutableStateFlow(false)
    val isCompletingMission: StateFlow<Boolean> = _isCompletingMission

    //Save message of the completed mission
    private val _completionMessage = MutableStateFlow<String?>(null)
    val completionMessage: StateFlow<String?> = _completionMessage

    //Save mission error message
    private val _completionError = MutableStateFlow<String?>(null)
    val completionError: StateFlow<String?> = _completionError

    init {
        loadMissions()
    }

    /**
     *Gets the missions from the repository and updates the _isLoding property
     */

    fun loadMissions() {
        viewModelScope.launch {
            _isLoading.value = true
            _missions.value = repository.getMissions()
            _isLoading.value = false
        }
    }

    /**
     * Marks the mission as completed and updates it in the repository
     */

    fun completeMission(missionId: Int) {
        viewModelScope.launch {
            _isCompletingMission.value = true
            _completionError.value = null
            _completionMessage.value = null

            //Updates the repository according to the Missions ID
            repository.completeMission(missionId)

                //Updates _completionMessage if is correct
                .onSuccess { message ->
                    _completionMessage.value = message

                    loadMissions()
                }

                //Updates _completionError if there is an error
                .onFailure { exception ->
                    _completionError.value = exception.message
                }

            _isCompletingMission.value = false
        }
    }


    fun clearCompletionMessage() {
        _completionMessage.value = null
    }

    fun clearCompletionError() {
        _completionError.value = null
    }

    /**
     *
     * In this function Randomly shuffles the order of missions displayed in the application.
     *  Takes the current list of missions stored in the _missions variable,
     * applies the Kotlin "shuffled()" function to randomize their order,
     * and updates the _missions state with the new shuffled list.
     *
     */
    fun ShuffleMissions() {
        _missions.value = _missions.value.shuffled()
    }
}