# ---------------------------------------------------------------------------
# Script de arranque del backend (Windows / PowerShell).
#
# Que hace:
#   1. Entra a la carpeta backend/.
#   2. Activa el entorno virtual (venv).
#   3. Muestra un menu para elegir el modo y levanta uvicorn en ese modo.
#
# Uso:
#   .\iniciar-backend.ps1   -> muestra el menu (inseguro / seguro)
#
# El modo seguro necesita los certificados en backend/certs/ (cert.pem y
# key.pem). Esos certificados se generan por separado y estan excluidos del
# repo por .gitignore.
#
# Si PowerShell bloquea la ejecucion de scripts, habilitarlos para la sesion:
#   Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
# ---------------------------------------------------------------------------

# Ubicarse en la carpeta backend/ relativa a este script.
Set-Location -Path (Join-Path $PSScriptRoot "backend")

Write-Host "Activando el entorno virtual..."
.\venv\Scripts\Activate.ps1

# Menu de seleccion de modo.
Write-Host ""
Write-Host "=== Backend Redes y Seguridad ==="
Write-Host "1) Modo INSEGURO (HTTP  :8000)"
Write-Host "2) Modo SEGURO   (HTTPS :8443)"
$opcion = Read-Host "Elegi una opcion [1-2]"

if ($opcion -eq "1") {
    Write-Host "Iniciando backend en modo INSEGURO en http://localhost:8000 ..."
    Write-Host "La documentacion interactiva esta en http://localhost:8000/docs"
    uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
}
elseif ($opcion -eq "2") {
    # Verificar que existan los certificados antes de intentar levantar HTTPS.
    if (-not (Test-Path "certs\cert.pem") -or -not (Test-Path "certs\key.pem")) {
        Write-Host "ERROR: faltan los certificados en backend\certs\ (cert.pem y key.pem)."
        Write-Host "Generalos antes de levantar el modo seguro."
        exit 1
    }
    Write-Host "Iniciando backend en modo SEGURO en https://localhost:8443 ..."
    Write-Host "La documentacion interactiva esta en https://localhost:8443/docs"
    uvicorn app.main:app --reload --host 0.0.0.0 --port 8443 --ssl-keyfile certs/key.pem --ssl-certfile certs/cert.pem
}
else {
    Write-Host "ERROR: opcion invalida '$opcion'. Elegi 1 (inseguro) o 2 (seguro)."
    exit 1
}
