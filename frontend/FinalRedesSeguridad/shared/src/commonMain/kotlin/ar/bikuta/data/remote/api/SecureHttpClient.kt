package ar.bikuta.data.remote.api

import io.ktor.client.HttpClient

/**
 * ATENCIÓN: OWASP M5 - Insecure Communication
 * Función esperada por plataforma que debe retornar un cliente HTTP configurado
 * para aceptar certificados self-signed temporalmente (Trust-All).
 * Solo usar para el MODO SEGURO local antes de implementar Certificate Pinning.
 */
expect fun createSecureHttpClient(): HttpClient
