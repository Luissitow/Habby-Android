package com.example.habby_app.views.Quizz.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.habby_app.R



@Composable
fun BackGroundImageQuizzes(
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(R.drawable.roadmapfinal3),
        contentDescription = "Quizz Screen",
        alignment = Alignment.Center, // Centra la imagen
        modifier = modifier
    )
}