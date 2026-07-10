package ar.bikuta.domain.usecase

import ar.bikuta.domain.model.ModoConexion
import ar.bikuta.domain.model.Perfil
import ar.bikuta.domain.repository.AuthRepository

class ObtenerPerfilUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(token: String, modo: ModoConexion): Result<Perfil> {
        return repository.obtenerPerfil(token, modo)
    }
}
