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

import ar.bikuta.domain.repository.AlmacenamientoTokenRepository

class LoginViewModel(
    private val iniciarSesionUseCase: IniciarSesionUseCase,
    private val obtenerPerfilUseCase: ObtenerPerfilUseCase,
    private val insecureStorage: AlmacenamientoTokenRepository,
    private val secureStorage: AlmacenamientoTokenRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _modoActivo = MutableStateFlow(ModoConexion.INSEGURO)
    val modoActivo: StateFlow<ModoConexion> = _modoActivo.asStateFlow()

    fun cambiarModo(nuevoModo: ModoConexion) {
        _modoActivo.value = nuevoModo
        
        // Limpiamos los tokens guardados previamente (opcional para la demo, pero recomendado)
        viewModelScope.launch {
            insecureStorage.borrarToken()
            secureStorage.borrarToken()
        }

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
                            // M9: Guardar token de manera Insegura o Segura
                            val storage = if (modoActual == ModoConexion.SEGURO) secureStorage else insecureStorage
                            viewModelScope.launch {
                                storage.guardarToken(sesion.accessToken)
                            }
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
    fun refrescarPerfil() {
        val modoActual = _modoActivo.value
        val state = _uiState.value

        if (state is LoginUiState.Success) {
            _uiState.value = LoginUiState.Loading
            viewModelScope.launch {
                val storage = if (modoActual == ModoConexion.SEGURO) secureStorage else insecureStorage
                
                // Demo M9 y M3: Leer el token ACTUAL desde el almacenamiento (SharedPreferences en modo inseguro).
                // Al presionar el botón de refrescar, NO usamos el token en memoria. Lo sacamos del disco.
                // En modo inseguro, el token está guardado en texto plano (M9 - Insecure Data Storage).
                // Si fue editado maliciosamente en el archivo XML, 'storage.obtenerToken()' devolverá el token falsificado.
                val token = storage.obtenerToken()

                if (token.isNullOrBlank()) {
                    _uiState.value = LoginUiState.Error("No se encontró un token válido en el almacenamiento local.")
                    return@launch
                }

                // Demo M3: Al enviar este token al backend inseguro, el mismo no valida la firma criptográfica (M3 - Insecure Authentication/Authorization).
                // Por lo tanto, si el token fue manipulado (ej. se cambió de 'victor' a 'admin'), el backend lo da por válido
                // y devuelve el perfil del administrador.
                // En modo seguro, el token está cifrado localmente y el backend valida la firma, bloqueando la falsificación.
                val resultadoPerfil = obtenerPerfilUseCase(token, modoActual)
                resultadoPerfil.fold(
                    onSuccess = { perfil ->
                        val nuevaSesion = state.sesion.copy(accessToken = token)
                        _uiState.value = LoginUiState.Success(nuevaSesion, perfil, modoActual)
                    },
                    onFailure = { errorPerfil ->
                        // Si falla (por ejemplo, el backend seguro rechaza la firma del token modificado)
                        _uiState.value = LoginUiState.Error("Error al obtener perfil, volver a logear por favor.")
                    }
                )
            }
        }
    }

    fun simularAtaque() {
        val modoActual = _modoActivo.value
        viewModelScope.launch {
            // Generamos un token JWT falsificado con el payload {"sub": "victor"} (victor es el admin real)
            val tokenAdminFalso = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ2aWN0b3IifQ.ETW86PbYz3TYBsHtM2zCM1eOKXXKCDlOQht09L54kbI"
            
            if (modoActual == ModoConexion.INSEGURO) {
                insecureStorage.guardarToken(tokenAdminFalso)
            } else {
                // En modo seguro simulamos que el atacante logró sobrescribir el archivo cifrado.
                secureStorage.guardarToken(tokenAdminFalso)
            }
        }
    }
}
