# Control de versiones de REFALEX con Git y GitHub

Guía paso a paso basada en el manual de ProGit de la materia: configuración, repositorio local, repositorio remoto (HTTPS y SSH), ramas, etiquetas, flujo de trabajo y comandos de reparación.

> Todos los comandos se ejecutan en PowerShell o CMD **dentro de la carpeta `REFALEX`** (la que contiene `settings.gradle.kts`). Nunca hagas `git init` ni `git add .` en una carpeta superior.

---

## 1. Requisitos previos

1. Descarga e instala Git: https://git-scm.com/downloads
2. Crea una cuenta gratuita en https://github.com/
3. Verifica la instalación:

```powershell
git --version
```

## 2. Configurar las credenciales (solo la primera vez en la computadora)

```powershell
git config --global user.name "TuNombre"
git config --global user.email "tu-correo@ejemplo.com"

# Comprobar
git config user.name
git config user.email
git config --list
```

Alias opcionales (atajos de comandos):

```powershell
git config --global alias.st status
git config --global alias.lg "log --oneline --graph --all --decorate"
```

## 3. Repositorio local

> **El proyecto ya incluye el repositorio local** (carpeta oculta `.git`) con este historial:
> `main` y `develop`, las ramas `feature/login`, `feature/registro`, `feature/inventario` y `feature/firebase-reglas` integradas en `develop`,
> `release/1.0.0` y `hotfix/readme-campo-active` integradas en `main`, un ejemplo de `git revert` y las etiquetas `v0.1.0`, `v1.0.0` y `v1.0.1`.
> Compruébalo con `git log --oneline --graph --all` y `git tag`. Ya puedes pasar al punto 4.
>
> Para que los commits salgan con **tu** nombre, vuelve a generar el historial en Git Bash (se instala con Git):
>
> ```bash
> bash scripts/crear-repositorio.sh "Tu Nombre" "tu-correo@ejemplo.com"
> ```

Así se crea un repositorio desde cero (referencia del manual):

```powershell
cd C:\ruta\a\REFALEX
git init
git branch -M main          # la rama principal se llama main (en el manual: master)
git status                  # archivos en U (untracked)
git add .                   # pasan a A (added) / staging area
git status
git commit -m "chore: version inicial de REFALEX"
git log --oneline
```

Etiqueta la primera versión (igual que en el manual con `git tag -a`):

```powershell
git tag -a v1.0.0 -m "Primera version: login, registro, tiendas e inventario"
git tag
git describe --tags
```

> Atajo: `scripts\subir-github.ps1` conecta el repositorio con GitHub y sube main, develop y las etiquetas.

## 4. Repositorio remoto en GitHub

1. En GitHub pulsa **New repository**.
2. Nombre: `REFALEX`. Descripción: *App Android para refaccionaria de motocicletas*.
3. Elige **Public** o **Private** según indique el docente.
4. **NO** marques *Add a README*, *.gitignore* ni *license*: el proyecto ya los trae (`README.md`, `.gitignore`, `LICENSE`). Si los marcas, el primer `push` será rechazado.
5. Pulsa **Create repository** y copia la URL del botón **Code** (HTTPS).

### 4.1 Conectar por HTTPS

```powershell
git remote add origin https://github.com/TU_USUARIO/REFALEX.git
git remote -v
git push -u origin main
git push -u origin develop
git push origin --tags
```

La primera vez se abrirá una ventana para iniciar sesión en GitHub. No escribas tu contraseña ni tokens dentro del código.

### 4.2 Conectar por SSH (opcional, sin pedir usuario cada vez)

```powershell
ssh-keygen -t ed25519 -C "tu-correo@ejemplo.com"
# Enter a todo para usar la ruta por defecto
type $env:USERPROFILE\.ssh\id_ed25519.pub
```

Copia todo el texto que aparece y pégalo en GitHub → foto de perfil → **Settings** → **SSH and GPG keys** → **New SSH key**. Después:

```powershell
ssh -T git@github.com
git remote set-url origin git@github.com:TU_USUARIO/REFALEX.git
git remote -v
```

(El manual usa `ssh-keygen -t rsa -b 4096 -C correo`; también funciona.)

## 5. Estrategia de ramas (branching)

| Rama | Sale de | Se integra en | Uso |
|---|---|---|---|
| `main` | — | — | Código estable / producción. No se desarrolla aquí. |
| `develop` | `main` | `release/*` | Integración de nuevas funcionalidades. |
| `feature/<nombre>` | `develop` | `develop` | Una funcionalidad nueva (catálogo, carrito, pedidos…). Se borra al integrarla. |
| `release/<versión>` | `develop` | `main` y `develop` | Pruebas antes de entregar una versión. |
| `hotfix/<nombre>` | `main` | `main` y `develop` | Corrección urgente ("cambios en caliente"). |

Crear `develop` y subirla:

```powershell
git checkout -b develop
git push -u origin develop
```

Trabajar una funcionalidad:

```powershell
git checkout develop
git pull origin develop
git checkout -b feature/catalogo
# ... programar y probar ...
git add .
git commit -m "feat: agrega catalogo de productos para clientes"
git push -u origin feature/catalogo
```

En GitHub abre un **Pull Request** de `feature/catalogo` → `develop`. Al aprobarlo, borra la rama:

```powershell
git checkout develop
git pull origin develop
git branch -d feature/catalogo
```

Liberar una versión:

```powershell
git checkout -b release/1.1.0 develop
# pruebas y ajustes finales, luego:
git checkout main
git merge --no-ff release/1.1.0 -m "release: v1.1.0"
git tag -a v1.1.0 -m "Version 1.1.0"
git checkout develop
git merge --no-ff release/1.1.0
git push origin main develop --tags
git branch -d release/1.1.0
```

Otros comandos de ramas del manual:

```powershell
git branch                      # ramas locales (* = rama actual)
git branch -a                   # locales y remotas
git branch -m viejo nuevo       # renombrar
git branch -d rama              # borrar (usar -D para forzar)
```

## 6. Flujo diario

```powershell
git status
git pull                         # traer cambios de GitHub antes de empezar
git add .
git commit -m "fix: corrige validacion de precio en inventario"
git push
```

Convención de mensajes: `feat:` nueva función, `fix:` corrección, `docs:` documentación, `chore:` configuración, `refactor:` reorganización sin cambiar comportamiento.

## 7. Corregir y deshacer

```powershell
git commit --amend -m "mensaje corregido"     # cambiar el mensaje del último commit (antes de push)
git add Archivo.kt; git commit --amend --no-edit   # agregar un archivo olvidado
git reset HEAD Archivo.kt                     # sacar un archivo del staging (deshacer add)
git checkout -- Archivo.kt                    # descartar cambios locales del archivo
git revert <SHA>                              # deshacer un commit dejando registro
git stash / git stash list / git stash pop    # guardar cambios temporalmente
git clean -n                                  # ver qué archivos sin seguimiento se borrarían (-f los borra)
```

## 8. Inspección y comparación

```powershell
git log --oneline --graph --all
git show <SHA>
git shortlog
git diff <SHA1>..<SHA2>
git blame app/src/main/java/com/example/multistoreapp/MainActivity.kt
git grep -n "Firestore"
git checkout HEAD~1     # moverse al commit anterior (volver con: git checkout main)
```

Avanzado: `git cherry-pick <SHA>` copia un commit de otra rama; `git rebase develop` reaplica tus commits sobre la punta de `develop` (solo en ramas que no compartes).

## 9. Clonar en otra computadora

```powershell
git clone https://github.com/TU_USUARIO/REFALEX.git
cd REFALEX
git checkout develop
```

## 10. Verificación final

- En GitHub aparecen `README.md`, `LICENSE`, `GITHUB.md`, `FIREBASE.md`, `docs/`, `app/`, `gradle/` y `firebase/`.
- Existen las ramas `main` y `develop`, y la etiqueta `v1.0.0` (pestaña **Tags**).
- La pestaña **Actions** muestra el build de *Android CI* en verde.
- La pestaña **Commits** muestra el historial.
