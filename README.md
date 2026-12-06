# PatitasSOS - Aplicación Móvil Android

**PatitasSOS** (`com.upchiapas.kt_template`) es una plataforma móvil desarrollada en Kotlin nativo para la gestión integral de mascotas, alertas de extravío (Radar SOS), cartilla médica digital con notas de voz clínicas y módulo de adopciones y contacto.

---

##  Arquitectura del Proyecto

El proyecto sigue estrictamente los principios de **Clean Architecture**, **MVVM (Model-View-ViewModel)**, **UDF (Unidirectional Data Flow)** y principios **SOLID**:

```
app/src/main/java/com/upchiapas/kt_template/
├── data/                  # Capa de Datos (Data Layer)
│   ├── hardware/          # Implementaciones de hardware (GPS, Audio, Cámara)
│   ├── local/             # Room Database & DataStore Preferences
│   ├── mapper/            # Mapeadores DTO/Entity <-> Domain Model
│   ├── remote/            # Retrofit API Services, Interceptors & DTOs
│   └── repository/        # Implementaciones de Repositorios
├── di/                    # Módulos de Inyección de Dependencias (Hilt)
├── domain/                # Capa de Dominio (Domain Layer - Pure Kotlin)
│   ├── hardware/          # Contratos/Interfaces de Hardware
│   ├── model/             # Modelos de Dominio
│   ├── repository/        # Contratos/Interfaces de Repositorios
│   ├── usecase/           # Casos de Uso (Business Logic)
│   └── util/              # Clases de utilidad (Resource<T>)
├── presentation/          # Capa de Presentación (UI Layer)
│   ├── components/        # Componentes reutilizables de Jetpack Compose
│   ├── features/          # Pantallas y ViewModels agrupados por feature
│   └── navigation/        # AppNavGraph y Rutas Navigation Compose
└── ui/                    # Tema de Jetpack Compose (Color, Type, Theme)
```

---

##  Stack Tecnológico

- **Lenguaje**: Kotlin 2.1.0 / Target SDK 37 (Java 21).
- **UI Toolkit**: Jetpack Compose con Material Design 3.
- **Inyección de Dependencias**: Hilt (Dagger Hilt 2.60.1).
- **Red & API**: Retrofit 3.0.0, OkHttp 5.5.1, kotlinx.serialization.
- **Base de Datos Local**: Room 2.8.5 (Offline-First Cache).
- **Almacenamiento Preferencias**: DataStore Preferences 1.3.0.
- **Carga de Imágenes**: Coil 2.7.0.
- **Hardware & Servicios**:
  - **Ubicación GPS**: Google Play Services FusedLocationProviderClient.
  - **Audio**: MediaRecorder / MediaPlayer Android SDK.
  - **Cámara**: Camera Capture & Compression API.
  - **Notificaciones**: Firebase Cloud Messaging (FCM Client SDK).
- **Testing**: JUnit 4, `kotlinx-coroutines-test`, Fakes/Mocks en `app/src/test/`.

---

##  Roles de Usuario y Flujos Principales

La aplicación soporta autenticación basada en JWT y diferenciación de experiencia según el rol del usuario:

1. **`DUENO_ADOPTANTE` (Tutor / Adoptante)**:
   - Registro y Login de usuario.
   - **Mis Mascotas**: Registro de mascotas con fotografía y datos generales.
   - **Cartilla Médica**: Consulta de historial médico de mascotas.
   - **Radar SOS**: Publicación de alertas de extravío y reporte de avistamientos comunitarios con evidencia fotográfica y coordenadas GPS.
   - **Contacto / Soporte**: Formulario directo de contacto.

2. **`VETERINARIO_REFUGIO` (Veterinario / Refugio)**:
   - Dashboard especializado para profesionales de salud animal y refugios.
   - **Cartilla Médica Digital**: Emisión de recetas, notas clínicas y grabación de notas de voz clínicas (máximo 30 segundos).
   - **Radar SOS**: Seguimiento de alertas y avistamientos en el área.
   - **Adopciones**: Gestión e interacción comunitaria.

---

##  Configuración del Entorno de Desarrollo

### 1. Clonar el proyecto
```bash
git clone https://github.com/usuario/PatitasSOS.git
cd PatitasSOS
```

### 2. Configurar `BASE_URL` de la API
La URL base del backend HTTPS en producción está configurada en `app/src/main/java/com/upchiapas/kt_template/di/NetworkModule.kt`:
```kotlin
private const val BASE_URL = "https://patitassos-api.onrender.com/"
```
Para entornos de desarrollo local o staging, actualizar dicha constante o pasarla mediante `local.properties`.

### 3. Firebase (Opcional para FCM)
Asegurarse de colocar el archivo `google-services.json` en el directorio `app/` únicamente si se habilitan las notificaciones push de desarrollo personalizado. No se deben incluir llaves de cuenta de servicio (`serviceAccountKey.json`) en el código fuente de la app cliente.

---

## Ejecución de Pruebas Unitarias

Para ejecutar la suite completa de unit tests (fakes, use cases, ViewModels y reglas JUnit):

```bash
./gradlew app:testDebugUnitTest
```

---

## Generación del Paquete de Aplicación (APK)

Para compilar e instalar la versión Debug en un dispositivo o emulador:

```bash
# Compilar APK Debug
./gradlew app:assembleDebug
```

Ubicación del ejecutable APK generado:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 🔒 Auditoría de Seguridad

- **CERO Claves de Servicio Expuestas**: Se verificó la ausencia de credenciales de backend (`serviceAccountKey.json`, llaves privadas GCP/Firebase Admin).
- **HTTPS Enforced**: Comunicación segura con servidor HTTPS (`https://patitassos-api.onrender.com/`).
- **Control de Permisos**: Declaración estricta y manejo dinámico de permisos en tiempo de ejecución (`CAMERA`, `RECORD_AUDIO`, `ACCESS_FINE_LOCATION`, `POST_NOTIFICATIONS`).
