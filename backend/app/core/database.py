"""Base de datos de usuarios en memoria.

Para esta demostración no usamos una base de datos real: alcanza con un
diccionario en memoria. En un proyecto real esto sería una tabla persistente.
"""

# M9 (Insecure Data Storage) / mala práctica de teoría:
# Las contraseñas están en TEXTO PLANO. Nunca deben almacenarse así; lo correcto
# es guardar un hash con sal (por ejemplo bcrypt o argon2). Se dejan en claro a
# propósito para mostrar el riesgo: si alguien accede a la "base", ve todas las
# contraseñas directamente.
_usuarios: dict[str, dict] = {
    "victor": {
        "username": "victor",
        "password": "1234",  # texto plano a propósito (inseguro)
        "nombre": "Víctor Cretton",
        "email": "victor@redesyseguridad.com",
        "rol": "admin",
    },
    "ana": {
        "username": "ana",
        "password": "qwerty",  # texto plano a propósito (inseguro)
        "nombre": "Ana Pérez",
        "email": "ana@redesyseguridad.com",
        "rol": "usuario",
    },
}


def get_user(username: str) -> dict | None:
    """Devuelve el usuario asociado al ``username`` o ``None`` si no existe."""
    return _usuarios.get(username)
