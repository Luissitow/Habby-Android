package com.example.habby_app.presentation.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.QuestionDomain
import com.example.habby_app.Domain.QuizzDomain
import com.example.habby_app.data.repository.QuestionRepository
import com.example.habby_app.data.repository.QuizzRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuestionViewModel @Inject constructor(
    private val repository: QuestionRepository
) : ViewModel() {

    private val _questions = MutableStateFlow<List<QuestionDomain>>(emptyList())
    val questions: StateFlow<List<QuestionDomain>> = _questions

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _selectedAnswer = MutableStateFlow<String?>(null)
    val selectedAnswer: StateFlow<String?> = _selectedAnswer

    private val _isAnswered = MutableStateFlow(false)
    val isAnswered: StateFlow<Boolean> = _isAnswered

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score
    private val _currentQuiz = MutableStateFlow<QuizzDomain?>(null)
    val currentQuiz: StateFlow<QuizzDomain?> = _currentQuiz.asStateFlow()

    /**
     * in this function loads all questions for a specific quiz
     */

    fun loadQuestions(quizId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            Log.d("QuestionVM", "Cargando preguntas para Quiz ID: $quizId")
            // Llamar al repositorio con el ID
            _questions.value = repository.getQuestion(quizId)
            _isLoading.value = false
        }
    }
    /**
     * in this function saves selected answer and checks if it is correct
     */
    fun selectAnswer(answer: String) {
        if (!_isAnswered.value) {
            _selectedAnswer.value = answer
            _isAnswered.value = true

            // Verificar si la respuesta es correcta
            val currentQuestion = _questions.value.getOrNull(_currentQuestionIndex.value)
            if (answer == currentQuestion?.answer) {
                _score.value += 1
                Log.d("score totallllllllllll", "Score totaaaaaaaaaaal: ${_score.value}")
            }
        }
    }

    /**
     * in this function advances to the next question and resets answer state
     */

    fun nextQuestion() {
        // Avanzar a la siguiente pregunta
        if (_currentQuestionIndex.value < _questions.value.size - 1) {
            _currentQuestionIndex.value++
            _selectedAnswer.value = null
            _isAnswered.value = false
        }
    }

    /**
     * in this function sets the current quiz being played
     */
    fun setCurrentQuiz(quiz: QuizzDomain) {
        _currentQuiz.value = quiz
    }

    /**
     * in this function returns the current question
     */
    fun getCurrentQuestion(): QuestionDomain? {
        return _questions.value.getOrNull(_currentQuestionIndex.value)
    }

    /**
     * in this function checks if the current question is the last one
     */

    fun isLastQuestion(): Boolean {
        return _currentQuestionIndex.value == _questions.value.size - 1
    }
    /**
     * in this function returns total number of questions in the quiz
     */
    fun getTotalQuestions(): Int {
        return _questions.value.size
    }


    /**
     * in this function returns the current score
     */
    fun getScore(): Int {
        return _score.value
    }

    /**
     * in this function resets the quiz state to start over
     */
    fun resetQuiz() {
        Log.d("QuestionVM", " Reiniciando quiz - Score anterior: ${_score.value}")

        // Resetear índice de pregunta a la primera
        _currentQuestionIndex.value = 0

        // Limpiar respuesta seleccionada
        _selectedAnswer.value = null

        // Marcar como no respondida
        _isAnswered.value = false

        // Resetear score a 0
        _score.value = 0

        Log.d("QuestionVM", "Quiz reiniciado - Pregunta: ${_currentQuestionIndex.value}, Score: ${_score.value}")
    }

    /**
     * in this function clears all quiz state completely
     */
    fun clearQuizState() {
        _questions.value = emptyList()
        _currentQuestionIndex.value = 0
        _selectedAnswer.value = null
        _isAnswered.value = false
        _score.value = 0
        _currentQuiz.value = null
        Log.d("QuestionVM", "Estado del quiz completamente limpiado")
    }


}