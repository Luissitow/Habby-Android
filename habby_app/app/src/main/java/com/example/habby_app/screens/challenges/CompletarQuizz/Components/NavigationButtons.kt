package com.example.habby_app.views.Quizz.CompletarQuizz.Components


import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.habby_app.R

@Composable
fun NavigationButtons(
    navController: NavController,
    onNext: () -> Unit,
    isFirstQuestion: Boolean,
    isLastQuestion: Boolean,
    isAnswerSelected: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {



        Spacer(modifier = Modifier.width(16.dp))


        Button(
            onClick = onNext,
            modifier = Modifier.weight(1f),
            enabled = isAnswerSelected,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.primary1),
                disabledContainerColor = colorResource(R.color.grey_light),
                disabledContentColor = Color.White
            )
        ) {
            Text(if (isLastQuestion) "Finalizar" else "Siguiente", color = Color.White)
        }
    }
}