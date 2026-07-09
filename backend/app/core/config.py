"""Configuración central de la aplicación.

Aquí se concentran todos los parámetros de configuración para no dispersarlos
por el código (principio de responsabilidad única aplicado a la config).
"""


class Settings:
    """Agrupa la configuración de la aplicación en un único lugar."""

    # Metadatos que FastAPI muestra en la documentación automática (/docs).
    nombre_app: str = "API Redes y Seguridad - OWASP Mobile Top 10"
    version_app: str = "1.0.0-inseguro"

    # --- Configuración INSEGURA (a propósito) ---
    # M10 (Extraneous Functionality / Configuración deficiente):
    # Usar una clave secreta trivial como "123" es una mala práctica grave.
    # Una clave tan corta y predecible permite que un atacante adivine la firma
    # y falsifique tokens con facilidad. Se deja así para demostrar el riesgo.
    clave_secreta_jwt: str = "123"
    algoritmo_jwt: str = "HS256"

    # --- Configuración prevista para el MODO SEGURO (próximo hito) ---
    # Se dejan definidos para que el hito seguro no tenga que tocar este archivo.
    # M10 se mitiga con una clave larga, aleatoria y guardada fuera del código
    # (variable de entorno / gestor de secretos). Ejemplo de longitud adecuada:
    clave_secreta_jwt_segura: str = (
        "cambiar-por-una-clave-larga-y-aleatoria-generada-con-secrets-token-hex-32"
    )
    # M3: un token que nunca vence es peligroso; el modo seguro le pondrá
    # expiración. Tiempo de vida del token seguro, en minutos.
    minutos_expiracion_token: int = 30


# Instancia única de configuración que importa el resto de la aplicación.
settings = Settings()
