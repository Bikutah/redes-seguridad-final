"""Servicio de tokens JWT en su versión SEGURA.

Es el espejo de ``jwt_inseguro`` pero aplicando las buenas prácticas: firma con
una clave larga y aleatoria, expiración del token y verificación real de la
firma. Se mantiene separado del router para respetar la arquitectura por capas.
"""

from datetime import datetime, timedelta, timezone

import jwt

from app.core.config import settings


def crear_token_seguro(username: str) -> str:
    """Crea un JWT firmado y con expiración para el ``username`` indicado.

    Buenas prácticas frente a M10 (criptografía suficiente) y M3:
    - Se firma con ``clave_secreta_jwt_segura`` (larga y aleatoria), no con la
      clave trivial del modo inseguro. Así la firma no se puede adivinar/forzar.
    - Se incluye el campo ``exp`` (expiración). Limitar la vida del token reduce
      la ventana de ataque: si un token es robado, deja de servir al vencer.
    """
    ahora = datetime.now(timezone.utc)
    expiracion = ahora + timedelta(minutes=settings.minutos_expiracion_token)

    payload = {
        "sub": username,
        "exp": expiracion,  # PyJWT lo serializa como timestamp; corrige M3.
    }
    token = jwt.encode(
        payload,
        settings.clave_secreta_jwt_segura,
        algorithm=settings.algoritmo_jwt,
    )
    return token


def validar_token_seguro(token: str) -> str | None:
    """Valida el token y devuelve el ``username``, o ``None`` si no es válido.

    Corrige la vulnerabilidad central de M3 (Insecure Authentication):
    A diferencia del modo inseguro, aquí SÍ se verifica la firma. Al pasarle la
    clave y el algoritmo, PyJWT comprueba que el token fue emitido por este
    servidor y que no fue adulterado. Un token falsificado o firmado con otra
    clave (por ejemplo el que genera el endpoint inseguro) es rechazado.
    PyJWT además valida automáticamente la expiración (``exp``).
    """
    try:
        payload = jwt.decode(
            token,
            settings.clave_secreta_jwt_segura,
            algorithms=[settings.algoritmo_jwt],
        )
    except jwt.ExpiredSignatureError:
        # El token era válido pero ya venció: se rechaza (M3).
        return None
    except jwt.InvalidSignatureError:
        # La firma no coincide: token falsificado o firmado con otra clave (M3).
        return None
    except jwt.PyJWTError:
        # Token malformado o cualquier otro problema de validación.
        return None

    return payload.get("sub")
