package com.example.habby_app.views.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.habby_app.R

@Composable
fun BottomNavBar(
    selectedTab: String = "home",
    onclickQuizzes: () -> Unit = {},
    onclickMissions: () -> Unit = {},
    onclickHome: () -> Unit = {},
    onclickShop: () -> Unit = {},
    onclickLeaderboard: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Capa de fondo con efecto glassmorfismo
        Surface(
            color = Color.White.copy(alpha = 0.6f),
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .blur(radius = 8.dp)
        ) {
            Spacer(modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
            )
        }

        // Capa de navegación por encima del efecto
        NavigationBar(
            containerColor = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavigationBarItem(
                    selected = selectedTab == "quizzes",
                    onClick = { onclickQuizzes() },
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.navbariconquizzes),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = if (selectedTab == "quizzes") 
                                Color(0xFF53a65a) 
                            else 
                                colorResource(R.color.primary3)
                        )
                    }
                )

                NavigationBarItem(
                    selected = selectedTab == "missions",
                    onClick = { onclickMissions() },
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.navbariconmissions),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = if (selectedTab == "missions") 
                                Color(0xFF53a65a) 
                            else 
                                colorResource(R.color.primary3)
                        )
                    }
                )

                NavigationBarItem(
                    selected = selectedTab == "home",
                    onClick = { onclickHome() },
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.navbariconhome),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = if (selectedTab == "home") 
                                Color(0xFF53a65a) 
                            else 
                                colorResource(R.color.primary3)
                        )
                    }
                )

                NavigationBarItem(
                    selected = selectedTab == "shop",
                    onClick = { onclickShop() },
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.navbariconshop),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = if (selectedTab == "shop") 
                                Color(0xFF53a65a) 
                            else 
                                colorResource(R.color.primary3)
                        )
                    }
                )

                NavigationBarItem(
                    selected = selectedTab == "leaderboard",
                    onClick = { onclickLeaderboard() },
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.navbariconleaderoard),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = if (selectedTab == "leaderboard") 
                                Color(0xFF53a65a) 
                            else 
                                colorResource(R.color.primary3)
                        )
                    }
                )
            }
        }
    }
}