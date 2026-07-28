#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Script para generar los APKs de la app (Inseguro vs Seguro).
#
# Qué hace:
#   1. Entra a la carpeta del proyecto Android KMP.
#   2. Muestra un menú para compilar el flavor Inseguro o el Seguro.
#   3. Copia el APK resultante a la carpeta 'apks/' en la raíz.
# ---------------------------------------------------------------------------

set -e  # Cortar el script si algún comando falla.

# Ubicarse en la carpeta raíz del script
ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
KMP_DIR="$ROOT_DIR/frontend/FinalRedesSeguridad"
APKS_DIR="$ROOT_DIR/apks"

cd "$KMP_DIR"

echo ""
echo "=== Generador de APKs Redes y Seguridad ==="
echo "1) Generar APK INSEGURO (Debug, Sin ofuscar, Cleartext ON)"
echo "2) Generar APK SEGURO   (Release, Ofuscado R8, Cleartext OFF)"
read -r -p "Elegí una opcion [1-2]: " opcion

mkdir -p "$APKS_DIR"

case "$opcion" in
    1)
        echo "Compilando APK Inseguro (assembleInseguroDebug)..."
        ./gradlew assembleInseguroDebug
        cp androidApp/build/outputs/apk/inseguro/debug/androidApp-inseguro-debug.apk "$APKS_DIR/app-inseguro-debug.apk"
        echo ""
        echo "✅ ¡Listo! APK guardado en: apks/app-inseguro-debug.apk"
        ;;
    2)
        echo "Compilando APK Seguro (assembleSeguroRelease)..."
        ./gradlew assembleSeguroRelease
        
        # El APK puede terminar en -unsigned.apk si no hay keystore.properties, 
        # o normal si está firmado.
        if ls androidApp/build/outputs/apk/seguro/release/*-unsigned.apk 1> /dev/null 2>&1; then
            cp androidApp/build/outputs/apk/seguro/release/*-unsigned.apk "$APKS_DIR/app-seguro-release.apk"
            echo "⚠️  Nota: El APK no está firmado para producción (usa debug key o unsigned)."
        else
            cp androidApp/build/outputs/apk/seguro/release/*.apk "$APKS_DIR/app-seguro-release.apk"
        fi
        echo ""
        echo "✅ ¡Listo! APK guardado en: apks/app-seguro-release.apk"
        ;;
    *)
        echo "ERROR: opcion invalida '$opcion'."
        exit 1
        ;;
esac
