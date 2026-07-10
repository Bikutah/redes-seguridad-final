package ar.bikuta.domain.repository

import ar.bikuta.domain.model.ModoConexion
import ar.bikuta.domain.model.Perfil
import ar.bikuta.domain.model.TokenSesion

interface AuthRepository {
    suspend fun iniciarSesion(usuario: String, contrasena: String, modo: ModoConexion): Result<TokenSesion>
    suspend fun obtenerPerfil(token: String, modo: ModoConexion): Result<Perfil>
}
