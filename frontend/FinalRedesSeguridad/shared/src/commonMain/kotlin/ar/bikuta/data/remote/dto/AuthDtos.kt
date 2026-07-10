package ar.bikuta.data.remote.dto

import ar.bikuta.domain.model.Perfil
import ar.bikuta.domain.model.TokenSesion
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val username: String,
    val password: String
)

@Serializable
data class TokenResponseDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String
)

@Serializable
data class PerfilResponseDto(
    val username: String,
    val nombre: String,
    val email: String,
    val rol: String
)

fun TokenResponseDto.toDomain(): TokenSesion {
    return TokenSesion(
        accessToken = accessToken,
        tokenType = tokenType
    )
}

fun PerfilResponseDto.toDomain(): Perfil {
    return Perfil(
        username = username,
        nombre = nombre,
        email = email,
        rol = rol
    )
}
