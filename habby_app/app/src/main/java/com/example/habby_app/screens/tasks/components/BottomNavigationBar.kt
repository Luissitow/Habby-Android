package com.example.financeapp.Activities.DashboardActivity.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.habby_app.R


@Composable
fun BottomNavBar(
    onclickQuizzes: () -> Unit = {},
    onclickMissions: () -> Unit = {},
    onclickHome: () -> Unit = {},
    onclickShop: () -> Unit = {},
    onclickLeaderboard: () -> Unit = {}
) {
    NavigationBar(
        containerColor = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationBarItem(
                selected = false,
                onClick = {onclickQuizzes()},
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.navbariconquizzes),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = colorResource(R.color.primary3)
                    )
                },

            )

            NavigationBarItem(
                selected = false,
                onClick = {onclickMissions()},
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.navbariconmissions),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = colorResource(R.color.primary3)
                    )
                },

            )

            NavigationBarItem(
                selected = false,
                onClick = {onclickHome()},
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.navbariconhome),
                        contentDescription = null,
                        modifier = Modifier.size(42.dp),
                        tint = colorResource(R.color.primary3)
                    )
                },

            )

            NavigationBarItem(
                selected = false,
                onClick = {onclickShop()},
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.navbariconshop),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = colorResource(R.color.primary3)
                    )
                },

            )

            NavigationBarItem(
                selected = false,
                onClick = {onclickLeaderboard()},
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.navbariconleaderoard),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = colorResource(R.color.primary3)
                    )
                },

            )
        }
    }
}
