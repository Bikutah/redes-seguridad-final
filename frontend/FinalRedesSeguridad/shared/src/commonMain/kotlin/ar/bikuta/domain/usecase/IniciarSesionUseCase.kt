package ar.bikuta.domain.usecase

import ar.bikuta.domain.model.TokenSesion
import ar.bikuta.domain.repository.AuthRepository

class IniciarSesionUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(usuario: String, contrasena: String): Result<TokenSesion> {
        return repository.iniciarSesion(usuario, contrasena)
    }
}
