package com.example.multistoreapp.presentation.inventory

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    storeId: String,
    onLogout: () -> Unit = {},
    viewModel: InventoryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(storeId) { viewModel.setStore(storeId) }
    Scaffold(topBar = { TopAppBar(title = { Text("Inventario REFALEX") }, actions = {
        TextButton(onClick = { viewModel.logout(); onLogout() }) { Text("Salir") }
    }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Registrar refacción", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(state.name, { viewModel.update(name=it) }, label={Text("Nombre")}, modifier=Modifier.fillMaxWidth())
                OutlinedTextField(state.category, { viewModel.update(category=it) }, label={Text("Categoría")}, modifier=Modifier.fillMaxWidth())
                OutlinedTextField(state.compatibility, { viewModel.update(compatibility=it) }, label={Text("Compatibilidad (marca/modelo/cc)")}, modifier=Modifier.fillMaxWidth())
                OutlinedTextField(state.description, { viewModel.update(description=it) }, label={Text("Descripción")}, modifier=Modifier.fillMaxWidth())
                OutlinedTextField(state.price, { viewModel.update(price=it) }, label={Text("Precio MXN")}, keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal), singleLine=true, modifier=Modifier.fillMaxWidth())
                OutlinedTextField(state.stock, { viewModel.update(stock=it) }, label={Text("Existencias")}, keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number), singleLine=true, modifier=Modifier.fillMaxWidth())
                Button(onClick={viewModel.save()}, enabled=!state.loading, modifier=Modifier.fillMaxWidth()) { Text("Guardar producto") }
                state.message?.let { Text(it, color=MaterialTheme.colorScheme.primary) }
                HorizontalDivider(Modifier.padding(vertical=12.dp))
                Text("Productos registrados", style=MaterialTheme.typography.titleLarge)
              }
            }
            if (state.loading) item { CircularProgressIndicator() }
            items(state.products, key={it.id}) { product ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(product.name, style=MaterialTheme.typography.titleMedium)
                        Text("${product.category} • ${product.motorcycleCompatibility}")
                        Text("Precio: $${"%.2f".format(product.price)} MXN | Stock: ${product.stock}")
                        Text(product.description)
                        TextButton(onClick={viewModel.delete(product)}) { Text("Eliminar") }
                    }
                }
            }
        }
    }
}
