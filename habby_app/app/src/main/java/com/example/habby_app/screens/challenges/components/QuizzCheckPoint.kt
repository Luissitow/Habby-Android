package com.example.habby_app.views.Quizz.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.habby_app.Domain.QuizzDomain
import com.example.habby_app.R


@Preview
@Composable
fun QuizzCheckPoint(
    modifier: Modifier = Modifier,
    quizzes: QuizzDomain,
    onClick: () -> Unit = {}

) {
    Box(
        modifier = Modifier
            .then(modifier)
            .size(80.dp)
            .background(color = if (quizzes.isCompleted == false)colorResource(R.color.checkpoint_color) else colorResource(R.color.grey), shape = CircleShape)
            .clickable(){onClick()},

        contentAlignment = Alignment.Center,


    ) {
        Icon(
            painter = painterResource(R.drawable.leaf),
            tint = if (quizzes.isCompleted == false)colorResource(R.color.white) else colorResource(R.color.grey_light),
            contentDescription = "Checkpoint",
            modifier = Modifier.size(32.dp)
        )
    }
}