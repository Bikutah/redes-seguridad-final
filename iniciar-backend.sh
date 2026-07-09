#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Script de arranque del backend en MODO INSEGURO (macOS / Linux).
#
# Qué hace:
#   1. Entra a la carpeta backend/.
#   2. Activa el entorno virtual (venv).
#   3. Levanta el servidor FastAPI con uvicorn por HTTP plano.
#
# Antes de usarlo por primera vez, darle permisos de ejecución:
#   chmod +x iniciar-backend.sh
#
# NOTA: el modo seguro (HTTPS) se agregará a este script en un hito posterior,
# cuando existan los certificados. Por ahora solo el modo inseguro.
# ---------------------------------------------------------------------------

set -e  # Cortar el script si algún comando falla.

# Ubicarse en la carpeta del script para que las rutas sean relativas a él.
cd "$(dirname "$0")/backend"

echo "Activando el entorno virtual..."
source venv/bin/activate

echo "Iniciando backend en modo inseguro en http://localhost:8000 ..."
echo "La documentacion interactiva esta en http://localhost:8000/docs"

uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
