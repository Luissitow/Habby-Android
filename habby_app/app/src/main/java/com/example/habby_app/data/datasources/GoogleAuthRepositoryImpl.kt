package com.example.habby_app.data.repository

import android.util.Log
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialResponse
import com.example.habby_app.Domain.GoogleUserDomain
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import javax.inject.Inject
import javax.inject.Singleton

/**
 *  Implementation of GoogleAuthRepository that handlesGoogle authentication credential parsing for the google sign up.
 *
 * GoogleAuthRepositoryImpl Extracts Google ID token credential information from the GetCredentialResponse and
 * converts it into a GoogleUserDomain object. This method validates the credential type
 *  and handles potential parsing exceptions.
 */
@Singleton
class GoogleAuthRepositoryImpl @Inject constructor(
) : GoogleAuthRepository {
    private val TAG = "GoogleAuthRepository"

    override fun parse(response: GetCredentialResponse): GoogleUserDomain? {

        // Extract the credential from the response
        val credential = response.credential

        // Verify that the credential is a CustomCredential with Google ID token type
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return try {

                // Parse the Google ID token credential from the raw credential data
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

                // Map the Google credential to the domain model
                GoogleUserDomain(
                    id = googleIdTokenCredential.id,
                    displayName = googleIdTokenCredential.displayName,
                    idToken = googleIdTokenCredential.idToken,
                    email = googleIdTokenCredential.id
                )
            } catch (e: GoogleIdTokenParsingException) {

                // Log parsing errors and return null to indicate failure
                Log.e(TAG, "Invalid Google id token response", e)
                null
            }
        } else {

            // Log unexpected credential types and return null
            Log.e(TAG, "Unexpected credential type")
            return null
        }
    }
}