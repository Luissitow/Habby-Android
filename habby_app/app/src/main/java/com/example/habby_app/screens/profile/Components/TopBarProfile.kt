package com.example.habby_app.views.Perfil.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

import com.example.habby_app.R
import com.example.habby_app.Navigation.Screen

/**
 * Top bar for the profile screen with back, settings, and logout actions.
 * Shows a confirmation dialog before logging out.
 *
 */
@Composable
fun TopNavigationBar(navController: NavController, onLogout: () -> Unit = {}) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorResource(R.color.white))
            .statusBarsPadding()
            .padding(top = 7.dp, bottom = 7.dp)
            .padding(horizontal = 16.dp)
            .height(64.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icono de back
        IconButton(onClick = navController::popBackStack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.size(28.dp),
                tint = colorResource(R.color.black)
            )
        }
        // Row con los iconos derechos
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Icono configuración
            IconButton(onClick = {
                navController.navigate(Screen.Settings.route)
            }) {
                Icon(
                    painter = painterResource(R.drawable.icon_settings),
                    tint = colorResource(R.color.black),
                    contentDescription = "Settings",
                    modifier = Modifier.size(28.dp)
                )
            }

            // Botón logout
            IconButton(onClick = { showLogoutDialog = true }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Cerrar sesion",
                    modifier = Modifier.size(28.dp),
                    tint = Color.Red
                )
            }
        }
    }

    // Dialog de logout
//     if (showLogoutDialog) {
//         androidx.compose.material3.AlertDialog(
//             onDismissRequest = { showLogoutDialog = false },
//             title = { Text("Log out") },
//             text = { Text("Are you sure you want to log out?") },
//             confirmButton = {
//                 TextButton(onClick = {
//                     showLogoutDialog = false
//                     onLogout()
//                 }) {
//                     Text("Yes")
//                 }
//             },
//             dismissButton = {
//                 TextButton(onClick = { showLogoutDialog = false }) {
//                     Text("No")
//                 }
//             }
//         )
//     }
// }
    if (showLogoutDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("log out") },
            text = { Text("Are you sure you want to log out?") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout() // ejecuta logout real
                }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showLogoutDialog = false }) {
                    Text("No")
                }
            }
        )
    }
}

/**
 * Preview of the top bar without real navigation.
 * Helps visualize the component during design time.
 *
 */
@Preview
@Composable
fun TopNavigationBarPreview() {
    // Solo para preview, no navegación real
    androidx.navigation.compose.rememberNavController().let {
        TopNavigationBar(navController = it)
    }
}
