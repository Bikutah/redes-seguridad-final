"""Endpoints del MODO INSEGURO (login y perfil).

El router solo se ocupa de recibir la petición, delegar en los servicios/datos y
devolver la respuesta. La lógica de tokens vive en ``services.jwt_inseguro`` y
los usuarios en ``core.database``.
"""

from fastapi import APIRouter, Header, HTTPException, status

from app.core.database import get_user
from app.schemas.auth import LoginRequest, PerfilResponse, TokenResponse
from app.services.jwt_inseguro import crear_token_inseguro, validar_token_inseguro

router = APIRouter(prefix="/inseguro", tags=["Modo Inseguro"])


@router.post("/login", response_model=TokenResponse)
def login(credenciales: LoginRequest) -> TokenResponse:
    """Valida usuario/contraseña y devuelve un token inseguro.

    M5 (Insecure Communication):
    Al servirse por HTTP plano (sin TLS), las credenciales viajan en texto claro
    por la red. Cualquiera que intercepte el tráfico (por ejemplo en una wifi
    pública) puede leer el ``username`` y la ``password`` directamente.
    """
    usuario = get_user(credenciales.username)

    # M9: la comparación de la contraseña es en texto plano contra el valor
    # almacenado en claro. Lo seguro sería comparar contra un hash con sal.
    if usuario is None or usuario["password"] != credenciales.password:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Usuario o contraseña incorrectos",
        )

    token = crear_token_inseguro(usuario["username"])
    return TokenResponse(access_token=token)


@router.get("/perfil", response_model=PerfilResponse)
def perfil(authorization: str | None = Header(default=None)) -> PerfilResponse:
    """Devuelve el perfil del usuario asociado al token del header Authorization.

    Se espera el formato estándar: ``Authorization: Bearer <token>``.

    M3 (Insecure Authentication/Authorization):
    El token se valida con el servicio inseguro, que NO verifica la firma. Por
    eso este endpoint acepta tokens falsificados: basta con enviar un JWT cuyo
    campo ``sub`` sea un usuario existente para obtener su perfil sin conocer la
    contraseña.
    """
    # Caso 1: no se envió el header Authorization.
    if authorization is None:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Falta el header Authorization",
        )

    # Caso 2: el header no tiene el formato "Bearer <token>".
    partes = authorization.split()
    if len(partes) != 2 or partes[0].lower() != "bearer":
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Formato de Authorization inválido. Se espera 'Bearer <token>'",
        )

    token = partes[1]
    username = validar_token_inseguro(token)

    # Caso 3: el token no se pudo decodificar (ni siquiera es un JWT válido).
    if username is None:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Token inválido",
        )

    # Caso 4: el token es válido en forma, pero el usuario no existe.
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
