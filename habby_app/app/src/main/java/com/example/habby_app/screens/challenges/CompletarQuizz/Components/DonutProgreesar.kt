package com.example.habby_app.views.Quizz.CompletarQuizz.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.min

@Composable
fun DonutProgressBar(progress: Float, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(120.dp)
    ) {
        // Fondo
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color.LightGray, shape = CircleShape)
        )

        androidx.compose.foundation.Canvas(modifier = Modifier.matchParentSize()) {
            val sweepAngle = 360 * progress
            val strokeWidth = 16.dp.toPx()
            val diameter = min(size.width, size.height)
            drawArc(
                color = Color(0xFF4CAF50),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )
        }

        Text(
            text = "${(progress * 100).toInt()}%",
            color = Color.Black
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DonutProgressBarPreview() {
    DonutProgressBar(progress = 0.65f)
}
