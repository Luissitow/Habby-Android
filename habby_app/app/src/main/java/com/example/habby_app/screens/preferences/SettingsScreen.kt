package com.example.habby_app.views.Settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.habby_app.R
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.habby_app.presentation.ViewModel.SettingsViewModel
import com.example.habby_app.Navigation.Screen
import com.example.habby_app.util.DateUtils

/**

This screen displays the main settings interface where users can view and navigate to edit their profile information

SettingsScreen provides a central hub for user settings with navigation to personal information and security options
*
 */

@Composable
fun SettingsScreen(navController: NavController, viewModel: SettingsViewModel = hiltViewModel()) {
    val scroll = rememberScrollState()
    val user by viewModel.user.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val error by viewModel.error.collectAsState()
    // Navigation to other screens without dialog

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(error) {
        error?.let { snackbarHostState.showSnackbar(it) }
    }
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.drawable.fondoeditarperfil),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(start = 18.dp, end = 18.dp, bottom = 8.dp)
        ) {
            TopBar(navController)
            Spacer(Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Image(
                        painter = painterResource(R.drawable.profileimage),
                        contentDescription = "Profile Image",
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(Modifier.height(16.dp))

                    // Personal information section with edit navigation
                    PillHeader(text = "Personal Information", onEdit = { navController.navigate(Screen.SettingsEditInfo.route) })
                    Spacer(Modifier.height(12.dp))

                    LabelValue(label = "Name", value = user?.name ?: "-")
                    Spacer(Modifier.height(12.dp))
                    LabelValue(label = "Email", value = user?.email ?: "-")
                    Spacer(Modifier.height(12.dp))
                    LabelValue(label = "Gender", value = user?.gender ?: "-")
                    Spacer(Modifier.height(12.dp))
                    LabelValue(label = "Date of Birth", value = DateUtils.displayDate(user?.dateOfBirth) ?: "-")

                    Spacer(Modifier.height(28.dp))

                    // Security and privacy section with edit navigation
                    PillHeader(text = "Security and Privacy", onEdit = { navController.navigate(Screen.SettingsSecurity.route) })
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

/**

This function creates the top navigation bar with centered title and back navigation

TopBar provides consistent navigation header for settings screen with proper styling and spacing
*
 */

@Composable
private fun TopBar(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding() 
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.size(26.dp),
                tint = colorResource(R.color.black)
            )
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(
                text = "Settings",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorResource(R.color.black)
            )
        }
        Spacer(Modifier.width(48.dp))
    }
}

/**

This function creates reusable section headers with optional edit functionality

PillHeader provides styled section dividers with edit buttons for settings categories
*
 */

// Reusable pill header (visually selected)
@Composable
private fun PillHeader(text: String, onEdit: (() -> Unit)? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFF1F4F8))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = colorResource(R.color.black),
            modifier = Modifier.weight(1f)
        )
        if (onEdit != null) {
            IconButton(onClick = onEdit, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit",
                    tint = colorResource(R.color.black),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun LabelValue(label: String, value: String) {
    Column {
        Text(label, fontSize = 13.sp, color = Color.Gray)
        Spacer(Modifier.height(2.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = colorResource(R.color.black))
    }
}