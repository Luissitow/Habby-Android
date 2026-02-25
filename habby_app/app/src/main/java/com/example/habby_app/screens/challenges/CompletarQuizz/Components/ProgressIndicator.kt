package com.example.habby_app.views.Quizz.CompletarQuizz.Components


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.habby_app.Navigation.Screen
import com.example.habby_app.R

@Composable
fun ProgressIndicator(
    currentQuestion: Int,
    totalQuestions: Int,
    navController: NavController
) {
    if (totalQuestions > 0) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Spacer(modifier = Modifier.width(12.dp))

            // Círculo gris con X en el centro
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color = Color(0xFFE8E8E8), shape = CircleShape)
                    .clickable {
                        navController.navigate(Screen.RouteQuizzes.route) {
                            popUpTo(Screen.RouteQuizzes.route) { inclusive = true }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar quiz",
                    tint = Color(0xFF828282),
                    modifier = Modifier
                        .size(22.dp)
                        .scale(1.2f) // hace la X más gruesa visualmente
                )
            }

            // Barra de progreso
            LinearProgressIndicator(
                progress = { currentQuestion.toFloat() / totalQuestions.toFloat() },
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp),
                color = Color(0xFF53A65A), // Verde personalizado
                trackColor = Color(0xFFE0E0E0)
            )
        }
    }
}