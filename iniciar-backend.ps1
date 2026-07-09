# ---------------------------------------------------------------------------
# Script de arranque del backend en MODO INSEGURO (Windows / PowerShell).
#
# Que hace:
#   1. Entra a la carpeta backend/.
#   2. Activa el entorno virtual (venv).
#   3. Levanta el servidor FastAPI con uvicorn por HTTP plano.
#
# Uso:
#   .\iniciar-backend.ps1
#
# Si PowerShell bloquea la ejecucion de scripts, habilitarlos para la sesion:
#   Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
#
# NOTA: el modo seguro (HTTPS) se agregara a este script en un hito posterior,
# cuando existan los certificados. Por ahora solo el modo inseguro.
# ---------------------------------------------------------------------------

# Ubicarse en la carpeta backend/ relativa a este script.
Set-Location -Path (Join-Path $PSScriptRoot "backend")

Write-Host "Activando el entorno virtual..."
.\venv\Scripts\Activate.ps1

Write-Host "Iniciando backend en modo inseguro en http://localhost:8000 ..."
Write-Host "La documentacion interactiva esta en http://localhost:8000/docs"

uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
