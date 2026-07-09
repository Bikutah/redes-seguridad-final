#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Script de arranque del backend (macOS / Linux).
#
# Qué hace:
#   1. Entra a la carpeta backend/.
#   2. Activa el entorno virtual (venv).
#   3. Muestra un menú para elegir el modo y levanta uvicorn en ese modo.
#
# Uso:
#   ./iniciar-backend.sh   -> muestra el menú (inseguro / seguro)
#
# El modo seguro necesita los certificados en backend/certs/ (cert.pem y
# key.pem). Esos certificados se generan por separado y están excluidos del
# repo por .gitignore.
#
# Antes de usarlo por primera vez, darle permisos de ejecución:
#   chmod +x iniciar-backend.sh
# ---------------------------------------------------------------------------

set -e  # Cortar el script si algún comando falla.

# Ubicarse en la carpeta del script para que las rutas sean relativas a él.
cd "$(dirname "$0")/backend"

echo "Activando el entorno virtual..."
source venv/bin/activate

# Menú de selección de modo.
echo ""
echo "=== Backend Redes y Seguridad ==="
echo "1) Modo INSEGURO (HTTP  :8000)"
echo "2) Modo SEGURO   (HTTPS :8443)"
read -r -p "Elegí una opcion [1-2]: " opcion

case "$opcion" in
    1)
        echo "Iniciando backend en modo INSEGURO en http://localhost:8000 ..."
        echo "La documentacion interactiva esta en http://localhost:8000/docs"
        uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
        ;;
    2)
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
        ;;
    *)
        echo "ERROR: opcion invalida '$opcion'. Elegí 1 (inseguro) o 2 (seguro)."
        exit 1
        ;;
esac
