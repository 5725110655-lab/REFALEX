# Configurar y desplegar Firebase para REFALEX

La app Android **no se "sube" a Firebase como un sitio web**: la app se conecta al proyecto Firebase mediante `app/google-services.json`. Lo que sí se despliega a Firebase son las **reglas de seguridad** de Firestore y Storage (carpeta `firebase/`).

Proyecto configurado actualmente: `multistoreapp-cbbf4` (ver `.firebaserc` y `app/google-services.json`).

---

## 1. Consola de Firebase (una sola vez)

1. Entra a https://console.firebase.google.com/ y abre el proyecto (o crea uno nuevo).
2. **Agregar app → Android** con el paquete `com.example.multistoreapp`.
   - Si creaste un proyecto nuevo, descarga su `google-services.json` y reemplaza `app/google-services.json`. Después cambia el id en `.firebaserc`.
3. **Authentication → Sign-in method →** habilita **Correo electrónico/contraseña**.
4. **Firestore Database → Crear base de datos** (modo producción, región `nam5` o la más cercana).
5. (Opcional) **Storage → Comenzar**, si vas a subir imágenes. Puede requerir el plan Blaze.

## 2. Instalar Firebase CLI

Requiere Node.js LTS (https://nodejs.org/).

```powershell
npm install -g firebase-tools
firebase --version
firebase login
firebase projects:list
```

## 3. Desplegar las reglas

Desde la carpeta `REFALEX` (donde está `firebase.json`):

```powershell
firebase use multistoreapp-cbbf4
firebase deploy --only firestore:rules,firestore:indexes
firebase deploy --only storage          # solo si habilitaste Storage
```

O todo junto: `firebase deploy`. También existe el script `scripts\desplegar-firebase.ps1`.

> Alternativa sin CLI: en la consola, **Firestore → Reglas**, pega el contenido de `firebase/firestore.rules` y pulsa **Publicar**. Lo mismo en **Storage → Reglas** con `firebase/storage.rules`.

## 4. Probar las reglas localmente (opcional)

```powershell
firebase emulators:start
```

Abre la interfaz en http://localhost:4000 para revisar Auth, Firestore y Storage sin tocar la base real.

## 5. Ejecutar la app

1. Abre `REFALEX` en Android Studio y sincroniza Gradle.
2. Ejecuta `app` en un emulador con Google Play Services o en un dispositivo.
3. Registra un vendedor → registra su tienda → agrega productos en Inventario.
4. En la consola verifica que aparecen documentos en `users`, `stores` y `products`.

## 6. Seguridad

- `google-services.json` contiene claves de **cliente**; se puede subir a GitHub. La protección real son las reglas desplegadas.
- Si el repositorio es público, en Google Cloud Console → **APIs y servicios → Credenciales**, restringe la API key a apps Android con el paquete `com.example.multistoreapp` y la huella SHA-1 de tu firma.
- **Nunca** subas archivos `service-account*.json` ni `*-firebase-adminsdk-*.json` (ya están en `.gitignore`).
- Si cambias las reglas, vuelve a ejecutar `firebase deploy --only firestore:rules` y haz commit del cambio.
