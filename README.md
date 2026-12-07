# 🐾 PatitasSOS — Aplicación Móvil Nativa Android

**PatitasSOS** (`com.upchiapas.kt_template`) es una plataforma móvil nativa desarrollada en Kotlin y Jetpack Compose para la gestión integral del bienestar animal: adopciones responsables, cartilla médica digital con notas de voz clínicas y soporte sin conexión (*offline-first*), y un radar comunitario geolocalizado para mascotas extraviadas.

Proyecto Integrador (Unidad 4) — **Universidad Politécnica de Chiapas** | Asignatura: *Desarrollo de Aplicaciones Móviles*.

---

## 🔗 Repositorios y Conexión con el Backend

El ecosistema está desacoplado en dos repositorios independientes conectados mediante API RESTful sobre HTTPS y Firebase Cloud Messaging (FCM):

| Recurso | Enlace / Endpoint | Descripción |
| :--- | :--- | :--- |
| 📱 **Repositorio Android** | https://github.com/FernadoOXD/PatitasSOS.git | Cliente móvil nativo (Kotlin, Jetpack Compose, Clean Architecture). |
| ⚙️ **Repositorio Backend** | https://github.com/FernadoOXD/patitassos-api.git | API RESTful en Node.js, Express, Prisma ORM (PostgreSQL), Cloudinary y Firebase Admin SDK. |
| 🌐 **API en Producción (HTTPS)** | `https://patitassos-api.onrender.com/api/v1` | Servidor desplegado en la nube consumido por la app Android. |
| 📖 **Documentación Swagger** | `https://patitassos-api.onrender.com/api-docs` | Especificación interactiva OpenAPI 3.0 de todos los endpoints. |
| 🩺 **Health Check** | `https://patitassos-api.onrender.com/api/v1/health` | Verificación de disponibilidad del servidor en tiempo real. |

---

## 🔑 Cuentas de Prueba (Entorno Demo)

Para evaluar los flujos completos entre ambos roles de usuario sin necesidad de crear cuentas desde cero (aunque el registro público está activo), la base de datos cuenta con usuarios precargados:

| Rol en el Sistema | Correo Electrónico | Contraseña | Capacidades Principales |
| :--- | :--- | :--- | :--- |
| **`VETERINARIO_REFUGIO`** | `vet@patitassos.com` | `Password123` | Publicar mascotas en adopción, aprobar/rechazar solicitudes, registrar consultas/vacunas con nota de voz (30s). |
| **`DUENO_ADOPTANTE`** | `dueno@patitassos.com` | `Password123` | Registrar/eliminar mascotas propias, solicitar adopciones, consultar cartilla offline con audio y activar alertas SOS. |

---

## 🏗️ Arquitectura del Proyecto

El proyecto sigue estrictamente **Clean Architecture**, **MVVM (Model-View-ViewModel)**, **UDF (Unidirectional Data Flow)** y principios **SOLID** (SRP, ISP, DIP) y **DRY**:

```text
app/src/main/java/com/upchiapas/kt_template/
├── data/                  # Capa de Datos (Data Layer)
│   ├── fcm/               # Servicio receptor Push (PatitasFirebaseMessagingService)
│   ├── hardware/          # Implementaciones nativas (CameraX, FusedLocation, MediaRecorder)
│   ├── local/             # Room Database (caché offline) & DataStore Preferences (sesión JWT)
│   ├── mapper/            # Mapeadores DTO/Entity <-> Domain Model
│   ├── remote/            # Retrofit API Services, Interceptors (JWT / HTTP 401), DTOs y SafeApiCall
│   └── repository/        # Implementaciones de Repositorios de Dominio
├── di/                    # Módulos de Inyección de Dependencias (Hilt)
├── domain/                # Capa de Dominio (Pure Kotlin, sin dependencias de Android/Retrofit)
│   ├── hardware/          # Interfaces segregadas de sensores (ISP)
│   ├── model/             # Entidades puras de negocio
│   ├── repository/        # Contratos de acceso a datos y sesión
│   ├── usecase/           # Casos de uso atómicos agrupados por proceso (SRP)
│   └── util/              # Wrapper de estados Resource<T>
├── presentation/          # Capa de Presentación (UI Layer - Compose-First)
│   ├── components/        # Componentes DRY (StateViews, PermissionHandler, CameraPreviewCapture, AudioPlayerBar, PetCard)
│   ├── features/          # Pantallas sin estado + ViewModels (StateFlow) + UiState por módulo
│   └── navigation/        # Screen.kt y AppNavGraph.kt (rutas por rol, limpieza de backstack y DeepLinks FCM)
└── ui/theme/              # Sistema de diseño Material 3 (Color, Type, Theme)
```

---

## 🛠️ Stack Tecnológico

* **Lenguaje y Compilación:** Kotlin 2.1.0 / Target SDK 37 / Java 21 / Version Catalog (`gradle/libs.versions.toml`).
* **UI Toolkit:** Jetpack Compose con Material Design 3 y observación reactiva con `collectAsStateWithLifecycle()`.
* **Inyección de Dependencias:** Dagger Hilt (`2.60.1`).
* **Red y Serialización:** Retrofit `3.0.0`, OkHttp `5.5.1`, `kotlinx.serialization`, `AuthInterceptor` y manejo global de expiración `HTTP 401`.
* **Persistencia Local:** Room `2.8.5` (caché offline de cartilla médica) y DataStore Preferences `1.3.0` (sesión JWT).
* **Carga de Imágenes:** Coil `2.7.0` (integrado con URLs seguras HTTPS de Cloudinary).
* **Hardware Nativo (Encapsulado en `domain/hardware`):**
  * **Cámara (`CameraX`):** Captura en tiempo real con compresión JPEG (`<= 1080px`) y liberación de cámara en `DisposableEffect`.
  * **Micrófono (`MediaRecorder` / `MediaPlayer`):** Grabación de notas de voz clínicas con corte estricto a 30 segundos y liberación de recurso.
  * **Ubicación GPS (`FusedLocationProviderClient`):** Georreferenciación exacta para alertas SOS y avistamientos.
* **Notificaciones Push:** Firebase Cloud Messaging (`PatitasFirebaseMessagingService`) con canal `patitassos_alerts_channel` y navegación *DeepLink* directo al recurso (`adoptions_list`, `medical_card`, `lost_alert_detail`).
* **Testing:** JUnit 4, `kotlinx-coroutines-test` y *fakes* deterministas en `app/src/test/`.

---

## 🔄 Roles de Usuario y Procesos de Negocio

1. **Autenticación, Gestión Híbrida de Mascotas y Soporte (`HU-01` a `HU-05`):**
   * Registro e inicio de sesión con selección de rol, persistencia de sesión en DataStore, cierre de sesión limpio (desvinculando el token FCM y limpiando el *backstack*) y módulo **Contáctame** conectado a `POST /api/v1/contact` más Intents nativos (Correo, Llamada y WhatsApp).
   * Alta híbrida de mascotas con fotografía real y eliminación segura de mascotas propias (`DELETE /api/v1/pets/:id`).
2. **Proceso 1 — Gestión de Adopciones (`HU-06` a `HU-09`):**
   * **Veterinario / Refugio:** Publica mascotas disponibles (`DISPONIBLE_ADOPCION`) con CameraX y evalúa solicitudes recibidas (`APROBADA` / `RECHAZADA`), transfiriendo automáticamente la propiedad al adoptante y disparando notificación Push.
   * **Dueño / Adoptante:** Explora el catálogo disponible, envía solicitudes de adopción y consulta el dictamen de sus trámites.
3. **Proceso 2 — Control Clínico y Cartilla Médica Offline (`HU-10` a `HU-12`):**
   * **Veterinario / Refugio:** Localiza pacientes registrados mediante buscador y registra vacunas, desparasitaciones o consultas adjuntando una nota de voz clínica de hasta 30 segundos.
   * **Dueño / Adoptante:** Consulta el historial médico de sus mascotas, reproduce las indicaciones de audio del veterinario y accede a toda su cartilla **sin conexión a internet (Modo Avión)** gracias a la sincronización local en **Room**.
4. **Proceso 3 — Radar Comunitario de Extravío y Avistamientos (`HU-13` a `HU-15`):**
   * **Propietario:** Activa alertas SOS capturando su ubicación GPS en tiempo real y marca la alerta como resuelta al reencontrarse con su mascota.
   * **Comunidad:** Visualiza alertas activas cercanas y reporta avistamientos adjuntando fotografía tomada al momento (`CameraX`) y coordenadas GPS, notificando de inmediato al dueño.

---

## 💻 Configuración del Entorno de Desarrollo

### 1. Clonar el repositorio móvil
```bash
git clone https://github.com/FernadoOXD/PatitasSOS.git
cd PatitasSOS
```

### 2. Verificar `BASE_URL` de la API
La URL del servidor desplegado en producción se encuentra configurada en `app/src/main/java/com/upchiapas/kt_template/di/NetworkModule.kt`:
```kotlin
private const val BASE_URL = "https://patitassos-api.onrender.com/api/v1/"
```
*(Si deseas apuntar a una instancia local de `patitassos-api`, actualiza esta constante o usa la IP de tu máquina en red local).*

### 3. Configuración de Firebase (FCM)
El proyecto requiere el archivo de configuración cliente `app/google-services.json` vinculado al proyecto Firebase del backend para recibir notificaciones push. Por seguridad, ninguna clave privada de servidor (`serviceAccountKey.json`) forma parte del repositorio Android.

---

## 🧪 Ejecución de Pruebas Unitarias

Para ejecutar la suite completa de pruebas unitarias con *fakes* (casos de uso de adopciones, cartilla médica, radar y ViewModels):

```bash
./gradlew testDebugUnitTest
```

---

## 📦 Generación del Paquete de Aplicación (APK)

Para compilar el APK listo para instalar y probar en dispositivos físicos Android:

```bash
./gradlew app:assembleDebug
```

Ruta del archivo generado:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 🔒 Auditoría de Seguridad y Buenas Prácticas

* **Cero credenciales sensibles expuestas:** Ausencia total de llaves de cuenta de servicio (`serviceAccountKey.json`, secretos de Cloudinary o tokens privados) en el código fuente cliente.
* **Tráfico cifrado (HTTPS):** Comunicación exclusiva con el backend en Render bajo TLS/HTTPS y reglas de conservación de serialización R8 en `app/src/main/keepRules/rules.keep`.
* **Gestión responsable de permisos y hardware:** Solicitud en tiempo de ejecución de `CAMERA`, `RECORD_AUDIO`, `ACCESS_FINE_LOCATION` y `POST_NOTIFICATIONS` con redirección a Ajustes del sistema ante rechazo permanente y liberación explícita de sensores al abandonar cada pantalla.