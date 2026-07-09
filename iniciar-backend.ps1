# ---------------------------------------------------------------------------
# Script de arranque del backend (Windows / PowerShell).
#
# Que hace:
#   1. Entra a la carpeta backend/.
#   2. Activa el entorno virtual (venv).
#   3. Levanta el servidor FastAPI con uvicorn en el modo elegido.
#
# Uso:
#   .\iniciar-backend.ps1             -> modo inseguro (HTTP, puerto 8000)
#   .\iniciar-backend.ps1 inseguro    -> idem anterior
#   .\iniciar-backend.ps1 seguro      -> modo seguro (HTTPS, puerto 8443)
#
# El modo seguro necesita los certificados en backend/certs/ (cert.pem y
# key.pem). Esos certificados se generan por separado y estan excluidos del
# repo por .gitignore.
#
# Si PowerShell bloquea la ejecucion de scripts, habilitarlos para la sesion:
#   Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
# ---------------------------------------------------------------------------

# Modo elegido por el usuario; si no pasa nada, se asume "inseguro".
param(
    [string]$modo = "inseguro"
)

# Ubicarse en la carpeta backend/ relativa a este script.
Set-Location -Path (Join-Path $PSScriptRoot "backend")

Write-Host "Activando el entorno virtual..."
.\venv\Scripts\Activate.ps1

if ($modo -eq "seguro") {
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
elseif ($modo -eq "inseguro") {
    Write-Host "Iniciando backend en modo INSEGURO en http://localhost:8000 ..."
    Write-Host "La documentacion interactiva esta en http://localhost:8000/docs"
    uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
}
else {
    Write-Host "ERROR: modo desconocido '$modo'. Usa 'inseguro' o 'seguro'."
    exit 1
}
