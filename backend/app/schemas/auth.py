"""Esquemas Pydantic para las peticiones y respuestas de autenticación.

Pydantic valida automáticamente la forma y los tipos de los datos que entran y
salen de la API. Esa validación de entrada se relaciona con M4 (Insufficient
Input/Output Validation): definir esquemas estrictos evita procesar datos con
un formato inesperado. Aun así, validar la *forma* no valida la *lógica de
seguridad* (autenticación, autorización), que es responsabilidad del servicio.
"""

from pydantic import BaseModel


class LoginRequest(BaseModel):
    """Datos que envía el cliente para iniciar sesión."""

    username: str
    password: str


class TokenResponse(BaseModel):
    """Respuesta del login: el token de acceso y su tipo."""

    access_token: str
    token_type: str = "bearer"


class PerfilResponse(BaseModel):
    """Datos del perfil que devuelve el endpoint protegido."""

    username: str
    nombre: str
    email: str
    rol: str
