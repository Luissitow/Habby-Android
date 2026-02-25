package com.example.habby_app.views.Quizz

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.habby_app.views.home.components.BottomNavBar
import com.example.habby_app.R
import com.example.habby_app.presentation.ViewModel.AuthViewModel
import com.example.habby_app.presentation.ViewModel.LeaderboardViewModel
import com.example.habby_app.presentation.ViewModel.ProfileViewModel
import com.example.habby_app.presentation.ViewModel.QuizzViewModel
import com.example.habby_app.views.Quizz.components.BackGroundImageQuizzes
import com.example.habby_app.views.Quizz.components.Modal
import com.example.habby_app.views.Quizz.components.QuizzCheckPoint
import com.example.habby_app.views.missions.components.TopNavigationBar

@SuppressLint("InvalidColorHexValue")
@Composable
fun QuizzScreen(
    modifier: Modifier = Modifier,
    viewModel: QuizzViewModel = hiltViewModel(),
    navController: NavController,
    onMissionClick: () -> Unit = {},
    onclickQuizzes: () -> Unit = {},
    onclickMissions: () -> Unit = {},
    onclickHome: () -> Unit = {},
    onclickShop: () -> Unit = {},
    onclickLeaderboard: () -> Unit = {},
    viewModel1: ProfileViewModel = hiltViewModel(),
    viewModel2: AuthViewModel = hiltViewModel()
) {
    val quizzes by viewModel.quizzes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isLoggedIn by viewModel2.isLoggedIn.collectAsState()

    var showModal by remember { mutableStateOf(false) }
    var selectedQuizId by remember { mutableStateOf(0) }


    val checkpointPositions = remember { mutableMapOf<Int, Float>() }

    val density = LocalDensity.current
    val configuration = LocalConfiguration.current

    val stats by viewModel1.stats.collectAsState()

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            viewModel.loadQuizzes()
        }
    }

    LaunchedEffect(quizzes) {
        Log.d("QuizzScreen", "Quizzes cargados: ${quizzes.size}")
        quizzes.forEachIndexed { index, quiz ->
            Log.d("QuizzScreen", "Quiz $index - ID: ${quiz.idQuizz}, Category: ${quiz.category}")
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        topBar = { TopNavigationBar(navController = navController, stats = stats.firstOrNull()) },
        bottomBar = {
            BottomNavBar(
                selectedTab = "quizzes",
                onclickQuizzes = onclickQuizzes,
                onclickMissions = onclickMissions,
                onclickHome = onclickHome,
                onclickShop = onclickShop,
                onclickLeaderboard = onclickLeaderboard
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = colorResource(R.color.bg_quizz)),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    items(quizzes.size) { index ->
                        val quiz = quizzes[index]

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(400.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BackGroundImageQuizzes(
                                modifier = Modifier.fillMaxWidth() .fillMaxHeight()
                            )
                            // --- Checkpoint del quiz donde el usuario puede interactuar ---
                            QuizzCheckPoint(
                                modifier = Modifier
                                    .onGloballyPositioned { coordinates ->
                                        checkpointPositions[quiz.idQuizz] = coordinates.positionInRoot().y
                                        Log.d("QuizzScreen", "Checkpoint ${quiz.idQuizz} Y position: ${coordinates.positionInRoot().y}")
                                    },
                                onClick = {
                                    Log.d("QuizzScreen", "Checkpoint $index clicked - ID: ${quiz.idQuizz}")
                                    selectedQuizId = quiz.idQuizz
                                    showModal = true
                                },
                                quizzes = quiz,

                            )
                        }
                    }
                }
            }


            if (showModal) {
                val selectedQuiz = quizzes.find { it.idQuizz == selectedQuizId }
                val checkpointY = checkpointPositions[selectedQuizId] ?: 0f
                if (selectedQuiz != null) {
                    Log.d("QuizzScreen", "Mostrando modal en posición Y: $checkpointY")
                    Modal(
                        navController = navController,
                        quizzes = selectedQuiz,
                        onDismiss = {
                            showModal = false
                        },
                        onStartQuizz = {
                            showModal = false
                        },
                        offsetY = checkpointY.toInt()
                    )
                } else {
                    Log.e("QuizzScreen", "ERROR: No se encontró quiz con ID: $selectedQuizId")
                    showModal = false
                }
            }
        }
    }
}