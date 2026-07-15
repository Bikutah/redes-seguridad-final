package ar.bikuta.data.repository

import ar.bikuta.domain.repository.AlmacenamientoTokenRepository
import com.russhwolf.settings.Settings

/**
 * Implementación SEGURA del almacenamiento del token.
 * Mitiga M9: Guarda el token de forma cifrada.
 * En Android, usará un EncryptedSharedPreferences (respaldado por Keystore).
 */
class AlmacenamientoTokenSeguroImpl(
    private val settings: Settings
) : AlmacenamientoTokenRepository {

    private val KEY_TOKEN = "jwt_token"

    override suspend fun guardarToken(token: String) {
        settings.putString(KEY_TOKEN, token)
    }

    override suspend fun obtenerToken(): String? {
        return settings.getStringOrNull(KEY_TOKEN)
    }

    override suspend fun borrarToken() {
        settings.remove(KEY_TOKEN)
    }
}
