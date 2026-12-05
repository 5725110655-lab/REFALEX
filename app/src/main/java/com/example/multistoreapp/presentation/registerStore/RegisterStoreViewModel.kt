package com.example.multistoreapp.presentation.registerStore

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multistoreapp.core.model.Store
import com.example.multistoreapp.domain.repository.StoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.google.firebase.auth.FirebaseAuth
import kotlin.String

data class UiState(
    val storeName : String = "",
    val storeDescription : String = "",
    val selectedCategory : String = "",
    val isLoading : Boolean = false,
    val errorMessage : String? = null,
    val existingStoreId : String? = null
)

sealed interface StoreEvent{
    data class OnStoreNameChange(
        val value : String
    ) : StoreEvent

    data class OnStoreDescriptionChange(
        val value : String
    ) : StoreEvent

    data class OnCategoryChange(
        val categoryId : String
    ) : StoreEvent

    data object OnNextClick : StoreEvent
}

sealed interface StoreEffect{
    data class ShowMessage(
        val message : String
    ) : StoreEffect

    data class NavigateToInventory(val storeId: String) : StoreEffect
}

@HiltViewModel
class RegisterStoreViewModel @Inject constructor(
    private val storeRepository : StoreRepository,
    private val auth: FirebaseAuth,
    saveStateHandle : SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState : StateFlow<UiState> = _uiState.asStateFlow()
    private val _effect = MutableSharedFlow<StoreEffect>()
    val effect : SharedFlow<StoreEffect> = _effect.asSharedFlow()

    init {
        // Si el vendedor ya tiene tienda (inicio de sesión posterior) no se crea otra.
        val uid = auth.currentUser?.uid
        if (!uid.isNullOrBlank()) {
            viewModelScope.launch {
                storeRepository.getStoreBySeller(uid).onSuccess { store ->
                    if (store != null) {
                        _uiState.update { it.copy(existingStoreId = store.id) }
                    }
                }
            }
        }
    }

    fun onEvent(event : StoreEvent){
        when(event) {
            is StoreEvent.OnStoreNameChange -> updateStoreName(event.value)
            is StoreEvent.OnStoreDescriptionChange -> updateStoreDescription(event.value)
            is StoreEvent.OnCategoryChange -> updateCategory(event.categoryId)
            StoreEvent.OnNextClick -> registerStore()
        }
    }

    private fun updateStoreName(value : String){
        _uiState.update { current ->
            current.copy(
                storeName = value,
                errorMessage = null
            )
        }
    }

    private fun updateStoreDescription(value : String){
        _uiState.update { current ->
            current.copy(
                storeDescription = value,
                errorMessage = null
            )
        }
    }

    private fun updateCategory(categoryId: String){
        _uiState.update { current ->
            current.copy(
                selectedCategory = categoryId,
                errorMessage = null
            )
        }
    }
    private fun registerStore(){
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            val storeNameTrimmed = _uiState.value.storeName.trim()
            val storeDescriptionTrimmed = _uiState.value.storeDescription.trim()
            val categoryIdTrimmed = _uiState.value.selectedCategory.trim()

            if (storeNameTrimmed.isEmpty()) {
                _effect.emit(StoreEffect.ShowMessage("Ingresa el nombre de la Tienda"))
                return@launch
            }

            if (storeDescriptionTrimmed.isEmpty()) {
                _effect.emit(StoreEffect.ShowMessage("Ingresa la descripcion de la Tienda"))
                return@launch
            }

            if (categoryIdTrimmed.isEmpty()) {
                _effect.emit(StoreEffect.ShowMessage("Selecciona una Categoria"))
                return@launch
            }

            _uiState.update { current ->
                current.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            val store = Store(
                sellerId = auth.currentUser?.uid.orEmpty(),
                name = storeNameTrimmed,
                description = storeDescriptionTrimmed,
                category = categoryIdTrimmed
            )

            val result = storeRepository.createStore(store)

            result.onSuccess {
                _uiState.update { current ->
                    current.copy(
                        storeName = "",
                        storeDescription = "",
                        selectedCategory = "",
                        isLoading = false,
                        errorMessage = null
                    )
                }

                _effect.emit(StoreEffect.ShowMessage("Tienda registrada con Exito"))
                _effect.emit(StoreEffect.NavigateToInventory(it.id))
            }.onFailure { e->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "No se pudo registrar la tienda"
                    )
                }
                _effect.emit(StoreEffect.ShowMessage(
                    e.message ?: "No se pudo registrar la tienda"))
            }
        }
    }
}