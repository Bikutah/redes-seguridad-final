package ar.bikuta.presentation.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ar.bikuta.domain.model.ModoConexion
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

    private val _modoActivo = MutableStateFlow(ModoConexion.INSEGURO)
    val modoActivo: StateFlow<ModoConexion> = _modoActivo.asStateFlow()

    fun cambiarModo(nuevoModo: ModoConexion) {
        _modoActivo.value = nuevoModo
        // Opcional: resetear estado de login al cambiar de modo
        if (_uiState.value !is LoginUiState.Loading) {
            _uiState.value = LoginUiState.Idle
        }
    }

    fun iniciarSesion(usuario: String, contrasena: String) {
        if (usuario.isBlank() || contrasena.isBlank()) {
            _uiState.value = LoginUiState.Error("Usuario y contraseña no pueden estar vacíos")
            return
        }

        _uiState.value = LoginUiState.Loading
        val modoActual = _modoActivo.value

        viewModelScope.launch {
            val resultadoLogin = iniciarSesionUseCase(usuario, contrasena, modoActual)
            
            resultadoLogin.fold(
                onSuccess = { sesion ->
                    val resultadoPerfil = obtenerPerfilUseCase(sesion.accessToken, modoActual)
                    resultadoPerfil.fold(
                        onSuccess = { perfil ->
                            _uiState.value = LoginUiState.Success(sesion, perfil, modoActual)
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
