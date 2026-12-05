# Sube el repositorio local de REFALEX (ramas main y develop + etiquetas) a GitHub.
# Si la carpeta aun no es repositorio, primero lo crea con un commit inicial.
#
# Uso (desde la carpeta REFALEX, en PowerShell), con el repositorio VACIO ya creado en GitHub:
#   powershell -ExecutionPolicy Bypass -File scripts\subir-github.ps1 -Url https://github.com/TU_USUARIO/REFALEX.git

param(
    [Parameter(Mandatory = $true)]
    [string]$Url
)

$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "..")

if (-not (Test-Path "settings.gradle.kts")) {
    Write-Error "Ejecuta el script dentro del proyecto REFALEX."
}

if (-not (git config user.name)) {
    $nombre = Read-Host "Tu nombre para Git"
    $correo = Read-Host "Tu correo para Git"
    git config --global user.name $nombre
    git config --global user.email $correo
}

if (-not (Test-Path ".git")) {
    git init
    git branch -M main
    git add .
    git commit -m "chore: version inicial de REFALEX"
    git tag -a v1.0.0 -m "Version 1.0.0"
    git branch develop main
}

$pendientes = git status --porcelain
if ($pendientes) {
    git add .
    git commit -m "chore: cambios locales antes de publicar"
}

if (git remote | Select-String -Quiet "^origin$") {
    git remote set-url origin $Url
} else {
    git remote add origin $Url
}
git remote -v

git push -u origin main
if (git branch --list develop) {
    git push -u origin develop
}
git push origin --tags

Write-Host ""
Write-Host "Listo. Repositorio publicado en $Url" -ForegroundColor Green
git log --oneline --graph --all --decorate -n 25
