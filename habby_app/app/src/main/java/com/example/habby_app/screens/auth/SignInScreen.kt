package com.example.habby_app.views.login

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.habby_app.R
import com.example.habby_app.presentation.ViewModel.LoginState
import com.example.habby_app.presentation.ViewModel.LoginViewModel
import com.example.habby_app.views.login.components.*
import com.example.habby_app.ui.theme.GreenPrimary

/**
 * Displays the login interface where users auth in the app
 * Screen that renders login form, handles user input, manages auth state, and navigates based on login results
 */
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val webClientId = context.getString(R.string.web_client_id)

    val loginState by viewModel.loginState.collectAsState()
    val email by viewModel.email.collectAsState()
    val password by viewModel.password.collectAsState()

    LaunchedEffect(loginState) {
        when (loginState) {
            is LoginState.Success -> {
                Toast.makeText(context, "Login successful!", Toast.LENGTH_SHORT).show()
                viewModel.resetState()
                onNavigateToHome()
            }
            is LoginState.UserNotFound -> {
                Toast.makeText(
                    context,
                    "User not found. Please sign up first.",
                    Toast.LENGTH_LONG
                ).show()
                viewModel.resetState()
                onNavigateToSignUp()
            }
            is LoginState.Error -> {
                Toast.makeText(
                    context,
                    (loginState as LoginState.Error).message,
                    Toast.LENGTH_LONG
                ).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    AuthBackground {
        AuthFormContainer {
            AuthTitle(text = "Login")

            AuthTextField(
                value = email,
                onValueChange = viewModel::onEmailChanged,
                label = "Email",
                keyboardType = KeyboardType.Email
            )

            AuthTextField(
                value = password,
                onValueChange = viewModel::onPasswordChanged,
                label = "Password",
                keyboardType = KeyboardType.Password,
                isPassword = true
            )

            TextButton(
                onClick = onNavigateToForgotPassword,
                modifier = Modifier.align(Alignment.Start),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "I forgot my password",
                    color = GreenPrimary,
                    style = MaterialTheme.typography.bodySmall,
                    textDecoration = TextDecoration.Underline
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            AuthPrimaryButton(
                text = "Login",
                onClick = viewModel::login,
                enabled = email.isNotBlank() && password.isNotBlank(),
                isLoading = loginState is LoginState.Loading
            )

            Spacer(modifier = Modifier.height(8.dp))

            OrDivider()

            Spacer(modifier = Modifier.height(8.dp))

            AuthSecondaryButton(
                text = "Create new account",
                onClick = onNavigateToSignUp
            )

            Spacer(modifier = Modifier.height(12.dp))

            GoogleSignInButton(
                webClientId = webClientId,
                onCredentialReceived = { result ->
                    viewModel.handleGoogleSignInResult(result)
                }
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}