#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Script de arranque del backend (macOS / Linux).
#
# Qué hace:
#   1. Entra a la carpeta backend/.
#   2. Activa el entorno virtual (venv).
#   3. Levanta el servidor FastAPI con uvicorn en el modo elegido.
#
# Uso:
#   ./iniciar-backend.sh            -> modo inseguro (HTTP, puerto 8000)
#   ./iniciar-backend.sh inseguro   -> idem anterior
#   ./iniciar-backend.sh seguro     -> modo seguro (HTTPS, puerto 8443)
#
# El modo seguro necesita los certificados en backend/certs/ (cert.pem y
# key.pem). Esos certificados se generan por separado y están excluidos del
# repo por .gitignore.
#
# Antes de usarlo por primera vez, darle permisos de ejecución:
#   chmod +x iniciar-backend.sh
# ---------------------------------------------------------------------------

set -e  # Cortar el script si algún comando falla.

# Modo elegido por el usuario; si no pasa nada, se asume "inseguro".
modo="${1:-inseguro}"

# Ubicarse en la carpeta del script para que las rutas sean relativas a él.
cd "$(dirname "$0")/backend"

echo "Activando el entorno virtual..."
source venv/bin/activate

if [ "$modo" = "seguro" ]; then
    # Verificar que existan los certificados antes de intentar levantar HTTPS.
    if [ ! -f "certs/cert.pem" ] || [ ! -f "certs/key.pem" ]; then
        echo "ERROR: faltan los certificados en backend/certs/ (cert.pem y key.pem)."
        echo "Generalos antes de levantar el modo seguro."
        exit 1
    fi
    echo "Iniciando backend en modo SEGURO en https://localhost:8443 ..."
    echo "La documentacion interactiva esta en https://localhost:8443/docs"
    uvicorn app.main:app --reload --host 0.0.0.0 --port 8443 \
        --ssl-keyfile certs/key.pem --ssl-certfile certs/cert.pem
elif [ "$modo" = "inseguro" ]; then
    echo "Iniciando backend en modo INSEGURO en http://localhost:8000 ..."
    echo "La documentacion interactiva esta en http://localhost:8000/docs"
    uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
else
    echo "ERROR: modo desconocido '$modo'. Usá 'inseguro' o 'seguro'."
    exit 1
fi
