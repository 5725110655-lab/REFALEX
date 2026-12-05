#!/usr/bin/env bash
# Crea (o vuelve a crear) el repositorio Git local de REFALEX con su historial,
# siguiendo la estrategia de ramas del manual: main, develop, feature/*, release/*, hotfix/*,
# etiquetas de version (git tag -a) y un ejemplo de git revert.
#
# Uso (en Git Bash, desde la carpeta REFALEX):
#   bash scripts/crear-repositorio.sh "Tu Nombre" "tu-correo@ejemplo.com"
#
# ATENCION: borra la carpeta .git existente y la vuelve a generar.

set -euo pipefail

NOMBRE="${1:?Falta el nombre. Uso: bash scripts/crear-repositorio.sh \"Tu Nombre\" \"correo\"}"
CORREO="${2:?Falta el correo. Uso: bash scripts/crear-repositorio.sh \"Tu Nombre\" \"correo\"}"

cd "$(dirname "$0")/.."
[ -f settings.gradle.kts ] || { echo "Ejecuta el script dentro del proyecto REFALEX"; exit 1; }

export GIT_AUTHOR_NAME="$NOMBRE" GIT_AUTHOR_EMAIL="$CORREO"
export GIT_COMMITTER_NAME="$NOMBRE" GIT_COMMITTER_EMAIL="$CORREO"

PKG=app/src/main/java/com/example/multistoreapp
TMP="$(mktemp -d)"
cp README.md CHANGELOG.md "$TMP/"

rm -rf .git
git init -q
git config user.name "$NOMBRE"
git config user.email "$CORREO"
git checkout -q -b main

merge_feature () { # rama destino mensaje
  git checkout -q develop
  git merge -q --no-ff "$1" -m "$2"
  git branch -q -d "$1"
}

# ---------- main: configuracion inicial ----------
git add .gitignore .gitattributes build.gradle.kts settings.gradle.kts gradle.properties \
        gradlew gradlew.bat gradle app/.gitignore app/build.gradle.kts app/google-services.json \
        app/src/main/AndroidManifest.xml app/src/main/res app/src/main/keepRules \
        $PKG/App.kt $PKG/MainActivity.kt $PKG/ui app/src/test app/src/androidTest
git commit -q -m "chore: configuracion inicial del proyecto Android con Compose, Hilt y Firebase"

git add $PKG/core $PKG/domain $PKG/data $PKG/di
git commit -q -m "feat: modelos, repositorios e inyeccion de dependencias con Firebase"
git tag -a v0.1.0 -m "Base del proyecto: arquitectura por capas"

# ---------- develop ----------
git checkout -q -b develop

git checkout -q -b feature/login
git add $PKG/presentation/login $PKG/presentation/selectRole
git commit -q -m "feat: pantalla de inicio de sesion y seleccion de rol"
merge_feature feature/login "merge: integra feature/login en develop"

git checkout -q -b feature/registro
git add $PKG/presentation/registerSeller $PKG/presentation/registerCustomer
git commit -q -m "feat: registro de vendedores y clientes con Firebase Authentication"
git add $PKG/presentation/registerStore $PKG/presentation/component $PKG/presentation/customerHome
git commit -q -m "feat: registro de tienda y pantalla de inicio del cliente"
merge_feature feature/registro "merge: integra feature/registro en develop"

git checkout -q -b feature/inventario
git add $PKG/presentation/inventory
git commit -q -m "feat: inventario de productos por tienda (alta, consulta y eliminacion)"
git add $PKG/navigation
git commit -q -m "feat: navegacion entre pantallas segun el rol del usuario"
merge_feature feature/inventario "merge: integra feature/inventario en develop"

git checkout -q -b feature/firebase-reglas
git add firebase firebase.json .firebaserc
git commit -q -m "feat: reglas de seguridad de Firestore y Storage y configuracion de Firebase CLI"
merge_feature feature/firebase-reglas "merge: integra feature/firebase-reglas en develop"

# Documentacion (README en su version previa al hotfix)
sed -i 's/imageURL, active, createAt/imageURL, isActive, createAt/' README.md
sed -i '/^## \[1\.0\.1\]/,/^## \[1\.0\.0\]/{/^## \[1\.0\.0\]/!d}' CHANGELOG.md
git add README.md README_REFALEX.txt GITHUB.md FIREBASE.md CHANGELOG.md LICENSE scripts docs
git commit -q -m "docs: README, documentacion del proyecto, diagramas, guias, licencia y scripts"

git add .github
git commit -q -m "ci: compilacion y pruebas automaticas con GitHub Actions"

# Ejemplo de git revert (deshacer un commit dejando registro)
printf '\n> Nota temporal de prueba.\n' >> README.md
git commit -q -am "docs: nota temporal en README"
git revert --no-edit HEAD >/dev/null

# ---------- release/1.0.0 ----------
git checkout -q -b release/1.0.0
git checkout -q main
git merge -q --no-ff release/1.0.0 -m "release: version 1.0.0"
git tag -a v1.0.0 -m "Version 1.0.0: login, registro, tiendas, inventario y reglas de Firebase"
git checkout -q develop
git merge -q --no-ff release/1.0.0 -m "merge: release/1.0.0 de regreso a develop"
git branch -q -d release/1.0.0

# ---------- hotfix/readme-campo-active ----------
git checkout -q main
git checkout -q -b hotfix/readme-campo-active
cp "$TMP/README.md" "$TMP/CHANGELOG.md" .
git commit -q -am "fix: corrige el nombre del campo active en la documentacion de Firestore"
git checkout -q main
git merge -q --no-ff hotfix/readme-campo-active -m "hotfix: v1.0.1"
git tag -a v1.0.1 -m "Version 1.0.1: correccion de documentacion"
git checkout -q develop
git merge -q --no-ff hotfix/readme-campo-active -m "merge: hotfix v1.0.1 en develop"
git branch -q -d hotfix/readme-campo-active

git checkout -q main
rm -rf "$TMP"

echo
git log --oneline --graph --all --decorate
echo
echo "Repositorio creado. Ramas:"; git branch
echo "Etiquetas:"; git tag
if [ -n "$(git status --porcelain)" ]; then
  echo "AVISO: quedaron archivos sin versionar:"; git status --short
fi
