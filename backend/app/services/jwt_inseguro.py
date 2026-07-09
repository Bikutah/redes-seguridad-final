"""Servicio de tokens JWT en su versión INSEGURA.

Se separa la lógica de tokens del router para respetar la arquitectura por
capas: el router orquesta la petición y este servicio contiene la lógica de
negocio (crear y validar tokens). Todo lo de este archivo es inseguro a
propósito para demostrar los riesgos de OWASP Mobile.
"""

import jwt

from app.core.config import settings


def crear_token_inseguro(username: str) -> str:
    """Crea un JWT para el ``username`` indicado.

    M3 (Insecure Authentication/Authorization) + M10 (mala configuración):
    - Se firma con la clave trivial "123" (fácil de adivinar/forzar).
    - El payload NO incluye el campo ``exp`` (expiración), por lo que el token
      NUNCA vence. Un token robado sirve para siempre, lo que agrava el impacto
      de cualquier fuga de credenciales.
    """
    # Sin "exp": el token no tiene fecha de caducidad (inseguro a propósito).
    payload = {"sub": username}
    token = jwt.encode(
        payload,
        settings.clave_secreta_jwt,
        algorithm=settings.algoritmo_jwt,
    )
    return token


def validar_token_inseguro(token: str) -> str | None:
    """Decodifica el token y devuelve el ``username``, o ``None`` si falla.

    M3 (Insecure Authentication/Authorization) — vulnerabilidad central:
    Se decodifica con ``options={"verify_signature": False}``, es decir, SIN
    verificar la firma. Esto significa que se confía en el contenido del token
    sin comprobar que fue emitido por el servidor. Cualquiera puede fabricar un
    token con el payload que quiera (por ejemplo, hacerse pasar por otro usuario
    o por un admin) y el servidor lo aceptará como válido.
    """
    try:
        # verify_signature=False -> NO se valida la firma (inseguro a propósito).
        payload = jwt.decode(
            token,
            options={"verify_signature": False},
            algorithms=[settings.algoritmo_jwt],
        )
    except jwt.PyJWTError:
        # El token no es ni siquiera un JWT con formato válido.
        return None

    # "sub" es el identificador del usuario dentro del token.
    return payload.get("sub")
