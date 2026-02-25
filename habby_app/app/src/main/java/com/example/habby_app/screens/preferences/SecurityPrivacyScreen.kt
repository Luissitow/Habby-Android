package com.example.habby_app.views.Settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.habby_app.R
import com.example.habby_app.presentation.ViewModel.SettingsViewModel
import androidx.hilt.navigation.compose.hiltViewModel

/**

This screen allows users to change their password and manage security settings

SecurityPrivacyScreen provides secure password change functionality with validation and confirmation dialogs
*
 */

@Composable
fun SecurityPrivacyScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val isSaving by viewModel.isSaving.collectAsState()
    val error by viewModel.error.collectAsState()

    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var showConfirm by remember { mutableStateOf(false) }

    val scroll = rememberScrollState()

    val snackbarHostState = remember { SnackbarHostState() }

    // Collect ephemeral events to show snackbars
    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { evt ->
            when (evt) {
                is SettingsViewModel.UiEvent.Success -> snackbarHostState.showSnackbar(evt.message)
                is SettingsViewModel.UiEvent.Error -> snackbarHostState.showSnackbar(evt.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
        ) {
            // Background image for security screen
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
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
            TopBarSimple(title = "Security and Privacy", navController = navController)
            Spacer(Modifier.height(8.dp))
            
            // Security settings card with password change form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    // Password input fields with secure text transformation
                    PasswordField(label = "Old password", value = oldPassword, onChange = { oldPassword = it })
                    Spacer(Modifier.height(16.dp))
                    PasswordField(label = "New password", value = newPassword, onChange = { newPassword = it })
                    Spacer(Modifier.height(24.dp))
                    
                    // Save button with loading state for password change
                    Button(
                        onClick = { showConfirm = true },
                        enabled = newPassword.isNotBlank() && !isSaving,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2F7D3A))
                    ) {
                        if (isSaving) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        else Text("Save")
                    }
                    
                    // Confirmation dialog before changing password
                    if (showConfirm) {
                        AlertDialog(
                            onDismissRequest = { if(!isSaving) showConfirm = false },
                            confirmButton = {
                                TextButton(enabled = !isSaving, onClick = {
                                    showConfirm = false
                                    viewModel.changePassword(newPassword)
                                }) { Text("Yes, change") }
                            },
                            dismissButton = {
                                TextButton(enabled = !isSaving, onClick = { showConfirm = false }) { Text("Cancel") }
                            },
                            title = { Text("Confirm password") },
                            text = { Text("Are you sure you want to change your password?") }
                        )
                    }
                    if (error != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(error ?: "", color = Color.Red, fontSize = 12.sp)
                    }
                }
            }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

/**

This function creates secure password input fields with proper text transformation

PasswordField provides styled text inputs with password masking for security
*
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PasswordField(label: String, value: String, onChange: (String) -> Unit) {
    Column {
        Text(label, fontSize = 13.sp, color = Color.Gray)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            visualTransformation = PasswordVisualTransformation()
        )
    }
}
