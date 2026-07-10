package ar.bikuta.data.repository

import ar.bikuta.data.remote.api.AuthApiService
import ar.bikuta.data.remote.dto.LoginRequestDto
import ar.bikuta.data.remote.dto.toDomain
import ar.bikuta.domain.model.ModoConexion
import ar.bikuta.domain.model.Perfil
import ar.bikuta.domain.model.TokenSesion
import ar.bikuta.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException

class AuthRepositoryImpl(private val apiService: AuthApiService) : AuthRepository {
    override suspend fun iniciarSesion(usuario: String, contrasena: String, modo: ModoConexion): Result<TokenSesion> {
        return runCatching {
            val requestDto = LoginRequestDto(username = usuario, password = contrasena)
            val responseDto = apiService.login(requestDto, modo)
            responseDto.toDomain()
        }.recoverCatching { e ->
            // Re-lanzar CancellationException si ocurre para no romper corrutinas
            if (e is CancellationException) throw e
            throw Exception("Error de conexión: ${e.message}", e)
        }
    }

    override suspend fun obtenerPerfil(token: String, modo: ModoConexion): Result<Perfil> {
        return runCatching {
            val responseDto = apiService.perfil(token, modo)
            responseDto.toDomain()
        }.recoverCatching { e ->
            if (e is CancellationException) throw e
            throw Exception("Error obteniendo perfil: ${e.message}", e)
        }
    }
}
