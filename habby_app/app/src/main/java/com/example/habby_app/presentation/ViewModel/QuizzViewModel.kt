package com.example.habby_app.presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.QuizzDomain
import com.example.habby_app.data.repository.MissionRepository
import com.example.habby_app.data.repository.QuizzRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 *
 * in this class ViewModel that manages quizzes in the presentation layer of the application.
 * in the code: interacts with QuizzRepository to load quizzes, complete quizzes,
 * and exposes state flows for the UI to observe.
 *
 */
@HiltViewModel
class QuizzViewModel @Inject constructor(
    private val repository: QuizzRepository
) : ViewModel() {

    private val _quizz = MutableStateFlow<List<QuizzDomain>>(emptyList())
    val quizzes: StateFlow<List<QuizzDomain>> = _quizz

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading


    private val _isCompletingQuiz = MutableStateFlow(false)
    val isCompletingQuiz: StateFlow<Boolean> = _isCompletingQuiz
    private val _completionMessage = MutableStateFlow<String?>(null)
    val completionMessage: StateFlow<String?> = _completionMessage

    private val _completionError = MutableStateFlow<String?>(null)
    val completionError: StateFlow<String?> = _completionError

    private val _selectedQuiz = MutableStateFlow<QuizzDomain?>(null)
    val selectedQuiz: StateFlow<QuizzDomain?> = _selectedQuiz

    /**
     * in this function called during initialization to load the quizzes.
     */
    init {
        loadQuizzes()
    }

    /**
     * in this function loads all quizzes from the repository and updates the state flows.
     */
    fun loadQuizzes() {
        viewModelScope.launch {
            _isLoading.value = true
            _quizz.value = repository.getQuizzes()
            _isLoading.value = false
        }
    }

    /**
     * in this function completes a quiz with the given ID, updates messages and errors,
     * and reloads quizzes to reflect changes.
     */
    fun completeQuiz(quizId: Int) {
        viewModelScope.launch {
            _isCompletingQuiz.value = true
            _completionError.value = null
            _completionMessage.value = null

            repository.completeQuiz(quizId)
                .onSuccess { message ->
                    _completionMessage.value = message
                    loadQuizzes()
                }
                .onFailure { exception ->
                    _completionError.value = exception.message
                }

            _isCompletingQuiz.value = false
        }
    }

    /**
     * in this function clears the completion message state.
     */
    fun clearCompletionMessage() {
        _completionMessage.value = null
    }

    /**
     * in this function clears the completion error state.
     */
    fun clearCompletionError() {
        _completionError.value = null
    }

    /**
     * in this function sets the currently selected quiz.
     */
    fun setSelectedQuiz(quiz: QuizzDomain) {
        _selectedQuiz.value = quiz
    }
}