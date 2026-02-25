package com.example.habby_app.views.Splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import kotlin.math.sin
import com.example.habby_app.R

@Composable
fun SplashScreen(navController: NavHostController) {
    // Estados para las animaciones
    var startAnimation by remember { mutableStateOf(false) }


    val logoScale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "logoAlpha"
    )

    val textAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 1200,
            delayMillis = 400,
            easing = FastOutSlowInEasing
        ),
        label = "textAlpha"
    )


    val infiniteTransition = rememberInfiniteTransition(label = "infiniteRotation")
    val logoRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 20000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "logoRotation"
    )

    val particleAnimation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 3000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "particleAnimation"
    )


    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF81C784),
            Color(0xFF66BB6A),
            Color(0xFF4CAF50)
        )
    )


    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2000)
        navController.navigate("intro1") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient),
        contentAlignment = Alignment.Center
    ) {


        repeat(12) { index ->
            val isLeftSide = index < 6
            val baseX = if (isLeftSide) 20 + (index * 40) else 200 + ((index - 6) * 50)
            val baseY = 80 + (index % 4) * 120

            FloatingParticle(
                modifier = Modifier
                    .offset(
                        x = baseX.dp,
                        y = baseY.dp
                    ),
                animationProgress = particleAnimation,
                delay = index * 0.3f
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {


            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(300.dp)
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                        alpha = logoAlpha

                    }
            ) {

                Image(
                    painter = painterResource(R.drawable.onboardingimage),
                    contentDescription = "habby Logo",
                    modifier = Modifier
                        .size(280.dp)

                )
            }

            Spacer(modifier = Modifier.height(32.dp))


            Text(
                text = "habby",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(textAlpha)
                    .graphicsLayer {
                        translationY = if (startAnimation) 0f else 50f
                    }
            )

            Spacer(modifier = Modifier.height(8.dp))


            Text(
                text = "Feel good doing good",
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(textAlpha * 0.8f)
                    .graphicsLayer {
                        translationY = if (startAnimation) 0f else 30f
                    }
            )

            Spacer(modifier = Modifier.height(64.dp))


        }
    }
}

@Composable
fun FloatingParticle(
    modifier: Modifier = Modifier,
    animationProgress: Float,
    delay: Float
) {
    val adjustedProgress = ((animationProgress + delay) % 1f)
    val yOffset = sin(adjustedProgress * 2 * Math.PI) * 20

    Box(
        modifier = modifier
            .size(8.dp)
            .offset(y = yOffset.dp)
            .background(
                Color.White.copy(alpha = 0.3f),
                CircleShape
            )
            .alpha(0.6f + 0.4f * sin(adjustedProgress * Math.PI).toFloat())
    )
}

