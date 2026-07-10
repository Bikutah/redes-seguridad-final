package ar.bikuta.presentation.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ar.bikuta.domain.usecase.IniciarSesionUseCase
import ar.bikuta.domain.usecase.ObtenerPerfilUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val iniciarSesionUseCase: IniciarSesionUseCase,
    private val obtenerPerfilUseCase: ObtenerPerfilUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun iniciarSesion(usuario: String, contrasena: String) {
        if (usuario.isBlank() || contrasena.isBlank()) {
            _uiState.value = LoginUiState.Error("Usuario y contraseña no pueden estar vacíos")
            return
        }

        _uiState.value = LoginUiState.Loading

        viewModelScope.launch {
            val resultadoLogin = iniciarSesionUseCase(usuario, contrasena)
            
            resultadoLogin.fold(
                onSuccess = { sesion ->
                    val resultadoPerfil = obtenerPerfilUseCase(sesion.accessToken)
                    resultadoPerfil.fold(
                        onSuccess = { perfil ->
                            _uiState.value = LoginUiState.Success(sesion, perfil)
                        },
                        onFailure = { errorPerfil ->
                            _uiState.value = LoginUiState.Error("Error al obtener perfil: ${errorPerfil.message}")
                        }
                    )
                },
                onFailure = { error ->
                    _uiState.value = LoginUiState.Error(error.message ?: "Error desconocido al iniciar sesión")
                }
            )
        }
    }
}
