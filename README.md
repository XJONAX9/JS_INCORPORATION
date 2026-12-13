# Kaiju Inventario - Aplicación Android

## Descripción

Kaiju Inventario es una aplicación móvil desarrollada para la asignatura DSY1105. Su objetivo es facilitar la administración de productos, el control de inventario y el registro de movimientos de stock mediante una interfaz móvil moderna desarrollada en Android bajo arquitectura MVVM.

La aplicación se encuentra conectada a un backend desarrollado en Spring Boot mediante Retrofit, permitiendo la comunicación en tiempo real con servicios REST protegidos con JWT. Además, incorpora persistencia local con Room para modo sin conexión, recursos nativos del dispositivo y consumo de una API externa.

---

## Integrantes

- Jonathan Pozo
- Sebastian Fica

---

## Planificación y Seguimiento (Trello)

- **Tablero Trello:** [Kaiju Inventario](https://trello.com/invite/b/6b1f167c38d8f601b5251b56/ATTI37b66a73f89e74eb62ecc47ad4a10be1E58AC596/kaiju-inventario-eft)

---

## Tecnologías Utilizadas

### Android

- Kotlin
- Jetpack Compose (con transiciones animadas de navegación)
- Navigation Compose
- ViewModel & StateFlow (Arquitectura MVVM)
- Retrofit & OkHttp (Interceptor JWT)
- Room Database (caché local y soporte offline de productos)
- DataStore (persistencia de configuración global)
- Coil (carga de imágenes)
- JUnit4, MockK, Kotlin Coroutines Test & JaCoCo (87 pruebas unitarias, 80% de cobertura)

### Consumo de APIs

- API Propia (Spring Boot)
- Fake Store API

---

## Funcionalidades

### Gestión de Usuarios y Seguridad

- Registro de usuario (nombre completo, RUT, correo, contraseña y confirmación de contraseña).
- Inicio de sesión validado contra el backend con emisión de token JWT (`Authorization: Bearer <token>`).
- Validación de formato de correo, contraseña (mínimo 6 caracteres) y RUT chileno (con dígito verificador).
- **Recuperación de contraseña segura en 2 pasos**:
  1. Solicitud de código temporal de 6 dígitos con validez de 10 minutos (sin revelar si el correo existe).
  2. Confirmación del código y establecimiento de la nueva contraseña.
- **4 Roles de usuario con privilegios diferenciados**: `ADMIN`, `BODEGA`, `SUPERVISOR` y `AUDITOR` (ver tabla de permisos).
- La primera cuenta registrada en el sistema queda como `ADMIN`; las demás quedan como `BODEGA` por defecto.
- **Perfil de usuario editable**: permite actualizar el nombre completo en el servidor y cambiar la foto de perfil usando cámara o galería.
- Cierre de sesión (limpia usuario en memoria y token JWT) y redirección automática al inicio de sesión si el token vence o la cuenta es eliminada.
- Administración de usuarios (solo `ADMIN`): ver cuentas registradas, eliminarlas y cambiar su rol.

### Roles y permisos

| Acción | Admin | Bodega | Supervisor | Auditor |
|--------|:-----:|:------:|:----------:|:-------:|
| Ver todos los productos y el stock | Sí | Sí | Sí | Sí |
| Agregar productos | Sí | Sí | No | No |
| Editar productos | Sí | Sí | No | No |
| Eliminar productos | Sí | Sí | No | No |
| Registrar entradas y salidas | Sí | Sí | Sí | No |
| Ver movimientos de inventario | Sí | Sí | Sí | Sí |
| Ver historial y responsables | Sí | Sí | Sí | Sí |
| Ver usuarios registrados | Sí | No | No | No |
| Eliminar cuentas y cambiar roles | Sí | No | No | No |
| Cambiar configuraciones (Modo especial) | Sí | No | No | No |

Los permisos se aplican tanto en la interfaz de usuario (ocultando o deshabilitando acciones no permitidas) como en el backend mediante Spring Security (retornando `403 Forbidden` ante accesos no autorizados).

### Persistencia Local y Programación Orientada a Objetos

- **Room Database (`AppDatabase` / `ProductoDao`)**: cada vez que se consultan o modifican productos desde el servidor, se sincronizan en SQLite local. Si se pierde la conexión a internet, la aplicación carga automáticamente el inventario almacenado en Room.
- **DataStore**: almacena localmente el estado del Modo especial para consulta sin conexión.
- **Polimorfismo en Operaciones de Inventario**: se implementa una jerarquía basada en `OperacionInventario` con las subclases `EntradaInventario` y `SalidaInventario`, utilizadas activamente en `ProductoViewModel` al registrar movimientos de stock.

### Recursos Nativos

- **Cámara (`CAMERA`)**: captura directa de fotografía para actualizar la imagen de perfil.
- **Galería del dispositivo**: selección de imágenes almacenadas en el teléfono para el perfil.
- **Vibración háptica (`VIBRATE` / `VibracionHelper`)**: retroalimentación física al guardar productos, eliminar registros o confirmar movimientos de inventario.

### Gestión de Inventario y Movimientos

- Crear, editar y eliminar productos con validación de stock mínimo y alertas visuales.
- Registro de entradas y salidas con actualización automática de stock e historial completo.
- Transiciones deslizantes entre pantallas y formularios con iconografía descriptiva.

### API Externa

- Consulta de catálogo externo obtenido desde Fake Store API (`https://fakestoreapi.com`) con visualización de imágenes, categorías y precios.

---

## Arquitectura

```text
UI (Jetpack Compose + Animaciones + Recursos Nativos)
        ↓
ViewModel (MVVM + StateFlow)
        ↓
Repository / Retrofit (JWT)  ←→  Room Database / DataStore (Persistencia Local)
        ↓
Spring Boot Microservicios (REST API)
```

---

## Endpoints Consumidos con Retrofit

### Autenticación, recuperación y usuarios

- `POST /api/v1/kaiju/auth/registro`
- `POST /api/v1/kaiju/auth/login`
- `POST /api/v1/kaiju/auth/recuperar-password/solicitar`
- `POST /api/v1/kaiju/auth/recuperar-password/confirmar`
- `PUT /api/v1/kaiju/auth/perfil`
- `GET /api/v1/kaiju/auth/usuarios` (`ADMIN`)
- `DELETE /api/v1/kaiju/auth/usuarios/{id}` (`ADMIN`)
- `PUT /api/v1/kaiju/auth/usuarios/{id}/rol` (`ADMIN`)

### Configuración

- `GET /api/v1/kaiju/configuracion`
- `PUT /api/v1/kaiju/configuracion` (`ADMIN`)

### Productos

- `GET /productos`
- `POST /productos` (`ADMIN`, `BODEGA`)
- `PUT /productos/{codigo}` (`ADMIN`, `BODEGA`)
- `DELETE /productos/{codigo}` (`ADMIN`, `BODEGA`)

### Movimientos

- `GET /movimientos`
- `POST /movimientos` (`ADMIN`, `BODEGA`, `SUPERVISOR`)

---

## Requisitos

- Android 9.0 (API 28) o superior
- Android Studio
- Backend Spring Boot ejecutándose
- Conexión a internet (con respaldo local mediante Room)

---

## Configuración de la conexión al backend

La dirección del backend se define en `app/src/main/java/com/example/js_incorporation/network/RetrofitClient.kt`:

```kotlin
private const val BASE_URL = "[http://10.0.2.2:8080/](http://10.0.2.2:8080/)"
```

- `10.0.2.2` funciona **solo en el emulador** de Android Studio (apunta al computador que lo ejecuta).
- Si se usa un dispositivo físico, reemplazar por la IP local del computador (por ejemplo `http://192.168.1.50:8080/`).

---

## Pruebas Unitarias y Cobertura

El proyecto cuenta con **87 pruebas unitarias** ejecutadas con JUnit4, MockK y `kotlinx-coroutines-test`, alcanzando un **80% de cobertura total** medida con JaCoCo:

- `LoginViewModelTest`
- `RegistroViewModelTest`
- `UsuariosViewModelTest`
- `MainViewModelTest`
- `ProductoViewModelTest`
- `EstadoViewModelTest`
- `ProductoExternoViewModelTest`
- `PerfilViewModelTest`
- `AuthRepositoryTest`
- `OperacionInventarioTest` (polimorfismo)
- `FotoPerfilStoreTest` y `SesionKaijuTest`

Para ejecutar las pruebas y generar el reporte de cobertura:

```bash
./gradlew jacocoTestReport --rerun-tasks
```

El reporte HTML se genera en `app/build/reports/jacoco/jacocoTestReport/html/index.html`.

---

## APK Firmado y Keystore (`.jks`)

La configuración de firma de producción (`signingConfigs`) se encuentra definida en `app/build.gradle.kts`.

- **Archivo Keystore (`.jks`)**: `keystore/kaiju_release.jks`
- **APK Firmado (`release`)**: `app/release/app-release.apk`

---

## Ejecución

1. Clonar el repositorio.
2. Abrir el proyecto en Android Studio y sincronizar Gradle.
3. Iniciar el backend Spring Boot (`mvn spring-boot:run`).
4. Ejecutar la aplicación en el emulador o dispositivo físico (o instalar `app/release/app-release.apk`).
5. Registrar el primer usuario (rol `ADMIN`) e iniciar sesión.
