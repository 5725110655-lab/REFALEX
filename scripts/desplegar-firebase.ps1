# Despliega las reglas de Firestore (y opcionalmente Storage) al proyecto Firebase.
# Requiere: Node.js y "npm install -g firebase-tools", luego "firebase login".
#
# Uso (desde la carpeta REFALEX):
#   powershell -ExecutionPolicy Bypass -File scripts\desplegar-firebase.ps1
#   powershell -ExecutionPolicy Bypass -File scripts\desplegar-firebase.ps1 -ConStorage

param(
    [switch]$ConStorage
)

$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "..")

if (-not (Get-Command firebase -ErrorAction SilentlyContinue)) {
    Write-Error "No se encontro Firebase CLI. Instala con: npm install -g firebase-tools"
}

firebase use default
firebase deploy --only "firestore:rules,firestore:indexes"

if ($ConStorage) {
    firebase deploy --only storage
}

Write-Host "Reglas desplegadas correctamente." -ForegroundColor Green
