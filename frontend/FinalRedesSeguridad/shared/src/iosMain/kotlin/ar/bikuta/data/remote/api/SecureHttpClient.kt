package ar.bikuta.data.remote.api

import io.ktor.client.HttpClient

import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSURLSessionAuthChallengeUseCredential
import platform.Foundation.NSURLCredential
import platform.Foundation.serverTrust
import platform.Foundation.NSURLSessionAuthChallengePerformDefaultHandling

import platform.Foundation.create

// ATENCIÓN: OWASP M5 - Insecure Communication
// Cliente HTTPS que acepta cualquier certificado (trust-all).
// Esto anula la protección MITM. Solo se usa para pruebas locales.
@OptIn(ExperimentalForeignApi::class)
actual fun createSecureHttpClient(): HttpClient {
    return HttpClient(Darwin) {
        engine {
            handleChallenge { _, _, challenge, completionHandler ->
                val trust = challenge.protectionSpace.serverTrust
                if (trust != null) {
                    completionHandler(NSURLSessionAuthChallengeUseCredential, NSURLCredential.create(trust = trust))
                } else {
                    completionHandler(NSURLSessionAuthChallengePerformDefaultHandling, null)
                }
            }
        }
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            })
        }
    }
}
