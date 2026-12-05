# REFALEX 🏍️

Aplicación Android para una refaccionaria de motocicletas, desarrollada con **Kotlin, Jetpack Compose, Firebase Authentication y Cloud Firestore**.

## Funcionalidades incluidas
- Registro de clientes y vendedores con Firebase Authentication.
- Inicio de sesión y consulta del perfil en Firestore.
- Registro de tiendas/refaccionarias asociadas al vendedor autenticado.
- Inventario de productos por tienda: alta, consulta y eliminación.
- Datos de producto: nombre, categoría, compatibilidad de motocicleta, descripción, precio y existencias.
- Arquitectura por capas: `core/model`, `domain/repository`, `data/repository`, `di`, `presentation`.
- Inyección de dependencias con Hilt.
- Reglas iniciales de seguridad para Firestore y Storage en `firebase/`.

## Requisitos
- Android Studio compatible con el Android Gradle Plugin configurado.
- JDK 17.
- Android SDK indicado por `compileSdk` en `app/build.gradle.kts`.
- Proyecto Firebase propio con Authentication y Cloud Firestore habilitados.

## Configuración de Firebase
1. Entra a https://console.firebase.google.com/ y crea/selecciona tu proyecto.
2. Registra una aplicación Android con el identificador `com.example.multistoreapp`.
3. Descarga `google-services.json` y colócalo en `app/google-services.json` (reemplaza el archivo de ejemplo incluido si usas otro proyecto).
4. En Firebase Console > Authentication > Sign-in method, habilita **Correo electrónico/contraseña**.
5. Crea la base de datos **Cloud Firestore**.
6. En Firestore > Rules, publica el contenido de `firebase/firestore.rules`.
7. Si se utilizarán imágenes, habilita Firebase Storage y publica `firebase/storage.rules`.
8. Para publicar las reglas desde la terminal usa Firebase CLI (ver `FIREBASE.md`).

> Importante: Firebase usa `google-services.json` para identificar el proyecto. Las claves de cliente que contiene no sustituyen las reglas de seguridad. No publiques nunca claves privadas de cuentas de servicio ni archivos `service-account*.json`.

## Estructura de Firestore

```text
users/{uid}
  uid, firstName, lastName, email, phone, role, createAt

stores/{storeId}
  id, sellerId, name, description, category, imageURL, isActive, createAt

products/{productId}
  id, storeId, name, description, category,
  motorcycleCompatibility, price, stock, imageUrl, active, createdAt
```

Las reglas permiten lectura pública del catálogo y limitan la escritura de tiendas/productos al vendedor propietario. Ajusta las reglas antes de publicar una versión productiva y prueba los permisos con Firebase Emulator Suite.

## Ejecutar
1. Abre la carpeta raíz en Android Studio.
2. Comprueba que `app/google-services.json` corresponde a tu proyecto Firebase.
3. Sincroniza Gradle.
4. Ejecuta la configuración `app` en un emulador o dispositivo Android.

También puedes compilar desde la terminal:

```bash
./gradlew assembleDebug
```

En Windows:

```bat
gradlew.bat assembleDebug
```

## Publicar en GitHub
Guía completa (ramas, etiquetas, SSH, flujo de trabajo): **[GITHUB.md](GITHUB.md)**.

Atajo en Windows, después de crear el repositorio vacío en GitHub:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\subir-github.ps1 -Url https://github.com/USUARIO/REFALEX.git
```

## Desplegar en Firebase
Guía completa: **[FIREBASE.md](FIREBASE.md)**. Resumen:

```powershell
npm install -g firebase-tools
firebase login
firebase deploy --only firestore:rules,firestore:indexes
```

## Documentación del proyecto
| Archivo | Contenido |
|---|---|
| `GITHUB.md` | Control de versiones con Git y GitHub |
| `FIREBASE.md` | Configuración y despliegue de Firebase |
| `CHANGELOG.md` | Historial de versiones |
| `docs/` | Documentación del proyecto (Word y PDF) y diagramas |
| `LICENSE` | Licencia MIT |
| `scripts/` | Scripts para subir a GitHub y desplegar reglas |

## Estado / alcance
Esta entrega deja conectada la capa de datos de usuarios, tiendas y productos y agrega una pantalla básica de inventario. El catálogo de compra para clientes, edición de productos, pedidos, pagos, imágenes y recuperación de contraseña todavía pueden desarrollarse como siguientes módulos; no se presentan como funciones terminadas.

> Nota temporal de prueba.
