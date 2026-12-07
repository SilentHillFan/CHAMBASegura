# CHAMBASegura

> **Trabajando local, con visión global.**
> Plataforma móvil nativa que conecta a clientes con oficios verificados de Los Mochis, Sinaloa.

**Proyecto Integrador — Desarrollo de Aplicaciones Nativas**
Universidad Autónoma de Sinaloa · Ing. en Software · Grupo 4-01

| | |
|---|---|
| Equipo | Equipo papu |
| Integrantes | Ayala Zavala Humberto · Cruz Galaviz Luis Ángel · Gutiérrez Valdez José Guadalupe · Muñoz Carlon María Leticia · Verdugo Sevilla Ángel Uriel |
| Paquete | `com.example.chambasegura` |
| Versión | 1.0 (`versionCode` 1) |
| SDK | `minSdk` 24 · `targetSdk` 37 · `compileSdk` 37 |

---

## 1. Problema y solución

Muchos albañiles, electricistas, plomeros y demás trabajadores no tienen cómo
anunciarse, y la gente no sabe a quién contratar para un trabajo confiable.
**CHAMBASegura** resuelve eso con un catálogo local de profesionales verificados,
búsqueda por oficio o colonia, solicitud de servicio con fecha y hora, y un
circuito de calificación que alimenta el promedio que ve el siguiente cliente.

> **Alcance:** la versión 1.0 funciona **100% en el dispositivo** (sin backend).
> El catálogo se siembra en Room la primera vez que se abre la app. Toda la capa
> de datos está tras interfaces, de modo que sustituir Room por una API remota
> solo exige cambiar las clases de `data/repository` — los ViewModels no se tocan.

---

## 2. Arquitectura

Patrón **MVVM sobre arquitectura por capas**, con inyección de dependencias
mediante **Hilt**. La dependencia apunta siempre hacia adentro: la UI conoce a
los ViewModels, los ViewModels a las interfaces de dominio, y el dominio no
conoce a nadie.

```
┌──────────────────────────────────────────────────────────────┐
│  ui/            Compose + Material3                         │
│                 pantallas · componentes · tema de marca      │
│                        ▼  StateFlow (collectAsState)        │
│  viewmodels/    estados inmutables · validación · efectos    │
│                        ▼  interfaces                        │
│  domain/        modelos puros · repositorios (contratos)     │
│                        ▼  implementaciones                  │
│  data/          Room (entities · DAOs · seed) · mappers      │
│                 Hilt (DatabaseModule · RepositoryModule)    │
│  background/    WorkManager (CoroutineWorker + notificaciones)│
└──────────────────────────────────────────────────────────────┘
```

### Por qué cada pieza

| Decisión | Justificación |
|---|---|
| **Interfaces en `domain/repository`** | Los ViewModels no saben si los datos vienen de Room, de una API o de un doble en memoria. Es el desacoplamiento de capas que exige la rúbrica. |
| **Hilt (`@HiltAndroidApp`, `@HiltViewModel`, `@HiltWorker`)** | Un solo grafo de dependencias para ViewModels, repositorios **y workers**. Nada de `getInstance()` repartidos por el código. |
| **`StateFlow` + `collectAsStateWithLifecycle`** | Un único origen de verdad por pantalla; la UI solo observa y nunca muta estado. Se cancela la suscripción al salir de la pantalla. |
| **Flujos de Room (`Flow<T>`)** | Cada cambio en la tabla emite una lista nueva: el listado y el perfil se actualizan solos, sin método `recargar()`. |
| **Estado de UI inmutable (`data class`)** | `EstadoLogin`, `EstadoHome`, `EstadoFormulario`, etc. Las propiedades derivadas (`puedeEnviar`, `valido`, `progreso`) se calculan, no se guardan, así nunca se desfasan. |
| **Mappers `entidad → modelo`** | La forma de Room existe en un solo archivo; cambiar el esquema no rompe la UI. |
| **Color dinámico desactivado** | La app conserva su identidad de marca en cualquier dispositivo (relevante para tienda y demo). |

### Estructura

```
app/src/main/java/com/example/chambasegura/
├── ChambaApp.kt                 # @HiltAndroidApp + Configuration.Provider
├── MainActivity.kt              # @AndroidEntryPoint, monta el NavHost
├── di/                          # DatabaseModule · RepositoryModule · WorkModule · SesionManager
├── domain/
│   ├── model/                   # Trabajador · Usuario · Solicitud · Resena · Categoria
│   └── repository/              # contratos de acceso a datos
├── data/
│   ├── local/                   # ChambaDatabase · entities · DAOs · SeedData · Seguridad
│   └── repository/              # implementaciones + mappers + ValidacionCuenta
├── background/                  # GestorTrabajos · workers · NotificacionHelper
└── ui/
    ├── Navegacion.kt            # grafo con argumentos tipados
    ├── auth/                    # login + registro en 3 pasos
    ├── home/  perfil/  solicitud/  calificacion/  solicitudes/
    ├── componentes/             # Estrellas · Avatar · chips reutilizables
    └── theme/                   # paleta de marca CHAMBASegura
```

---

## 3. Decisiones de diseño de interfaz

Se partió del análisis **Actividad 6.1 — Análisis de requerimientos de UI** y se
tradujo cada wireframe a Material 3 en Compose:

| Wireframe (6.1) | Implementación |
|---|---|
| Logo circular arriba al centro | `Box` con `Brush.linearGradient` y `clip(CircleShape)` — evita un drawable aparte y escala en cualquier densidad, igual que el `ShapeableImageView` justificado |
| Campo con contraseña y botón de ojo | `OutlinedTextField` con `PasswordVisualTransformation` y `IconButton` que alterna la visibilidad |
| Tres botones de distinto peso | `Button` (principal) · `OutlinedButton` (secundaria) · `TextButton` (terciaria) |
| Registro con INE y selfie | **Photo Picker** (`PickVisualMedia`) en vez de CameraX: sin permiso de cámara ni de almacenamiento, acceso solo al archivo elegido |
| Indicador de paso | `LinearProgressIndicator` cuyo avance se deriva de `paso / 3f` |
| Lista «12 profesionales cerca de ti» | `LazyColumn` + `Card`, con `FlowChip` de categorías y `Switch` de disponibilidad |
| Estrellas de calificación | Componente único `Estrellas()` reutilizado en perfil, solicitud y calificación |
| Comprobante PDF | `PdfDocument` de la plataforma → `MediaStore.Downloads` (API 29+, sin permisos) |

**Accesibilidad y robustez de UI**

- Todos los iconos informativos llevan `contentDescription`.
- El botón principal solo se habilita cuando el formulario es válido.
- Los mensajes de error van en español neutro y junto al campo que los provoca.
- `testTag` compartidos entre pantalla y prueba, para que un cambio de texto no rompa la suite.

---

## 4. Persistencia (Room)

**4 entidades, 1 versión, esquema exportado** a
[`app/schemas/.../1.json`](app/schemas/com.example.chambasegura.data.local.ChambaDatabase/1.json)
para versionar el modelo junto al código y poder diseñar migraciones.

| Tabla | Índice / restricción | Por qué |
|---|---|---|
| `trabajadores` | — | `calificacion` y `totalResenas` quedan **denormalizados** para ordenar el listado sin `JOIN` en cada consulta |
| `usuarios` | `correo` **único** | El registro es idempotente y el login consulta por índice, no por barrido |
| `solicitudes` | `FK → trabajadores (CASCADE)` + índice en `clienteId` | Evita solicitudes huérfanas; el `JOIN` para la notificación nunca es obligatorio porque el oficio se copia en la fila |
| `resenas` | `FK → trabajadores (CASCADE)` | El promedio se recalcula en SQL (`AVG`/`COUNT`) al insertar, así el listado nunca muestra un valor desfasado |

**Semilla:** `SeedCallback` se ejecuta solo en `onCreate`, es decir **una sola
vez**, la primera vez que Room crea el archivo `.db`. La inserción es síncrona
dentro del propio callback para que la primera consulta posterior ya vea el
catálogo completo, sin condiciones de carrera.

**Seguridad de credenciales:** la contraseña se guarda como **SHA-256 con sal**,
nunca en claro (`data/local/Seguridad.kt`), verificado por pruebas.

---

## 5. Flujos reactivos

```
HomeViewModel
  texto ─┐
  categoría ─┼─ combine ─► flatMapLatest ─► TrabajadorRepository.buscar() ─► Flow<List<Trabajador>>
  disponibles ─┘                                    │
                                                    ▼  stateIn(WhileSubscribed)
                                             EstadoHome ─collectAsState─► LazyColumn
```

- Cada cambio de filtro **cancela la consulta anterior** y emite la nueva.
- No hay `refresh()`, ni `onResume`, ni carga manual: Room notifica y la UI pinta.
- `PerfilViewModel` expone `trabajador` y `resenas` como flujos independientes; si se califica desde otra pantalla, la ficha se actualiza sola.
- `SesionManager` es un `StateFlow<Usuario?>` de alcance `Singleton`: sobrevive a rotación y navegación.

---

## 6. Tareas en segundo plano (WorkManager)

| Trabajo | Tipo | Restricciones | Resultado |
|---|---|---|---|
| `NuevaSolicitudWorker` | `OneTimeWorkRequest` único con nombre estable | ninguna | `Result.success()` si el aviso se emitió (o si el usuario no concedió el permiso, que no es un error); `Result.failure()` si la entrada está incompleta o falló irrecuperablemente |
| `RefrescoDisponibilidadWorker` | `PeriodicWorkRequest` cada 6 h | **`NetworkType.CONNECTED`** y **`setRequiresBatteryNotLow(true)`** | `Result.success()` / `Result.failure()` |

- Ambos son `CoroutineWorker` con **`@HiltWorker` + `@AssistedInject`**: reciben los repositorios del grafo de Hilt en lugar de construirlos a mano.
- Para eso, `ChambaApp` implementa `Configuration.Provider` con `HiltWorkerFactory` y el inicializador por defecto de AndroidX Startup se retira en el `AndroidManifest`.
- `GestorTrabajos` es la **única** puerta de entrada a `WorkManager` desde la app: todo el encolado (y sus políticas `KEEP`) vive en un archivo.
- El encolado ocurre en `SolicitudRepositoryImpl` después del `INSERT`, no en la UI: el aviso se dispara aunque la pantalla se cierre de inmediato.

---

## 7. Suite de pruebas — 40 pruebas, 0 fallos

| Suite | Tipo | Cubre |
|---|---|---|
| `ValidacionCuentaTest` (8) | Unitaria JVM | reglas de registro, formato de correo, mínimos |
| `SeguridadTest` (5) | Unitaria JVM | hash estable, sin texto plano, hex de 64 |
| `EstadosUiTest` (8) | Unitaria JVM | habilitación de botones, progreso de pasos, validez de formularios, títulos y filtros |
| `MapeoTrabajadorTest` (5) | Unitaria JVM | mapper entidad→dominio, columnas de colonias, categoría desconocida |
| `PersistenciaTest` (10) | Instrumentada (Moto g7 plus) | seed, orden por calificación, búsqueda combinada texto+categoría+disponibilidad, recálculo de promedio, correo único, verificación, restricción de clave foranea |
| `LoginScreenTest` (4) | Instrumentada Compose (Moto g7 plus) | habilitación del botón, mensaje de error, contenido del wireframe, toggle de contraseña |

### Cómo ejecutarlas

```bash
# Unitarias (JVM, sin dispositivo)
gradlew testDebugUnitTest

# Instrumentadas (requiere dispositivo o emulador conectado)
gradlew connectedDebugAndroidTest
```

> **Nota de la suite instrumentada:** `LoginScreenTest` usa
> `createAndroidComposeRule<MainActivity>` y no `createComposeRule`, porque la
> actividad debe estar anotada con `@AndroidEntryPoint` para que Hilt pueda
> inyectar el ViewModel. Además, el dispositivo debe estar **despierto** con la
> pantalla encendida: si está en reposo, la actividad pasa a `STOPPED` y Compose
> no encuentra jerarquía.

---

## 8. Publicación: firma y variables de entorno seguras

### Keystore

```bash
keytool -genkeypair -v -keystore keystore/chambasegura-release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias chambasegura \
  -dname "CN=CHAMBASegura, OU=Equipo papu, O=Universidad Autonoma de Sinaloa, L=Los Mochis, ST=Sinaloa, C=MX"
```

### Credenciales fuera de Git

Las contraseñas **no están en el repositorio**. Viven en `local.properties`,
que está en el `.gitignore`:

```properties
RELEASE_STORE_FILE=keystore/chambasegura-release.jks
RELEASE_KEYSTORE_PASSWORD=******
RELEASE_KEY_ALIAS=chambasegura
RELEASE_KEY_PASSWORD=******
```

`app/build.gradle.kts` las lee desde ahí. Si faltan, el build cae a la firma de
debug para no romperse en una máquina ajena; en esta máquina sí están, así que
el `release` se firma con la clave del equipo.

### Build de producción

```bash
gradlew assembleRelease
# → app/build/outputs/apk/release/app-release.apk
```

### Artefacto firmado

| Dato | Valor |
|---|---|
| APK | [`dist/CHAMBASegura-v1.0-release.apk`](dist/CHAMBASegura-v1.0-release.apk) |
| Tamaño | 12.73 MB |
| **SHA-256 del APK** | `7e195bc05e4c7ec1e644c7d3f2aa88c563c147acfe7be48b3e2cb87b365bf3fd` |
| Certificado | `CN=CHAMBASegura, OU=Equipo papu, O=Universidad Autonoma de Sinaloa, L=Los Mochis, ST=Sinaloa, C=MX` |
| SHA-256 del certificado | `433075823f7846a3541fc1140a8bde0eceba1f851277d8ec157670102444fc15` |
| Vigencia | 06/12/2026 → 23/04/2054 (10 000 días) |

Verificación:

```bash
apksigner verify --print-certs dist/CHAMBASegura-v1.0-release.apk
certutil -hashfile dist/CHAMBASegura-v1.0-release.apk SHA256
```

---

## 9. Compilar y ejecutar

```bash
git clone https://github.com/SilentHillFan/CHAMBASegura.git
cd CHAMBASegura

# 1. Credenciales locales (ver sección 8) — opcional para debug
#    Crear local.properties con sdk.dir=... y, si se quiere release, las claves.

# 2. APK de depuración
gradlew assembleDebug

# 3. Instalar en el dispositivo
gradlew installDebug
```

**Requisitos:** JDK 17+ (probado con Temurin 25), Android SDK 37, Gradle 9.5.

**Stack:** AGP 9.3.3 · Kotlin 2.2.10 · Compose BOM 2026.02.01 · Material 3 ·
Navigation Compose 2.9.5 · Hilt 2.61 · Room 2.8.5 · WorkManager 2.12.0 · KSP 2.2.10-2.0.2

---

## 10. Flujo de la aplicación

```
Login ──┬── «Crear cuenta nueva» ─► Registro 3 pasos ──► Login
        │        ① datos de cuenta
        │        ② INE frente/reverso + selfie  (Photo Picker)
        │        ③ resumen y confirmación
        │
        └── éxito ─► Inicio ─► Perfil del trabajador ─► Trámite ─► Calificación ─► Inicio
                          │                              │              │
                          └── Mis solicitudes ◄──────────┘              └── comprobante PDF
```

---

## 11. Limitaciones y trabajo futuro

- **Sin backend.** Las cuentas y el catálogo son locales. La integración con una
  API real se hace implementando de nuevo los cuatro contratos de
  `domain/repository` y registrándolos en `RepositoryModule`.
- **Las fotos del portafolio son representativas** (degradado + icono de oficio):
  la app no descarga imágenes remotas.
- **«Recuperar contraseña»** es un marcador de posición, fuera del alcance del MVP.
- **Sin sincronización multi-dispositivo** ni notificaciones push (WorkManager
  cubre el aviso local).

---

## Licencia

Proyecto académico — Universidad Autónoma de Sinaloa, 2026.
