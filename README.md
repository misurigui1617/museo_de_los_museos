# Museo de los Museos — Backend, Microservicios y App Móvil

**Asignatura:** DSY1105 — Desarrollo de Aplicaciones Móviles  
**Arquitectura:** MVVM (Kotlin + Jetpack Compose + Material 3 + Retrofit) integrada con 3 servicios en Spring Boot (Java 21 + Maven) y PostgreSQL en Docker.

---

## 1. Nombre del Proyecto

**Museo de los Museos** (`aplicacion_movil_museo` + `museo-backend`). Es una app móvil Android en Kotlin con Jetpack Compose conectada a microservicios en Spring Boot para explorar museos en mapa, escanear códigos QR, ver el clima en vivo y comprar productos o cursos del catálogo.

---

## 2. Integrantes

- **Javier Cayulef** — App móvil Android (Kotlin/Compose/MVVM), microservicios Spring Boot y pruebas unitarias.

---

## 3. Funcionalidades

### App móvil (`aplicacion_movil_museo`)

- **Login, registro y roles:** roles _Cliente_ (`CLIENT`), _Investigador_ (`INVESTIGATOR`) y _Administrador_ (`ADMIN`), con avatar y edición de perfil.
- **Mapa GPS interactivo (OSMDroid):** filtro por países (Chile, Argentina, México), marcadores, toque prolongado y tarjetas flotantes.
- **Fichas de museos y clima en vivo:** reseñas, acceso a sitio web, edición de fichas y clima actual (`°C` y viento en `km/h`) desde Open-Meteo.
- **Lector QR:** cámara con Google Code Scanner ML Kit y validación de códigos (ej. `MMDH-CHILE`, `MUSEO-M3`, `PUB-P2`).
- **Catálogo, favoritos y carrito:** productos/cursos con control de stock, imágenes locales (`cat1.jpg` a `cat4.jpg`), pestañas de favoritos (_Museos_ y _Catálogo_), cálculo de envío y pago con tarjeta.
- **Pruebas unitarias:** pruebas en repositorio, ViewModels y Retrofit usando JUnit, MockK y Kotest (20 tests en la suite de la app).

### Backend y microservicios (`museo-backend`)

- **Museos (`:8080` → `museo_db`):** CRUD de museos con UUID, actualización parcial (`PUT`) y subida/descarga de imágenes (`uploads/`, hasta 5 MB).
- **Catálogo y órdenes (`:8081` → `catalogo_db`):** CRUD de productos y órdenes, estados (`PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`), validación de usuario y stock, descuento al crear orden, devolución de stock al borrar y cálculo de envío (nacional: `5000 + 1000 * cantidad`; internacional: `25000 + 3000 * cantidad`).
- **Usuarios (`:8082` → `usuarios_db`):** CRUD de usuarios, contraseña con BCrypt (sin exponer el hash en la respuesta pública), rol `CLIENT` por defecto y validación de correos repetidos.

---

## 4. Endpoints Utilizados

### Microservicios (Spring Boot)

- **Museos (`:8080` — `museo_db`):**
  - `GET /api/museos`, `GET /api/museos/{id}`, `POST /api/museos`, `PUT /api/museos/{id}`, `DELETE /api/museos/{id}`
  - `POST /api/museos/{id}/imagen`, `GET /api/museos/{id}/imagen`
- **Catálogo y órdenes (`:8081` — `catalogo_db`):**
  - `GET /api/productos`, `GET /api/productos/{id}`, `POST /api/productos`, `PUT /api/productos/{id}`, `DELETE /api/productos/{id}`
  - `GET /api/ordenes`, `GET /api/ordenes/{id}`, `POST /api/ordenes`, `DELETE /api/ordenes/{id}`, `PUT /api/ordenes/{id}/estado?status=...`
- **Usuarios (`:8082` — `usuarios_db`):**
  - `GET /api/usuarios`, `GET /api/usuarios/{id}`, `POST /api/usuarios`, `PUT /api/usuarios/{id}`, `DELETE /api/usuarios/{id}`

### API externa

- **Open-Meteo:** `https://api.open-meteo.com/v1/forecast`
  - `GET /v1/forecast?latitude={lat}&longitude={lon}&current_weather=true` (temperatura y viento según coordenadas del museo).

### Base de datos y comunicación entre servicios

- PostgreSQL en Docker (`museo-postgres` en `localhost:5432`) con `museo_db`, `catalogo_db` y `usuarios_db` (credenciales por defecto `museo` / `cambiar123`).
- Al crear una orden (`POST /api/ordenes` en `:8081`), `OrdenService` valida al usuario llamando por HTTP con `Spring RestClient` (`UserServiceClient`, timeout de 2s) a `GET http://localhost:8082/api/usuarios/{id}`, sin acceder directamente a la BD de usuarios.

---

## 5. Pasos para Ejecutar

### Requisitos

- **Backend:** Java 21, Maven Wrapper (`mvnw.cmd`) y Docker con PostgreSQL (`museo-postgres`).
- **App Android:** Android Studio con JDK 17 o 21 y Android SDK 35+ (minSdk 26).

![Evidencia APK firmado y .jks](docs/apk.png)
![Evidencia Tablero Trello](docs/trello.png)
![Evidencia Historias de Usuario](docs/historias.png)

### Comandos en PowerShell

```powershell
# 1. Levantar PostgreSQL en Docker y crear las 3 bases de datos
docker start museo-postgres
.\scripts\create-databases.ps1

# 2. Levantar los 3 servicios Spring Boot (cada uno en su consola)
# Puerto 8080 (raíz museo-backend)
.\mvnw.cmd spring-boot:run

# Puerto 8081 (catalogo-ordenes-service)
cd .\microservices\catalogo-ordenes-service
..\..\mvnw.cmd spring-boot:run

# Puerto 8082 (usuarios-service)
cd .\microservices\usuarios-service
..\..\mvnw.cmd spring-boot:run

# 3. Túnel ADB reverse para que el emulador llegue a localhost
adb reverse tcp:8080 tcp:8080
adb reverse tcp:8081 tcp:8081
adb reverse tcp:8082 tcp:8082

# 4. Compilar en Debug y correr pruebas unitarias de la app
.\gradlew app:assembleDebug
.\gradlew app:testDebugUnitTest

trello:
https://trello.com/b/WMhfEEvX/museo-de-los-museos-dsy1105
```
