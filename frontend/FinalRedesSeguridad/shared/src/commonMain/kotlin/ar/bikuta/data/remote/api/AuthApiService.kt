package ar.bikuta.data.remote.api

import ar.bikuta.data.remote.dto.LoginRequestDto
import ar.bikuta.data.remote.dto.PerfilResponseDto
import ar.bikuta.data.remote.dto.TokenResponseDto
import ar.bikuta.domain.model.ModoConexion
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

class AuthApiService(
    private val insecureClient: HttpClient,
    private val secureClient: HttpClient
) {
    
    companion object {
        const val BASE_URL_INSEGURA = "http://10.0.2.2:8000"
        const val BASE_URL_SEGURA = "https://10.0.2.2:8443"
    }

    private fun getClient(modo: ModoConexion): HttpClient = when (modo) {
        ModoConexion.INSEGURO -> insecureClient
        ModoConexion.SEGURO -> secureClient
    }

    private fun getBaseUrl(modo: ModoConexion): String {
        val isIos = ar.bikuta.getPlatform().name.contains("iOS", ignoreCase = true)
        val ip = if (isIos) "127.0.0.1" else "10.0.2.2"
        return when (modo) {
            ModoConexion.INSEGURO -> "http://$ip:8000"
            ModoConexion.SEGURO -> "https://$ip:8443"
        }
    }

    suspend fun login(request: LoginRequestDto, modo: ModoConexion): TokenResponseDto {
        val client = getClient(modo)
        val url = getBaseUrl(modo)
        
        val endpoint = if (modo == ModoConexion.INSEGURO) "/inseguro/login" else "/seguro/login"
        
        return client.post("$url$endpoint") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun perfil(token: String, modo: ModoConexion): PerfilResponseDto {
        val client = getClient(modo)
        val url = getBaseUrl(modo)
        
        val endpoint = if (modo == ModoConexion.INSEGURO) "/inseguro/perfil" else "/seguro/perfil"
        
        return client.get("$url$endpoint") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }
}
