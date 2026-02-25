package com.example.habby_app.views.Settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.habby_app.R
import com.example.habby_app.presentation.ViewModel.SettingsViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.habby_app.util.DateUtils

/**

This screen allows users to edit their personal information including name, email, gender and date of birth

PersonalInformationEditScreen provides form fields for user data modification with validation and save functionality
*
 */

@Composable
fun PersonalInformationEditScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val user by viewModel.user.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val error by viewModel.error.collectAsState()

    var name by remember { mutableStateOf(user?.name ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var gender by remember { mutableStateOf(user?.gender ?: "") }
    var dob by remember { mutableStateOf(DateUtils.displayDate(user?.dateOfBirth)) }
    var showConfirm by remember { mutableStateOf(false) }

    var isNameValid by remember { mutableStateOf(true) }
    var isEmailValid by remember { mutableStateOf(true) }
    var isGenderValid by remember { mutableStateOf(true) }
    var isDateOfBirthValid by remember { mutableStateOf(true) }

    var errorMessage by remember { mutableStateOf("") }
    val isFormValid = name.isNotBlank() && email.isNotBlank() && gender.isNotBlank() && dob.isNotBlank()

    val scroll = rememberScrollState()

    LaunchedEffect(user) {
        // Load user data into form fields when screen initializes
        name = user?.name ?: ""
        email = user?.email ?: ""
        gender = user?.gender ?: ""
    dob = DateUtils.displayDate(user?.dateOfBirth)
    }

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
            // Background image for the edit screen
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
                    // Remove top padding so TopBar uses only statusBarsPadding
                    .padding(start = 20.dp, end = 20.dp, bottom = 8.dp)
            ) {
            TopBarSimple(title = "Personal Information", navController = navController)
            Spacer(Modifier.height(8.dp))

            // Form card with user profile editing fields
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    // Profile picture with change and remove options
                    Image(
                        painter = painterResource(R.drawable.profileimage),
                        contentDescription = "Profile Image",
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AssistChip(label = { Text("Change picture", fontSize = 11.sp) }, onClick = { /* TODO cambiar imagen */ })
                        AssistChip(label = { Text("Remove picture", fontSize = 11.sp, color = Color(0xFFB00020)) }, onClick = { /* TODO eliminar imagen */ })
                    }

                    Spacer(Modifier.height(20.dp))

                    // Input fields for personal information
                    LabeledField(label = "Name", value = name, onValueChange = { name = it })
                    Spacer(Modifier.height(16.dp))
                    LabeledField(label = "Email", value = email, onValueChange = { email = it })
                    Spacer(Modifier.height(16.dp))
                    LabeledField(label = "Gender", value = gender, onValueChange = { gender = it })
                    Spacer(Modifier.height(16.dp))
                    LabeledField(label = "Date of Birth", value = dob, onValueChange = { dob = it })

                    Spacer(Modifier.height(24.dp))
                    
                    // Save button with loading state
                    Button(
                        onClick = { showConfirm = true },
                        enabled = !isSaving && name.isNotBlank() && email.isNotBlank() && gender.isNotBlank() && dob.isNotBlank(),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2F7D3A))
                    ) {
                        if (isSaving) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        else Text("Save")
                    }

                    // Confirmation dialog before saving changes
                    if (showConfirm) {
                        AlertDialog(
                            onDismissRequest = { if (!isSaving) showConfirm = false },
                            confirmButton = {
                                TextButton(enabled = !isSaving, onClick = {
                                    showConfirm = false
                                    viewModel.updateUser(
                                        name,
                                        email,
                                        gender.ifBlank { null },
                                        DateUtils.normalizeDateInput(dob)
                                    )
                                }) { Text("Yes, save") }
                            },
                            dismissButton = {
                                TextButton(enabled = !isSaving, onClick = { showConfirm = false }) { Text("Cancel") }
                            },
                            title = { Text("Confirm changes") },
                            text = { Text("Are you sure you want to update your profile information?") }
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

@Composable
fun TopBarSimple(title: String, navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()          
            .height(56.dp),               
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.size(44.dp) 
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = colorResource(R.color.black),
                modifier = Modifier.size(24.dp)
            )
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(
                title,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorResource(R.color.black)
            )
        }
       
        Spacer(Modifier.width(44.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LabeledField(label: String, value: String, onValueChange: (String) -> Unit) {
    Column {
        Text(label, fontSize = 13.sp, color = Color.Gray)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        )
    }
}
