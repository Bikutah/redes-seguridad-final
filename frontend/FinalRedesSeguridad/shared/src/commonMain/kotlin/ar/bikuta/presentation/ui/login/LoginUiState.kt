package ar.bikuta.presentation.ui.login

import ar.bikuta.domain.model.ModoConexion
import ar.bikuta.domain.model.Perfil
import ar.bikuta.domain.model.TokenSesion

sealed class LoginUiState {
    data object Idle : LoginUiState()
    data object Loading : LoginUiState()
    data class Success(val sesion: TokenSesion, val perfil: Perfil, val modoUsado: ModoConexion) : LoginUiState()
    data class Error(val mensaje: String) : LoginUiState()
}
