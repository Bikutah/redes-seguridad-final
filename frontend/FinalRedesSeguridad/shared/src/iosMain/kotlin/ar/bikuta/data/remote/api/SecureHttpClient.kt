package ar.bikuta.data.remote.api

import io.ktor.client.HttpClient

// TODO: Implementar trust-all en iOS si es necesario.
// Por ahora retorna un cliente estándar para que compile.
actual fun createSecureHttpClient(): HttpClient {
    return HttpClient()
}
