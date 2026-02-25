package com.example.habby_app.views.Quizz.CompletarQuizz.Components

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.habby_app.R
import com.example.habby_app.presentation.ViewModel.QuestionViewModel
import com.example.habby_app.presentation.ViewModel.QuizzViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FinalScorePreview(
    navController: NavController,
    viewModel: QuestionViewModel = hiltViewModel(),
    quizId: Int,
    qviewModel: QuizzViewModel = hiltViewModel()
) {
    val isCompletingQuiz by qviewModel.isCompletingQuiz.collectAsState()
    val completionMessage by qviewModel.completionMessage.collectAsState()
    val completionError by qviewModel.completionError.collectAsState()
    val quiz by viewModel.currentQuiz.collectAsState()
    val score by viewModel.score.collectAsState()
    val questions by viewModel.questions.collectAsState()

    val scope = rememberCoroutineScope()

    // Congelamos los valores de score y finalTotal en el momento en que se calculan
    val finalScore = remember { score }
    val finalTotal = remember { questions.size }

    val progress = if (finalTotal > 0) finalScore.toFloat() / finalTotal else 0f
    val allCorrect = finalScore == finalTotal && finalTotal > 0

    Log.d("FinalScore", "Quiz ID: $quizId, Score: $score, Total: $finalTotal, All Correct: $allCorrect")

    // ✅ Observar completionMessage para navegar DESPUÉS de completar
    LaunchedEffect(completionMessage) {
        if (completionMessage != null) {
            Log.d("FinalScore", "Quiz completed successfully: $completionMessage")

            // Esperar un momento para que el backend y la UI se actualicen
            delay(800)

            // Limpiar el mensaje
            qviewModel.clearCompletionMessage()

            // AHORA sí navegar
            Log.d("FinalScore", "Navigating back to quizzes...")
            navController.navigate("route_quizzes") {
                popUpTo("route_quizzes") { inclusive = true }
            }
        }
    }

    // Mostrar error si falla
    LaunchedEffect(completionError) {
        if (completionError != null) {
            Log.e("FinalScore", "Error completing quiz: $completionError")
            // El error se muestra en la UI abajo
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Mensaje condicional basado en el resultado
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(
                    color = if (allCorrect) colorResource(R.color.grey_light) else Color(0xFFFFEBEE),
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (allCorrect) {
                    Text(
                        text = "Congratulations!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF4CAF50)
                    )
                    Text(
                        text = "You have completed the quiz successfully.",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                    )
                } else {
                    Text(
                        text = "¡Try Again!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFD32F2F)
                    )
                    Text(
                        text = "You need to get all answers correct to complete the quiz.",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF666666)
                    )
                }
            }
        }

        if(!allCorrect){
            Image(
                painter = painterResource(R.drawable.quizzincorrect),
                contentDescription = "Final Score Image",
                modifier = Modifier
                    .offset(y = (-8).dp)
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(horizontal = 20.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Image(
                painter = painterResource(R.drawable.onboardingimage2),
                contentDescription = "Final Score Image",
                modifier = Modifier
                    .offset(y = (-18).dp)
                    .fillMaxWidth()
                    .height(250.dp)
                    .padding(horizontal = 20.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Círculo de progreso con texto
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(140.dp)
        ) {
            // Círculo de fondo
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.LightGray, shape = CircleShape)
            )

            // Arco de progreso
            androidx.compose.foundation.Canvas(modifier = Modifier.matchParentSize()) {
                val percentage = if (finalTotal > 0) score.toFloat() / finalTotal else 0f
                val sweepAngle = 360f * percentage
                val strokeWidth = 16.dp.toPx()

                drawArc(
                    color = if (allCorrect) Color(0xFF4CAF50) else Color(0xFFFF5252),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth)
                )
            }

            // Texto en el centro mostrando el score
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$score/$finalTotal",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (allCorrect) Color(0xFF4CAF50) else Color(0xFFFF5252)
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mensaje de error si existe
        completionError?.let { error ->
            Text(
                text = error,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Mensaje adicional si no todas las respuestas son correctas
        if (!allCorrect) {
            Text(
                text = "Check your answers and try again",
                color = Color(0xFFD32F2F),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Botones según el resultado
        if (allCorrect) {
            // Botón de completar (solo si todas las respuestas son correctas)
            Button(
                onClick = {
                    if (quizId != -1 && !isCompletingQuiz) {
                        Log.d("FinalScore", "🎯 Starting to complete Quiz ID: $quizId")
                        qviewModel.completeQuiz(quizId)

                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(44.dp)
                    .fillMaxWidth(),
                enabled = !isCompletingQuiz && quizId != -1,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.primary1),
                    contentColor = Color.White,
                    disabledContainerColor = Color.Gray,
                    disabledContentColor = Color.White
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isCompletingQuiz) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Completing...",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "Complete and back to quizzes",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            // Botón de reintentar (si hay respuestas incorrectas)
            Button(
                onClick = {
                    // Reiniciar el quiz
                    viewModel.resetQuiz()
                    navController.popBackStack()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(44.dp)
                    .fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF5252),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Retry quiz",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}