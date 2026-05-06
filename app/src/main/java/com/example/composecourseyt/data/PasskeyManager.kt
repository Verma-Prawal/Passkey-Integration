package com.example.composecourseyt.data

import android.content.Context
import android.util.Log
import androidx.credentials.CreatePublicKeyCredentialRequest
import androidx.credentials.CreatePublicKeyCredentialResponse
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.credentials.exceptions.CreateCredentialException
import androidx.credentials.exceptions.GetCredentialException

class PasskeyManager(private val context: Context) {
    private val credentialManager = CredentialManager.create(context)

    /**
     * REGISTRATION: Create a new Passkey
     */
    suspend fun createPasskey(registerOptionsJson: String): String? {
        val request = CreatePublicKeyCredentialRequest(registerOptionsJson)
        
        return try {
            val response = credentialManager.createCredential(context, request) as CreatePublicKeyCredentialResponse
            response.registrationResponseJson
        } catch (e: CreateCredentialException) {
            Log.e("PasskeyManager", "Registration failed: ${e.errorMessage}", e)
            null
        }
    }

    /**
     * AUTHENTICATION: Sign in with an existing Passkey
     */
    suspend fun getPasskey(authOptionsJson: String): String? {
        val getPublicKeyOption = GetPublicKeyCredentialOption(authOptionsJson)
        val request = GetCredentialRequest(listOf(getPublicKeyOption))

        return try {
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential
            if (credential is PublicKeyCredential) {
                credential.authenticationResponseJson
            } else {
                null
            }
        } catch (e: GetCredentialException) {
            Log.e("PasskeyManager", "Authentication failed: ${e.errorMessage}", e)
            null
        }
    }
}
