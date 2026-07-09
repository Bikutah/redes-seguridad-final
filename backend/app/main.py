"""Punto de entrada de la aplicación FastAPI.

Aquí solo se crea la app y se montan los routers. La lógica de cada escenario
vive en su propio módulo (routers -> services -> core), respetando la
separación por capas.
"""

from fastapi import FastAPI

from app.core.config import settings
from app.routers import inseguro

app = FastAPI(title=settings.nombre_app, version=settings.version_app)

# Router con los endpoints inseguros (login y perfil).
app.include_router(inseguro.router)

# En el próximo hito se montará aquí el router del MODO SEGURO, sin tocar el
# router inseguro. Ejemplo previsto:
# from app.routers import seguro
# app.include_router(seguro.router)


@app.get("/")
def raiz() -> dict:
    """Endpoint de cortesía para confirmar que la API está corriendo."""
    return {
        "mensaje": "La API de Redes y Seguridad está corriendo.",
        "documentacion": "Visitá /docs para probar los endpoints.",
    }
