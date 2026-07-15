package ar.bikuta.data.repository

import ar.bikuta.domain.repository.AlmacenamientoTokenRepository
import com.russhwolf.settings.Settings

/**
 * Implementación INSEGURA del almacenamiento del token.
 * M9 - Insecure Data Storage: Guarda el token en texto claro.
 * En Android, usará un SharedPreferences tradicional.
 */
class AlmacenamientoTokenInseguroImpl(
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
