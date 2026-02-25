package com.example.habby_app.views.login.components

import android.content.ContentValues
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialCustomException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.habby_app.R
import com.example.habby_app.ui.theme.GreenPrimary
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.security.SecureRandom
import java.util.*

/**
 * Provides a gradient background for auth screens in the app
 * Composable that renders a full-screen box with a vertical gradient from white to light green
 */
@Composable
fun AuthBackground(content: @Composable () -> Unit) {
    Box(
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
        content()
    }
}

/**
 * Displays a styled input field for user data entry in the app
 * Composable that renders a text field with custom style, support for password input, and different keyboard types
 */
@Composable
fun AuthFormContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth(0.90f)
            .verticalScroll(rememberScrollState())
            .background(
                color = Color.White,
                shape = RoundedCornerShape(30.dp)
            )
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

/**
 * Creates a primary action button with brand styling in the application
 * Composable that renders a full-width green button with loading state support and elevation effects
 */
@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    readOnly: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color(0xFFF5F5F5),
        unfocusedContainerColor = Color(0xFFF5F5F5),
        focusedBorderColor = GreenPrimary,
        unfocusedBorderColor = GreenPrimary,
        cursorColor = GreenPrimary,
        focusedLabelColor = GreenPrimary,
        unfocusedLabelColor = Color(0xFF666666),
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black
    )

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        readOnly = readOnly,
        trailingIcon = trailingIcon,
        colors = colors
    )
}

/**
 * Creates a primary action button with brand styling in the app
 * Composable that renders a full-width green button with loading state support and elevation effects
 */
@Composable
fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GreenPrimary,
            contentColor = Color.White,
            disabledContainerColor = Color(0xFFCCCCCC)
        ),
        shape = RoundedCornerShape(15.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 8.dp
        ),
        enabled = enabled && !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

/**
 * Creates a secondary action button with outlined style in the app
 * Composable that renders a full-width white button with green border for less prominent actions
 */
@Composable
fun AuthSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = GreenPrimary
        ),
        shape = RoundedCornerShape(15.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, GreenPrimary)
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = GreenPrimary
        )
    }
}

/**
 * Enables Google Sign-In authentication in the app
 * Composable that renders a clickable Google sign-in button, manages credential request flow and handles auth exceptions
 */
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun GoogleSignInButton(
    webClientId: String,
    onCredentialReceived: (androidx.credentials.GetCredentialResponse) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val onClick: () -> Unit = {
        val signInWithGoogleOption = GetSignInWithGoogleOption
            .Builder(serverClientId = webClientId)
            .setNonce(generateSecureRandomNonce())
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        coroutineScope.launch {
            try {
                val credentialManager = CredentialManager.create(context)
                delay(250)

                val result = credentialManager.getCredential(
                    request = request,
                    context = context,
                )

                Log.i(ContentValues.TAG, "Credential result: $result")
                onCredentialReceived(result)

            } catch (e: GetCredentialException) {
                Toast.makeText(context, "Sign in failed!", Toast.LENGTH_SHORT).show()
                Log.e(ContentValues.TAG, "Failure getting credentials", e)
            } catch (e: GoogleIdTokenParsingException) {
                Toast.makeText(context, "Sign in failed!", Toast.LENGTH_SHORT).show()
                Log.e(ContentValues.TAG, "Issue with parsing received GoogleIdToken", e)
            } catch (e: NoCredentialException) {
                Toast.makeText(context, "No credentials found", Toast.LENGTH_SHORT).show()
                Log.e(ContentValues.TAG, "No credentials found", e)
            } catch (e: GetCredentialCustomException) {
                Toast.makeText(context, "Sign in failed!", Toast.LENGTH_SHORT).show()
                Log.e(ContentValues.TAG, "Issue with custom credential request", e)
            } catch (e: GetCredentialCancellationException) {
                Toast.makeText(context, "Sign-in cancelled", Toast.LENGTH_SHORT).show()
                Log.e(ContentValues.TAG, "Sign-in was cancelled", e)
            }
        }
    }

    Image(
        painter = painterResource(id = R.drawable.signinbutton),
        contentDescription = "Sign in with Google",
        modifier = modifier
            .size(width = 250.dp, height = 50.dp)
            .clickable(onClick = onClick)
    )
}

/**
 * Generates a secure random nonce for Google Sign-In in the app
 * Function that creates a URL-safe Base64 encoded random string
 */
fun generateSecureRandomNonce(byteLength: Int = 32): String {
    val randomBytes = ByteArray(byteLength)
    SecureRandom.getInstanceStrong().nextBytes(randomBytes)
    return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes)
}

/**
 * Displays a horizontal divider with centered text in the app
 * Composable that renders a line on each side of text to separate sections
 */
@Composable
fun OrDivider(
    modifier: Modifier = Modifier,
    text: String = "You can also"
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color(0xFFE0E0E0),
            thickness = 1.dp
        )
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF666666)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color(0xFFE0E0E0),
            thickness = 1.dp
        )
    }
}

/**
 * Displays a bold title for auth screens in the application
 * Composable that renders a large, prominent text heading at the top of auth forms
 */
@Composable
fun AuthTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black,
        textAlign = TextAlign.Start,
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    )
}