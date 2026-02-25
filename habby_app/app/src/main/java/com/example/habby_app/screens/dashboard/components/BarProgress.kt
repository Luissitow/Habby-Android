package com.example.habby_app.views.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProgressBarComponent(
    current: Int,
    total: Int,
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
    backgroundColor: Color = Color(0xFF657893),
    progressColor: Color = Color.White,
    textColor: Color = Color.White,
    textSize: TextUnit = 16.sp,
    showNumbers: Boolean = true,
    cornerRadius: Dp = 50.dp
) {
    val ratio = if (total > 0) (current.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f

    Column(
        modifier = modifier
    ) {
        // Barra de progreso
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(cornerRadius))
                .background(backgroundColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(ratio)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(progressColor)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Texto con números abajo
        if (showNumbers) {
            Text(
                text = "$current/$total",
                fontSize = textSize,
                fontWeight = FontWeight.Bold,
                color = textColor,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Preview(showBackground = false)
@Composable
fun ProgressBarComponentPreview() {
    ProgressBarComponent(
        current = 200,
        total = 300,
        progressColor = Color(0xFF4CAF50),
        backgroundColor = Color(0xFFE0E0E0),
        textColor = Color.Black
    )
}

annotation class BarProgress(val current: Int, val total: Int)
