package com.example.composecourseyt.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(viewModel: AuthViewModel) {
    var username by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = { viewModel.login(username) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign in with Passkey")
        }
        
        TextButton(onClick = { viewModel.register(username) }) {
            Text("No Passkey? Create one")
        }

        when (val state = uiState) {
            is AuthState.Loading -> CircularProgressIndicator()
            is AuthState.Success -> Text("Success: ${state.message}", color = MaterialTheme.colorScheme.primary)
            is AuthState.Error -> Text("Error: ${state.error}", color = MaterialTheme.colorScheme.error)
            else -> {}
        }
    }
}
