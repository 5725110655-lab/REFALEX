package com.example.multistoreapp.presentation.registerStore

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.multistoreapp.presentation.component.CategoryDropdown
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterStoreScreen(
    onInventory: (String) -> Unit,
    viewModel: RegisterStoreViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(state.existingStoreId) {
        state.existingStoreId?.let(onInventory)
    }
    LaunchedEffect(viewModel) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is StoreEffect.ShowMessage -> Toast.makeText(context, effect.message, Toast.LENGTH_LONG).show()
                is StoreEffect.NavigateToInventory -> onInventory(effect.storeId)
            }
        }
    }
    Scaffold(topBar={ TopAppBar(title={ Text("Registrar tienda") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement=Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(state.storeName, {viewModel.onEvent(StoreEvent.OnStoreNameChange(it))},
                label={Text("Nombre de la refaccionaria")}, modifier=Modifier.fillMaxWidth())
            OutlinedTextField(state.storeDescription, {viewModel.onEvent(StoreEvent.OnStoreDescriptionChange(it))},
                label={Text("Descripción")}, modifier=Modifier.fillMaxWidth(), minLines=3)
            CategoryDropdown(selectedCategory=state.selectedCategory,
                onCategorySelected={viewModel.onEvent(StoreEvent.OnCategoryChange(it))})
            Button(onClick={viewModel.onEvent(StoreEvent.OnNextClick)}, enabled=!state.isLoading,
                modifier=Modifier.fillMaxWidth()) {
                if (state.isLoading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth=2.dp)
                else Text("Guardar tienda y continuar")
            }
            state.errorMessage?.let { Text(it, color=MaterialTheme.colorScheme.error) }
        }
    }
}
