package com.example.habby_app.views.Quizz.CompletarQuizz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.habby_app.Navigation.Screen
import com.example.habby_app.presentation.ViewModel.QuestionViewModel
import com.example.habby_app.views.Quizz.CompletarQuizz.Components.NavigationButtons
import com.example.habby_app.views.Quizz.CompletarQuizz.Components.OptionComponent
import com.example.habby_app.views.Quizz.CompletarQuizz.Components.ProgressIndicator
import com.example.habby_app.views.Quizz.CompletarQuizz.Components.QuestionComponent


/**
 * in this function displays the complete quiz screen with questions and options
 */
@Composable
fun CompletarQuizzScreen(
    navController: NavController,
    quizId: Int,
    viewModel: QuestionViewModel = hiltViewModel(),
    onQuizComplete: (Int, Int) -> Unit = { _, _ -> } // Score y total de preguntas
) {
    val questions by viewModel.questions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedAnswer by viewModel.selectedAnswer.collectAsState()
    val isAnswered by viewModel.isAnswered.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val score by viewModel.score.collectAsState()


    val currentQuestion = questions.getOrNull(currentIndex)

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        // in this function displays all quiz items in a scrollable column
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {

            // in this function shows progress indicator at the top
            item {
                ProgressIndicator(
                    currentQuestion = currentIndex + 1,
                    totalQuestions = questions.size,
                    navController = navController
                )
            }
            // in this function shows the current question

            item {
                currentQuestion?.let { question ->
                    QuestionComponent(quiestion = question)
                }
            }
            // in this function shows the options for the current question

            item {
                currentQuestion?.let { question ->
                    OptionComponent(
                        question = question,
                        selectedAnswer = selectedAnswer,
                        isAnswered = isAnswered,
                        onAnswerSelected = { answer ->
                            viewModel.selectAnswer(answer)
                        }
                    )
                }
            }
            // in this function shows navigation buttons and handles next/finish logic
            item {
                NavigationButtons(
                    onNext = {
                        if (viewModel.isLastQuestion()) {

                            onQuizComplete(score, questions.size)
                            navController.navigate(Screen.FinalScore.createRoute(quizId))
                        } else {
                            viewModel.nextQuestion()
                        }
                    },
                    isFirstQuestion = currentIndex == 0,
                    isLastQuestion = viewModel.isLastQuestion(),
                    isAnswerSelected = isAnswered,
                    navController = navController
                )
            }
        }
    }
}