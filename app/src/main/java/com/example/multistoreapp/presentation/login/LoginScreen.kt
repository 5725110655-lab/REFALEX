package com.example.multistoreapp.presentation.login

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LoginScreen(
    onGoToSelectRole: () -> Unit,
    onNavigateByRole: (String) -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when(effect) {
                is LoginEffect.ShowMessage -> Toast.makeText(context, effect.message, Toast.LENGTH_LONG).show()
                is LoginEffect.NavigateByRole -> onNavigateByRole(effect.role)
            }
        }
    }
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment=Alignment.CenterHorizontally,
        verticalArrangement=Arrangement.Center) {
        Text("REFALEX", style=MaterialTheme.typography.headlineLarge, color=MaterialTheme.colorScheme.primary)
        Text("Refacciones para motocicletas", style=MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(state.email, {viewModel.onEvent(LoginEvent.OnEmailChange(it))},
            label={Text("Correo electrónico")}, modifier=Modifier.fillMaxWidth())
        OutlinedTextField(state.password, {viewModel.onEvent(LoginEvent.OnPasswordChange(it))},
            label={Text("Contraseña")}, visualTransformation=PasswordVisualTransformation(),
            modifier=Modifier.fillMaxWidth())
        Button(onClick={viewModel.onEvent(LoginEvent.OnLoginClick)}, enabled=!state.isLoading,
            modifier=Modifier.fillMaxWidth().padding(top=16.dp)) {
            if(state.isLoading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth=2.dp) else Text("Iniciar sesión")
        }
        TextButton(onClick=onGoToSelectRole) { Text("Crear una cuenta") }
    }
}
