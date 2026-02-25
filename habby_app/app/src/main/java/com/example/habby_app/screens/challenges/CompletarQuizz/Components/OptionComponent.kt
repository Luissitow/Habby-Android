package com.example.habby_app.views.Quizz.CompletarQuizz.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habby_app.Domain.QuestionDomain
import com.example.habby_app.R

@Composable
fun OptionComponent(
    question: QuestionDomain,
    selectedAnswer: String?,
    isAnswered: Boolean,
    onAnswerSelected: (String) -> Unit
) {

    val allAnswers = mutableListOf(question.answer)
    allAnswers.addAll(question.wrongAnswers.split(",").map { it.trim() })


    val shuffledAnswers = allAnswers.shuffled()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        shuffledAnswers.forEachIndexed { index, answer ->

            val borderColor = when {
                !isAnswered -> colorResource(R.color.grey_light)
                answer == question.answer -> Color.Green
                answer == selectedAnswer && answer != question.answer -> Color.Red
                else -> colorResource(R.color.grey_light)
            }



            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .background(color = Color.White, shape = RoundedCornerShape(16.dp))
                    .border(2.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
                    .clickable(enabled = !isAnswered) {
                        onAnswerSelected(answer)
                    }
            ) {
                Text(
                    text = answer,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    color = Color.Black,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
        }
    }
}