"""Endpoints del MODO SEGURO (login y perfil).

Es el espejo del router inseguro, pero usando el servicio de tokens seguro
(firma verificada + expiración). Reutiliza los mismos esquemas y la misma base
de usuarios: la única diferencia está en cómo se generan y validan los tokens.
"""

from fastapi import APIRouter, Depends, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from app.core.database import get_user
from app.schemas.auth import LoginRequest, PerfilResponse, TokenResponse
from app.services.jwt_seguro import crear_token_seguro, validar_token_seguro

router = APIRouter(prefix="/seguro", tags=["Modo Seguro"])

# Mismo esquema Bearer que el router inseguro: agrega el botón "Authorize" en
# /docs. auto_error=False para conservar nuestro propio manejo de errores.
esquema_bearer = HTTPBearer(auto_error=False)


@router.post("/login", response_model=TokenResponse)
def login(credenciales: LoginRequest) -> TokenResponse:
    """Valida usuario/contraseña y devuelve un token seguro (firmado y con exp).

    M5 (Insecure Communication) corregido:
    Este endpoint está pensado para servirse SOLO por HTTPS (puerto 8443 con
    los certificados de ``certs/``). Al ir cifrado por TLS, las credenciales ya
    no viajan en texto claro por la red, a diferencia del modo inseguro (HTTP).
    """
    usuario = get_user(credenciales.username)

    # La comparación de contraseña sigue siendo contra la base en memoria (misma
    # lógica que el inseguro); el foco de este hito es la seguridad del token.
    if usuario is None or usuario["password"] != credenciales.password:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Usuario o contraseña incorrectos",
        )

    token = crear_token_seguro(usuario["username"])
    return TokenResponse(access_token=token)


@router.get("/perfil", response_model=PerfilResponse)
def perfil(
    credenciales: HTTPAuthorizationCredentials | None = Depends(esquema_bearer),
) -> PerfilResponse:
    """Devuelve el perfil del usuario asociado al token Bearer.

    Se espera el formato estándar: ``Authorization: Bearer <token>``.

    M3 (Insecure Authentication/Authorization) corregido:
    El token se valida con ``validar_token_seguro``, que verifica la firma y la
    expiración. Por eso ahora se rechaza cualquier token falsificado, adulterado
    o vencido (incluido el token que genera el endpoint inseguro): todos caen en
    un 401.
    """
    # Falta el header Authorization o el formato no es "Bearer <token>".
    if credenciales is None:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Falta el token Bearer o el formato de Authorization es inválido",
        )

    token = credenciales.credentials
    username = validar_token_seguro(token)

    # Token inválido: firma incorrecta, token vencido o malformado (M3).
    if username is None:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Token inválido o expirado",
        )

    # El token es válido, pero el usuario podría ya no existir en la base.
    usuario = get_user(username)
    if usuario is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="El usuario del token no existe",
        )

    return PerfilResponse(
        username=usuario["username"],
        nombre=usuario["nombre"],
        email=usuario["email"],
        rol=usuario["rol"],
    )
