package com.example.composecourseyt.ui.auth

import androidx.credentials.exceptions.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composecourseyt.MainActivity
import com.example.composecourseyt.domain.PasskeyManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AuthViewModel(private val passkeyManager: PasskeyManager) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthState>(AuthState.Idle)
    val uiState: StateFlow<AuthState> = _uiState

    fun resetState() {
        _uiState.value = AuthState.Idle
    }

    fun register(username: String, password: String, activity: MainActivity) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading("Creating your account...")
            kotlinx.coroutines.delay(1000)
            _uiState.value = AuthState.Success("Account Created! You can now register a Passkey.")
        }
    }

    /**
     * OPTION A: Local Testing Configuration
     * We use a broad RP ID and valid base64 strings to trigger the system prompt.
     */
    fun registerPasskey(username: String, activity: MainActivity) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading("Preparing Registration...")

            // Simplified JSON for local testing on physical devices
            val userId = UUID.randomUUID().toString()
            val challenge = "Y2hhbGxlbmdl" // "challenge" in base64

            val optionsJson = """
                {
                    "challenge": "$challenge",
                    "rp": {
                        "name": "Passkey Demo App",
                        "id": "localhost" 
                    },
                    "user": {
                        "id": "dXNlcl9pZA==",
                        "name": "$username",
                        "displayName": "$username"
                    },
                    "pubKeyCredParams": [
                        { "type": "public-key", "alg": -7 },
                        { "type": "public-key", "alg": -257 }
                    ],
                    "authenticatorSelection": {
                        "authenticatorAttachment": "platform",
                        "residentKey": "required",
                        "userVerification": "required"
                    },
                    "timeout": 60000,
                    "attestation": "none"
                }
            """.trimIndent()

            try {
                _uiState.value = AuthState.Loading("Waiting for Biometrics...")
                val result = passkeyManager.registerPasskey(optionsJson, activity)
                if (result != null) {
                    _uiState.value = AuthState.Success("Passkey Registered Locally!")
                } else {
                    _uiState.value = AuthState.Error("Registration not completed.")
                }
            } catch (e: CreateCredentialException) {
                _uiState.value = AuthState.Error(handleCreateError(e))
            } catch (e: Exception) {
                _uiState.value = AuthState.Error("Device Error: ${e.localizedMessage}")
            }
        }
    }

    fun login(username: String, activity: MainActivity) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading("Checking for Passkeys...")
            
            val challenge = "Y2hhbGxlbmdl" // "challenge" in base64
            val optionsJson = """
                {
                    "challenge": "$challenge",
                    "rpId": "localhost",
                    "userVerification": "required",
                    "timeout": 60000
                }
            """.trimIndent()

            try {
                _uiState.value = AuthState.Loading("Waiting for Biometrics...")
                val result = passkeyManager.loginWithPasskey(optionsJson, activity)
                if (result != null) {
                    _uiState.value = AuthState.Success("Welcome back, $username!")
                } else {
                    _uiState.value = AuthState.Error("No Passkey selected.")
                }
            } catch (e: GetCredentialException) {
                _uiState.value = AuthState.Error(handleGetError(e))
            } catch (e: Exception) {
                _uiState.value = AuthState.Error("Device Error: ${e.localizedMessage}")
            }
        }
    }

    fun loginWithPassword(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading("Verifying password...")
            kotlinx.coroutines.delay(1000)
            _uiState.value = AuthState.Success("Logged in with Password!")
        }
    }

    private fun handleCreateError(e: CreateCredentialException): String {
        return when (e) {
            is CreateCredentialInterruptedException -> "Registration interrupted."
            is CreateCredentialCancellationException -> "Registration cancelled."
            else -> "Passkey Setup Failed: ${e.message}"
        }
    }

    private fun handleGetError(e: GetCredentialException): String {
        return when (e) {
            is GetCredentialInterruptedException -> "Authentication interrupted."
            is GetCredentialCancellationException -> "Authentication cancelled."
            is NoCredentialException -> "No Passkey found. Did you register one?"
            else -> "Passkey Login Failed: ${e.message}"
        }
    }
}

sealed class AuthState {
    object Idle : AuthState()
    data class Loading(val message: String) : AuthState()
    data class Success(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
}
