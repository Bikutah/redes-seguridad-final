package ar.bikuta.data.remote.api

import ar.bikuta.data.remote.dto.LoginRequestDto
import ar.bikuta.data.remote.dto.PerfilResponseDto
import ar.bikuta.data.remote.dto.TokenResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

class AuthApiService(private val client: HttpClient) {
    
    companion object {
        // ATENCIÓN: URL insegura para emulador Android apuntando a la máquina local
        const val BASE_URL_INSEGURA = "http://10.0.2.2:8000"
    }

    suspend fun login(request: LoginRequestDto): TokenResponseDto {
        return client.post("$BASE_URL_INSEGURA/inseguro/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun perfil(token: String): PerfilResponseDto {
        return client.get("$BASE_URL_INSEGURA/inseguro/perfil") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }
}
