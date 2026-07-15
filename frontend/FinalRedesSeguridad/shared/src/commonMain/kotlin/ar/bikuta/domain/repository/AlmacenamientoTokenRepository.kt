package ar.bikuta.domain.repository

/**
 * Contrato para el almacenamiento persistente del token de sesión.
 * Permite intercambiar implementaciones seguras e inseguras.
 */
interface AlmacenamientoTokenRepository {
    
    /**
     * Guarda el token en el almacenamiento local.
     */
    suspend fun guardarToken(token: String)

    /**
     * Recupera el token guardado. Devuelve null si no existe.
     */
    suspend fun obtenerToken(): String?

    /**
     * Elimina el token del almacenamiento local.
     */
    suspend fun borrarToken()
}
