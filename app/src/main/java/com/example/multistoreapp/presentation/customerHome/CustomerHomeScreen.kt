package com.example.multistoreapp.presentation.customerHome

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeScreen(onLogout: () -> Unit) {
    Scaffold(topBar={TopAppBar(title={Text("REFALEX")}, actions={
        TextButton(onClick={ FirebaseAuth.getInstance().signOut(); onLogout() }) { Text("Salir") }
    })}) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
            Text("Bienvenido a REFALEX", style=MaterialTheme.typography.headlineMedium)
            Text("Encuentra refacciones para tu motocicleta.", modifier=Modifier.padding(top=8.dp))
            Text("El catálogo estará disponible cuando las tiendas publiquen sus productos.",
                modifier=Modifier.padding(top=16.dp))
        }
    }
}
