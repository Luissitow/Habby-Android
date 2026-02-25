package com.example.habby_app.data.repository


import androidx.credentials.GetCredentialResponse
import com.example.habby_app.Domain.GoogleUserDomain


/**
 * Repository interface for handling Google authentication operations.
 *
 * GoogleAuthRepository defines the contract for parsing and processing Google authentication
 * credentials obtained through the Credential Manager API.
 *
 */
interface GoogleAuthRepository {

    //Takes the raw credential response converting it into a object that can be used
    // throughout the applications domain layer
    fun parse(response: GetCredentialResponse): GoogleUserDomain?
}