package com.example.multistoreapp.presentation.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multistoreapp.core.model.Product
import com.example.multistoreapp.domain.repository.ProductRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class InventoryState(
    val storeId: String = "",
    val products: List<Product> = emptyList(),
    val name: String = "",
    val category: String = "",
    val compatibility: String = "",
    val description: String = "",
    val price: String = "",
    val stock: String = "",
    val loading: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val repository: ProductRepository,
    private val auth: FirebaseAuth
) : ViewModel() {
    private val _state = MutableStateFlow(InventoryState())
    val state: StateFlow<InventoryState> = _state.asStateFlow()

    fun setStore(storeId: String) {
        _state.value = _state.value.copy(storeId = storeId)
        load()
    }
    fun update(name: String? = null, category: String? = null, compatibility: String? = null,
               description: String? = null, price: String? = null, stock: String? = null) {
        _state.value = _state.value.copy(
            name = name ?: _state.value.name,
            category = category ?: _state.value.category,
            compatibility = compatibility ?: _state.value.compatibility,
            description = description ?: _state.value.description,
            price = price ?: _state.value.price,
            stock = stock ?: _state.value.stock
        )
    }
    fun load() {
        val storeId = _state.value.storeId
        if (storeId.isBlank()) return
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            repository.getByStore(storeId).onSuccess {
                _state.value = _state.value.copy(products = it, loading = false)
            }.onFailure {
                _state.value = _state.value.copy(loading = false, message = it.message)
            }
        }
    }
    fun save() {
        val s = _state.value
        val price = s.price.trim().replace(',', '.').toDoubleOrNull()
        val stock = s.stock.trim().toIntOrNull()
        if (auth.currentUser == null) { _state.value = s.copy(message = "Inicia sesión para continuar."); return }
        if (s.storeId.isBlank() || s.name.isBlank() || price == null || stock == null) {
            _state.value = s.copy(message = "Completa nombre, precio y stock con valores válidos."); return
        }
        viewModelScope.launch {
            _state.value = s.copy(loading = true, message = null)
            repository.create(Product(storeId = s.storeId, name = s.name, category = s.category,
                motorcycleCompatibility = s.compatibility, description = s.description,
                price = price, stock = stock)).onSuccess {
                _state.value = _state.value.copy(name="", category="", compatibility="", description="",
                    price="", stock="", loading=false, message="Producto guardado correctamente.")
                load()
            }.onFailure {
                _state.value = _state.value.copy(loading=false, message=it.message)
            }
        }
    }
    fun logout() {
        auth.signOut()
    }

    fun delete(product: Product) {
        viewModelScope.launch {
            repository.delete(product.id, product.storeId).onSuccess { load() }
                .onFailure { _state.value = _state.value.copy(message = it.message) }
        }
    }
}
