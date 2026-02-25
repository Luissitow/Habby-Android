package com.example.habby_app.Domain.usecase

import androidx.credentials.GetCredentialResponse
import com.example.habby_app.data.repository.GoogleAuthRepository
import com.example.habby_app.Domain.GoogleUserDomain
import javax.inject.Inject

/**
 * Use case for handling Google Sign-In credential responses.
 *
 * This use case encapsulates the business logic for processing Google authentication
 * credentials.
 *
 *  if the parsing is successful, or `null` if:
 *   - The credential type is invalid
 *   - An error occurs during parsing
 *   - The credential format is unexpected
 */
class HandleGoogleSignIn @Inject constructor(
    private val repository: GoogleAuthRepository
) {
    fun execute(response: GetCredentialResponse): GoogleUserDomain? {

        // Delegate credential parsing to the repository
        return repository.parse(response)
    }
}