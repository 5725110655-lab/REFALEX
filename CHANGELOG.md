# Historial de versiones

Formato basado en *Keep a Changelog*. Cada versión se marca en Git con una etiqueta (`git tag -a vX.Y.Z`).

## [Sin publicar]
### Pendiente
- Catálogo de productos para clientes.
- Edición de productos e imágenes con Firebase Storage.
- Carrito, pedidos y recuperación de contraseña.

## [1.0.1] - 2026-12-04
### Corregido
- README: el campo de la tienda se llama `active`, no `isActive` (hotfix).

## [1.0.0] - 2026-12-04
### Agregado
- Registro de clientes y vendedores con Firebase Authentication.
- Inicio de sesión con navegación según rol (SELLER / CUSTOMER).
- Registro de tienda asociada al vendedor.
- Inventario por tienda: alta, consulta y eliminación de productos.
- Arquitectura por capas con Hilt (core, domain, data, di, presentation).
- Reglas de seguridad de Firestore y Storage.
- Configuración de Firebase CLI (`firebase.json`, `.firebaserc`, índices).
- Integración continua con GitHub Actions.
- Documentación de Git/GitHub (`GITHUB.md`), Firebase (`FIREBASE.md`) y licencia MIT.
