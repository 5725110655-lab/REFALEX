package com.example.multistoreapp.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.multistoreapp.core.model.AppUser
import com.example.multistoreapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val email : String = "",
    val password : String = "",
    val isLoading : Boolean = false,
    val errorMessage : String? = null
)

sealed interface LoginEvent{
    data class OnEmailChange(
        val value : String
    ) : LoginEvent

    data class OnPasswordChange(
        val value : String
    ) : LoginEvent

    data object OnLoginClick : LoginEvent
}

sealed interface LoginEffect{
    data class ShowMessage(
        val message : String
    ) : LoginEffect

    data class NavigateByRole(
        val role : String
    ) : LoginEffect
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository : AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())

    val uiState : StateFlow<UiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<LoginEffect>()

    val effect : SharedFlow<LoginEffect> = _effect.asSharedFlow()

   fun onEvent(event : LoginEvent){
        when(event){
            is LoginEvent.OnEmailChange -> updateEmail(event.value)
            is LoginEvent.OnPasswordChange -> updatePassword(event.value)
            LoginEvent.OnLoginClick -> loginUser()
        }
    }

    private fun updateEmail(value : String){
        _uiState.update { current ->
            current.copy(
                email = value,
                errorMessage = null
            )
        }
    }

    private fun updatePassword(value : String){
        _uiState.update { current ->
            current.copy(
                password = value,
                errorMessage = null
            )
        }
    }

    private fun loginUser(){
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            val emailTrimmed : String = _uiState.value.email.trim()
            val passwordTrimmed : String = _uiState.value.password.trim()

            if (emailTrimmed.isEmpty()){
                _effect.emit(LoginEffect.ShowMessage("Ingrese su correo!!!"))
                return@launch
            }

            if (passwordTrimmed.isEmpty()){
                _effect.emit(LoginEffect.ShowMessage("Ingrese su contraseña!!!"))
                return@launch
            }

            _uiState.update { current ->
                current.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            val result : Result<AppUser> =
                authRepository.login(
                    email = emailTrimmed,
                    password = passwordTrimmed
                )

            result.onSuccess { user ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        errorMessage = null
                    )
                }

                _effect.emit(LoginEffect.ShowMessage("Inicio de Sesion Exitoso!!!"))
                _effect.emit(LoginEffect.NavigateByRole(user.role))
            }.onFailure { e->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "No se pudo iniciar sesion!!!"
                    )
                }
                _effect.emit(LoginEffect.ShowMessage(e.message ?: "No se pudo iniciar sesion!!!"))
            }
        }
    }
}