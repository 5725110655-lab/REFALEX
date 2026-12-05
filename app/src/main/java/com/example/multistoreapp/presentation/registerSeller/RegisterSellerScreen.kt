package com.example.multistoreapp.presentation.registerSeller

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun RegisterSellerScreen(
    onBack: () -> Unit,
    onFinishRegisterSeller: () -> Unit,
    viewModel: RegisterSellerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when(effect) {
                is SellerEffect.ShowMessage -> Toast.makeText(context, effect.value, Toast.LENGTH_LONG).show()
                is SellerEffect.NavigateToRegisterScreen -> onFinishRegisterSeller()
            }
        }
    }
    Scaffold(topBar={TopAppBar(title={Text("Registro del vendedor")}, navigationIcon={
        TextButton(onClick=onBack){Text("Volver")}
    })}) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement=Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(state.firstName,{viewModel.onEvent(SellerEvent.OnFirstNameChange(it))},label={Text("Nombre")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(state.lastName,{viewModel.onEvent(SellerEvent.OnLastNameChange(it))},label={Text("Apellidos")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(state.email,{viewModel.onEvent(SellerEvent.OnEmailChange(it))},label={Text("Correo")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(state.phone,{viewModel.onEvent(SellerEvent.OnPhoneChange(it))},label={Text("Teléfono")},modifier=Modifier.fillMaxWidth())
            OutlinedTextField(state.password,{viewModel.onEvent(SellerEvent.OnPasswordChange(it))},label={Text("Contraseña")},visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
            OutlinedTextField(state.confirmPassword,{viewModel.onEvent(SellerEvent.OnConfirmPasswordChange(it))},label={Text("Confirmar contraseña")},visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
            Button(onClick={viewModel.onEvent(SellerEvent.OnNextClick)},enabled=!state.isLoading,modifier=Modifier.fillMaxWidth()) {
                if(state.isLoading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth=2.dp) else Text("Crear cuenta y registrar tienda")
            }
            state.errorMessage?.let { Text(it,color=MaterialTheme.colorScheme.error) }
        }
    }
}
