# AppCloro – Medición de cloro en línea

Aplicación móvil Android para consultar, registrar y dar seguimiento a los niveles de cloro libre del agua en las granjas de una empresa avícola y ganadera. Desarrollada para la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** (Duoc UC).

## Integrantes
- Javier Romero
- Catalina Campos

Planificación en Trello: https://trello.com/b/UGQyKR2W/appcloro-dsy1105-ep2

## Contexto
Los operarios, supervisores y jefaturas no tienen una herramienta móvil para ver desde terreno las mediciones, históricos y alertas de cloro. La app permite identificar rápido valores fuera de rango y registrar las acciones correctivas. Usa únicamente datos ficticios.

## Funcionalidades
- **Inicio de sesión por rol** (operario, supervisor, jefatura) con validación por campo.
- **Puntos de medición por granja**, con nivel de cloro y estado (normal, advertencia, crítico).
- **Gestión de puntos (CRUD)**: la jefatura crea, edita y borra puntos, guardados en el microservicio (MySQL).
- **Registro de mediciones** con validación de nivel y fecha, y vista previa del estado.
- **Historial** por punto con filtro de rango y resumen (promedio, mínimo, máximo).
- **Alertas** generadas automáticamente al detectar valores fuera de rango, con cierre solo si hay acción correctiva y una medición normal posterior.
- **Acciones correctivas** con descripción validada y foto (cámara o galería).
- **Panel de jefatura** con resumen por granja y barra animada.
- **Clima actual** (temperatura y humedad) desde la API externa Open-Meteo.
- **Notificación** cuando se registra una medición crítica.
- **Persistencia local** con Room: la app funciona sin conexión.
- **Sincronización con el microservicio**: baja mediciones nuevas y sube las pendientes.
- **Animaciones**: transiciones entre pantallas, `AnimatedVisibility`, `Crossfade` y barra de progreso.

### Rangos de cloro libre (ppm)
| Estado | Rango |
|---|---|
| Normal | 3,0 a 5,0 |
| Advertencia | 2,0 a 3,0 y 5,0 a 6,0 |
| Crítico | menor a 2,0 o mayor a 6,0 |

### Recursos nativos
- Cámara y galería (acciones correctivas).
- Notificaciones (alertas críticas).

## Arquitectura y tecnologías
- Kotlin, Jetpack Compose, Material 3, Navigation Compose.
- **MVVM**: pantallas (`ui/screen`), ViewModels (`ui/viewmodel`), validaciones desacopladas (`validacion`), datos (`data`: modelos, repositorios, Room y clientes de las APIs).
- Room (SQLite) para persistencia local, Retrofit para las APIs, Coil para imágenes.

### Microservicio (`api-cloro`)
API REST en **Spring Boot 4 (Java 21, Maven)** con **Spring Data JPA** y **MySQL** (XAMPP). Está organizada en capas:
- `model`: entidades `Punto`, `Medicion`, `Alerta` y `AccionCorrectiva`.
- `repository`: acceso a datos con `JpaRepository`.
- `service`: reglas de negocio y validaciones.
- `controller`: endpoints REST.
- `config`: `DatosIniciales` (carga 12 puntos) y `SimuladorSensores` (una medición por punto cada minuto).

| Recurso | Endpoints |
|---|---|
| `/api/puntos` | GET, GET `/{id}`, POST, PUT `/{id}`, DELETE `/{id}` |
| `/api/mediciones` | GET `?desde=`, GET `/ultimas`, GET `/punto/{id}`, GET `/{id}`, POST (lista), PUT, DELETE |
| `/api/alertas` | GET (`?abierta=`), GET `/{id}`, POST, PUT, PUT `/{id}/cerrar?por=`, DELETE |
| `/api/acciones` | GET (`?alertaId=`), GET `/{id}`, POST, PUT, DELETE |

### API externa
Open-Meteo (`https://api.open-meteo.com/v1/forecast`), consumida con Retrofit en `ClimaApi.kt`, `ClimaRepository` y `ClimaViewModel`.

## Cómo ejecutar

### Requisitos
- Android Studio, y un emulador o un celular Android 7.0+ (API 24).
- JDK 21 para el microservicio.
- XAMPP (MySQL/MariaDB).

### 1. Iniciar la base de datos
Abrir XAMPP y presionar **Start** en **MySQL**. La base `cloro_db` y sus tablas se crean solas al iniciar el microservicio (`createDatabaseIfNotExist=true` y `ddl-auto=update`). Usuario `root` sin contraseña (se cambia en `api-cloro/src/main/resources/application.properties`).

### 2. Levantar el microservicio
```
cd api-cloro
.\mvnw.cmd spring-boot:run      # Windows
./mvnw spring-boot:run          # Linux / macOS
```
O abrir `api-cloro` en IntelliJ y ejecutar `ApiCloroApplication`. El servidor queda en el **puerto 8098**. Comprobar: `http://localhost:8098/api/puntos`.

### 3. Configurar la dirección de la API en la app
Editar `URL_BASE` en `app/src/main/java/com/example/appcloro_grupojrcc/data/remote/ClienteApi.kt`:
- **Emulador:** `http://10.0.2.2:8098/` (valor actual)
- **Celular real:** `http://<IP de tu PC>:8098/` (ver con `ipconfig`). El celular y el PC deben estar en la misma red Wi-Fi y el firewall debe permitir el puerto 8098.

La app permite tráfico `http` (`usesCleartextTraffic`) solo porque es un prototipo académico. Usa `targetSdk 36` porque Android 17 exige un permiso extra de red local para conectarse a un servidor en la red local.

### 4. Ejecutar la app
Abrir la carpeta del proyecto en Android Studio, sincronizar Gradle y ejecutar `app`. Aceptar el permiso de notificaciones cuando lo pida.

## Pruebas unitarias
59 pruebas con **JUnit 4, MockK y kotlinx-coroutines-test** en `app/src/test/java/com/example/appcloro_grupojrcc/`. Cubren login y roles, validaciones de formularios, generación y cierre de alertas, sincronización, CRUD de puntos y clima.

- Ejecutar: clic derecho en `app/src/test/java` → *Run Tests with Coverage*, o `.\gradlew testDebugUnitTest`.
- Cobertura de líneas: **92%** en `ui/viewmodel` y **98%** en `data/repository`.

El microservicio tiene sus propias pruebas en `api-cloro/src/test` (`MedicionApiTests`), con una base H2 en memoria.

## APK firmado
`app/release/app-release.apk`, generado con *Build → Generate Signed APK* (variante release) y firmado con el keystore `app/keystore/appcloro.jks`. La configuración de firma está en `signingConfigs` de `app/build.gradle.kts`. La optimización de R8 está desactivada porque cerraba la app al ofuscar clases usadas por Room y Gson.

## Usuarios de prueba
Contraseña de todos: `1234`

| Correo | Rol | Granjas |
|---|---|---|
| operario1@cloro.cl | Operario | Norte |
| operario2@cloro.cl | Operario | Sur y Centro |
| supervisor1@cloro.cl | Supervisor | Norte y Sur |
| supervisor2@cloro.cl | Supervisor | Centro |
| jefatura@cloro.cl | Jefatura | Todas |

## Flujo de trabajo
Se trabajó con ramas `feature/...` y Pull Requests hacia `develop` y `main`. Planificación y reparto de tareas en Trello.
