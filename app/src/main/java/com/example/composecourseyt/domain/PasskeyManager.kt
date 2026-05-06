package com.example.composecourseyt.domain

import android.content.Context
import android.util.Log
import androidx.credentials.CreatePublicKeyCredentialRequest
import androidx.credentials.CreatePublicKeyCredentialResponse
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import com.example.composecourseyt.MainActivity

class PasskeyManager(private val context: Context) {
    private val credentialManager = CredentialManager.create(context)
    private val TAG = "PasskeyDebug"

    suspend fun registerPasskey(
        jsonData: String,
        activity: MainActivity
    ): CreatePublicKeyCredentialResponse? {
        return try {
            Log.d(TAG, "Requesting Registration with JSON: $jsonData")
            val request = CreatePublicKeyCredentialRequest(jsonData)
            val result = credentialManager.createCredential(activity, request)
            Log.d(TAG, "Registration Success")
            result as? CreatePublicKeyCredentialResponse
        } catch (e: Exception) {
            Log.e(TAG, "Registration Error: ${e::class.java.simpleName} - ${e.message}")
            throw e // Re-throw to handle in ViewModel
        }
    }

    suspend fun loginWithPasskey(
        jsonData: String,
        activity: MainActivity
    ): PublicKeyCredential? {
        return try {
            Log.d(TAG, "Requesting Login with JSON: $jsonData")
            val getPublicKeyOption = GetPublicKeyCredentialOption(jsonData)
            val getCredentialRequest = GetCredentialRequest(listOf(getPublicKeyOption))
            
            val result = credentialManager.getCredential(activity, getCredentialRequest)
            val credential = result.credential
            Log.d(TAG, "Login Success")
            credential as? PublicKeyCredential
        } catch (e: Exception) {
            Log.e(TAG, "Login Error: ${e::class.java.simpleName} - ${e.message}")
            throw e
        }
    }
}
