package com.example.habby_app.views.sign_up

import android.util.Log
import android.app.DatePickerDialog
import android.content.ContentValues.TAG
import android.content.Context
import android.credentials.GetCredentialException
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialCustomException
import androidx.credentials.exceptions.NoCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.habby_app.Domain.RegisterRequest
import com.example.habby_app.presentation.ViewModel.RegistrationViewModel
import com.example.habby_app.ui.theme.BorderGray
import com.example.habby_app.ui.theme.GreenPrimary
import com.example.habby_app.ui.theme.TextGray
import com.example.habby_app.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.annotations.PreviewApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.mindrot.jbcrypt.BCrypt
import java.security.SecureRandom
import java.util.*

/**
    This function will display the user registration screen with Jetpack Compose
 */
@Composable
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)

fun SignUpScreen(
    // Navigation after a successful registration
    onNavigateToIntro: () -> Unit,
    viewModel: RegistrationViewModel = hiltViewModel()
) {
    // OAuth2.0 client ID )
    val context = LocalContext.current

    //Retrieve the OAuth 2.0 web client ID from string resources
    val webClientId = context.getString(R.string.web_client_id)

    val formQuestionsColor = OutlinedTextFieldDefaults.colors( //how the textfields will look
        focusedContainerColor = Color(0xFFF5F5F5),
        unfocusedContainerColor = Color(0xFFF5F5F5),
        focusedBorderColor = Color(0xFF4CAF50),
        unfocusedBorderColor = Color(0xFF4CAF50),
        cursorColor = Color(0xFF4CAF50),
        focusedLabelColor = Color(0xFF4CAF50)
    )
    //variables og the form
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var termsAccepted by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }

    val genders = listOf("Male", "Female", "Other", "Prefer not to say")
    val userId by viewModel.registrationUserId.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState() // Observe error messages

    // efect after a successful registration and send the user to into thero screen
    LaunchedEffect(userId) {
        if (!userId.isNullOrEmpty()) {
            Toast.makeText(
                context,
                "Welcome! User ID: $userId",
                Toast.LENGTH_LONG
            ).show()
            kotlinx.coroutines.delay(500)
            onNavigateToIntro()
        }
    }
    // efect after catching an error
    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            viewModel.clearErrorMessage() // Clear the error message after displaying
        }
    }

    Box( //background
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFE8F5E9),
                        Color(0xFFE8F5E9)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column( //form_container
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(30.dp)
                )
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title Sign Up
            Text(
                text = "Sign Up",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF757575),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            // Form textfields
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                colors = formQuestionsColor
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = formQuestionsColor
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation(),
                isError = password.isNotEmpty() && password.length < 8,
                supportingText = {
                    if (password.isNotEmpty() && password.length < 8) {
                        Text(
                            text = "Password must be at least 8 characters",
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }
                },
                colors = formQuestionsColor
            )

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm Password") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation(),
                isError = confirmPassword.isNotEmpty() &&  confirmPassword != password,
                supportingText = {
                    if(confirmPassword.isNotEmpty() && confirmPassword != password){
                        Text(
                            text = "The passwords do not match",
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }
                },
                colors = formQuestionsColor
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Birth Date
                Box(
                    modifier = Modifier
                        .weight(1f)
                ) {
                    OutlinedTextField(
                        value = dob,
                        onValueChange = {},
                        label = { Text("Birth Date",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 15.sp)
                        )},
                        readOnly = true,
                        trailingIcon = {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Select date")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = formQuestionsColor
                    )
                    // Opens date picker when BithDate clicked
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                val c = Calendar.getInstance()
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        dob = "%04d-%02d-%02d".format(year, month + 1, day)
                                    },     // Format: yyyy-MM-dd
                                    c.get(Calendar.YEAR),
                                    c.get(Calendar.MONTH),
                                    c.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                    )
                }
                //gender
                Box(
                    modifier = Modifier
                        .weight(1f)
                ) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = {},
                        label = {Text(
                            "Gender",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 15.sp)
                        ) },
                        readOnly = true,
                        trailingIcon = {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = formQuestionsColor
                    ) //dropdown menu gender selection
                    DropdownMenu(
                        expanded = genderExpanded,
                        onDismissRequest = { genderExpanded = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        genders.forEach { genderOption ->
                            DropdownMenuItem(
                                text = { Text(genderOption) },
                                onClick = {
                                    gender = genderOption
                                    genderExpanded = false
                                }
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { genderExpanded = true }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ACCEPT TERMS AND CONDITIONS
                Checkbox(
                    checked = termsAccepted,
                    onCheckedChange = { termsAccepted = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = Color(0xFF4CAF50),
                        uncheckedColor = Color(0xFF4CAF50),
                        checkmarkColor = Color.White
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("I Accept the terms of use")
            }

            Button( //Button final
                onClick = {
                    // Input validation
                    Log.d("SignUpDebug", "Botón SignUp clickeado")
                    if (name.isEmpty() || email.isEmpty() || password.isEmpty() || dob.isEmpty()) {
                        Toast.makeText(context, "Fill all fields", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (!email.contains("@") || !email.contains(".")) {
                        Toast.makeText(context, "Invalid email format", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (password != confirmPassword) {
                        Toast.makeText(context, "Passwords don't match", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (!termsAccepted) {
                        Toast.makeText(context, "Accept terms", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    // creates the sign up request and it send it to the viewmodel
                    val hashedPassword = password
                    val request = RegisterRequest(name, email, gender, dob, 0, hashedPassword)
                    viewModel.register(request)

                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(15.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 8.dp
                )
            ) {
                Text(
                    text = "Sign Up",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // Google Sign Up button
            GoogleSignUpButton(webClientId = webClientId, viewModel = viewModel)

        }
    }


}

/**
 *
 * GoogleSignUpButton is a composable that displays a clickable image button that initiates the Google Sign-In flow
 * when pressed.
 *
 * Within the code, this function sets up the Credential Manager, configures the Google Sign-In
 * options with a secure nonce, launches a coroutine to handle the async authentication flow,
 * and manages various exception cases that can occur during the sign-in process.
 *
 */
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun GoogleSignUpButton(
    webClientId: String,
    viewModel: RegistrationViewModel
) {
    // Obtain the current context for Credential Manager operations
    val context = LocalContext.current

    // Create a coroutine scope tied to the composable lifecycle
    val coroutineScope = rememberCoroutineScope()

    // Define the click handler for the Google Sign-Up button
    val onClick: () -> Unit = {

        // Configure Google Sign-In options with the web client ID and a secure nonce
        val signInWithGoogleOption = GetSignInWithGoogleOption
            .Builder(serverClientId = webClientId)
            .setNonce(generateSecureRandomNonce())
            .build()

        // Build the credential request with the Google Sign-In option
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        // Launch coroutine to handle asynchronous credential operations
        coroutineScope.launch {
            try {
                val credentialManager = CredentialManager.create(context)
                delay(250)

                val result = credentialManager.getCredential(
                    request = request,
                    context = context,
                )

                Log.i(TAG, "Credential result: $result")

                // Pass the authentication result to the ViewModel for processing
                viewModel.handleGoogleSignInResult(result)


                //Handles possible errors with the google credentials
            } catch (e: GetCredentialException) {
                Toast.makeText(context, "Sign in failed!", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Failure getting credentials", e)
            } catch (e: GoogleIdTokenParsingException) {
                Toast.makeText(context, "Sign in failed!", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Issue with parsing received GoogleIdToken", e)
            } catch (e: NoCredentialException) {
                Toast.makeText(context, "No credentials found", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "No credentials found", e)
            } catch (e: GetCredentialCustomException) {
                Toast.makeText(context, "Sign in failed!", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Issue with custom credential request", e)
            } catch (e: GetCredentialCancellationException) {
                Toast.makeText(context, "Sign-in cancelled", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Sign-in was cancelled", e)
            }
        }
    }

    // Render the Google Sign-Up button image
    Image(
        painter = painterResource(id = R.drawable.signupbutton),
        contentDescription = "Sign up with Google",
        modifier = Modifier
            .size(width = 250.dp, height = 50.dp)
            .clickable(onClick = onClick)
    )
}


/**
 * Generates a cryptographically secure random nonce for authentication.
 *
 * generateSecureRandomNonce creates a random nonce (number used once) that's required for secure
 * Google Sign-In authentication. The nonce helps prevent replay attacks by ensuring
 * each authentication request is unique.
 *
 */
fun generateSecureRandomNonce(byteLength: Int = 32): String {

    // Create a byte array of the specified length
    val randomBytes = ByteArray(byteLength)

    // Fill the array with cryptographically secure random bytes
    SecureRandom.getInstanceStrong().nextBytes(randomBytes)

    // Encode the random bytes to a URL-safe Base64 string without padding
    return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes)
}