# Notar-IA

Aplicación móvil Android que guía al usuario durante la creación de trámites notariales: registro e inicio de sesión, asistente de trámite, carga de documentos, verificación facial, selección de notarías, seguimiento de trámites y chatbot de consultas.

El backend es **Xano** (Base de Datos + API REST) y la app consume sus endpoints mediante **Retrofit** con autenticación **JWT**.

- Repositorio: https://github.com/Ncatalanv/Notar-IA.git
- Paquete Android: `com.duoc.notar_ia`
- Versión: `1.0` (`versionCode = 1`)

---

## Tecnologías utilizadas

| Capa | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Navegación | Navigation Compose (`NavHost`) |
| Arquitectura | MVVM (ViewModel + Repository + DTOs) |
| Red | Retrofit 2.9.0 + Gson + OkHttp 4.12.0 + Logging Interceptor |
| Asincronía | Kotlin Coroutines (`kotlinx-coroutines-android:1.7.3`) |
| Persistencia local | SharedPreferences (sesión/JWT) y Room (estructura local heredada) |
| Backend | Xano (PostgreSQL + API REST) |
| Build | Android Gradle Plugin + Kotlin DSL (`build.gradle.kts`) |
| Inyección manual de dependencias | `NotariaApplication` (.Application singleton) |

SDK configurado en `app/build.gradle.kts`: `minSdk = 24`, `targetSdk = 37`, `compileSdk = 37`.

---

## Requisitos previos

- Android Studio (con SDK de Android instalado).
- JDK 11 (configurado en `compileOptions`).
- Dispositivo o emulador Android con API 24 o superior.
- Acceso a la instancia de Xano (los endpoints deben estar **publicados/Live**, no en Draft).

---

## Ejecución del proyecto

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/Ncatalanv/Notar-IA.git
   cd Notar-IA
   ```
2. Abrir la carpeta en Android Studio y esperar la sincronización de Gradle.
3. Ejecutar en un emulador o dispositivo físico (botón **Run**).
4. En la primera pantalla, registrar un usuario con **Registro** o iniciar sesión con **Login**.

Comandos útiles:

```bash
.\gradlew.bat compileDebugKotlin --no-daemon   # compilar Kotlin
.\gradlew.bat assembleDebug --no-daemon        # generar APK de debug
.\gradlew.bat assembleRelease --no-daemon      # generar APK de release (requiere firma configurada)
```

> La APK de **release firmada** se genera desde Android Studio: **Build → Generate Signed Bundle / APK → APK → release**, usando un keystore propio. El archivo `.jks` y su contraseña **no se suben al repositorio**.

---

## Arquitectura y estructura del código

```
app/src/main/
├── AndroidManifest.xml                     # Permisos y actividad principal
├── java/com/duoc/notar_ia/
│   ├── MainActivity.kt                     # Actividad única (Jetpack Compose)
│   ├── NotariaApplication.kt               # Inicializa Retrofit, SessionManager y Repository
│   ├── remote/
│   │   ├── ApiService.kt                   # 27 endpoints de Xano (Retrofit)
│   │   ├── RetrofitInstance.kt             # BASE_URL, OkHttp, interceptor y logging
│   │   ├── interceptor/AuthInterceptor.kt # Agrega "Authorization: Bearer <JWT>"
│   │   ├── dto/                            # Modelos de respuesta (UsuarioDto, TramiteDto, ...)
│   │   ├── dto/requests/                   # DTOs de petición (SignupRequest, ...)
│   │   └── dto/responses/                  # LoginResponse, SignupResponse
│   ├── repository/
│   │   ├── UsuarioRepository.kt            # Registro, login y usuario actual contra Xano
│   │   ├── NotariaRepository.kt            # Listado y detalle de notarías
│   │   ├── TramiteRepository.kt            # Trámites + firma, antecedentes, pago y verificación
│   │   ├── ChatbotRepository.kt            # Historial y envío de mensajes
│   │   └── ApiCall.kt                      # Wrapper de llamadas a la API
│   ├── utils/
│   │   ├── SessionManager.kt               # JWT + datos de sesión (SharedPreferences)
│   │   ├── CatalogoTramites.kt             # Catálogo local de trámites y precios
│   │   ├── Formato.kt                      # Formato de precios (CLP)
│   │   └── HashUtil.kt                     # Utilidad de hash local (estructura heredada)
│   ├── model/                              # Entidades/DAO Room y estados de UI
│   ├── viewmodel/                          # Login, Registro, Notarías, Trámites, Flujo, Chatbot y Perfil
│   └── ui/
│       ├── common/                         # UiState, mensajes de error y estados de pantalla
│       ├── navigation/AppNavigation.kt     # Rutas y grafo de navegación
│       ├── screens/                        # Pantallas Compose
│       └── theme/                          # Colores, tipografía y tema (dorado/oscuro)
└── res/
    ├── drawable/logo_notar_ia.png          # Logotipo de la app
    └── mipmap/                             # Íconos de launcher (@mipmap/ic_launcher)
```

### Flujo de autenticación

1. `LoginScreen` / `RegistroScreen` → `LoginViewModel` / `RegistroViewModel` → `UsuarioRepository`.
2. `UsuarioRepository` llama a `POST /signup` o `POST /login` en Xano.
3. Si el login es exitoso, se guarda el **JWT** y los datos del usuario en `SharedPreferences` mediante `SessionManager.saveSession(...)`.
4. `AuthInterceptor` agrega automáticamente el header `Authorization: Bearer <token>` a todas las peticiones.
5. `AppNavigation` decide el destino inicial: `HOME` si hay token, `LOGIN` si no.
6. El cierre de sesión limpia la sesión con `SessionManager.clearSession()`.

**Configuración de la API** (`remote/RetrofitInstance.kt`):

```kotlin
private const val BASE_URL = "https://x8ki-letl-twmt.n7.xano.io/api:GePo2t_E/"
```

- La `BASE_URL` **debe terminar con `/`** (requerimiento de Retrofit).
- Las rutas declaradas en `ApiService.kt` son URLs absolutas y **no deben terminar con `/`**; si el endpoint se llama con barra final, Xano responde `404 ERROR_CODE_NOT_FOUND`.
- `signup` y `login` son públicos; el resto de endpoints requieren el JWT.

---

## Endpoints consumidos (Xano)

Base: `https://x8ki-letl-twmt.n7.xano.io/api:GePo2t_E`

| # | Método | Endpoint | Descripción |
|---|---|---|---|
| 1 | POST | `/signup` | Registrar usuario |
| 2 | POST | `/login` | Iniciar sesión y obtener JWT |
| 3 | GET | `/me` | Obtener usuario autenticado |
| 4 | GET | `/listar_tramites` | Listar trámites |
| 5 | POST | `/crear_tramite` | Crear trámite |
| 6 | GET | `/obtener_tramite/{id}` | Obtener trámite por ID |
| 7 | PATCH | `/actualizar_tramite/{id}` | Actualizar trámite |
| 8 | DELETE | `/eliminar_tramite/{id}` | Eliminar trámite |
| 9 | GET | `/listar_documentos` | Listar documentos de un trámite |
| 10 | POST | `/subir_documento` | Subir documento |
| 11 | DELETE | `/eliminar_documento/{id}` | Eliminar documento |
| 12 | GET | `/obtener_firma/{tramite_id}` | Obtener firma de un trámite |
| 13 | POST | `/crear_firma` | Crear firma |
| 14 | PATCH | `/actualizar_firma/{tramite_id}` | Actualizar firma |
| 15 | GET | `/obtener_antecedentes/{tramite_id}` | Obtener antecedentes legales |
| 16 | POST | `/crear_antecedentes` | Crear antecedentes legales |
| 17 | PATCH | `/actualizar_antecedentes/{tramite_id}` | Actualizar antecedentes |
| 18 | GET | `/obtener_pago/{tramite_id}` | Obtener pago |
| 19 | POST | `/crear_pago` | Crear pago |
| 20 | PATCH | `/actualizar_pago/{tramite_id}` | Actualizar pago |
| 21 | GET | `/obtener_verificacion/{tramite_id}` | Obtener verificación de identidad |
| 22 | POST | `/crear_verificacion` | Crear verificación |
| 23 | PATCH | `/actualizar_verificacion/{tramite_id}` | Actualizar verificación |
| 24 | GET | `/listar_notarias` | Listar notarías disponibles |
| 25 | GET | `/obtener_notaria/{id}` | Obtener notaría por ID |
| 26 | GET | `/listar_mensajes` | Listar mensajes del chatbot |
| 27 | POST | `/enviar_mensaje` | Enviar mensaje al chatbot |

> `ApiService` define **27 endpoints**, de los cuales la app consume **22**. Los 5 restantes son actualizaciones y eliminaciones que el MVP no utiliza: `actualizar_firma`, `actualizar_antecedentes`, `actualizar_pago`, `actualizar_verificacion` y `eliminar_documento`. La app usa **GET**, **POST**, **PATCH** y **DELETE**.

---

## Pantallas y navegación

Las rutas están definidas en `ui/navigation/AppNavigation.kt` (`object Routes`):

| Ruta | Pantalla | Funcionalidad |
|---|---|---|
| `login` | `LoginScreen` | Inicio de sesión |
| `registro` | `RegistroScreen` | Crear cuenta |
| `home` | `HomeScreen` | Menú principal + bottom navigation |
| `perfil` | `PerfilScreen` | Datos del usuario y cerrar sesión |
| `crear_tramite` | `CrearTramiteAsistenteScreen` | Asistente para quien no sabe qué trámite necesita |
| `tipo_firma` | `TipoFirmaMetodoScreen` | Tipo de firma y método (`POST /crear_firma`) |
| `cargar_documento` | `CargarDocumentoScreen` | Documento del trámite (`POST /subir_documento`) |
| `firmar_documento` | `FirmarDocumentoScreen` | Firma de demostración sobre el documento (local, sin Xano) |
| `antecedentes_legales` | `AntecedentesLegalesScreen` | Antecedentes legales (`POST /crear_antecedentes`) |
| `pago_identidad` | `PagoIdentidadScreen` | Verificación, pago y cierre (`POST /crear_verificacion`, `POST /crear_pago`, `PATCH /actualizar_tramite/{id}`) |
| `face_capture` | `FaceCaptureScreen` | Captura de rostro con cámara |
| `notarias_disponibles` | `NotariasDisponiblesScreen` | Catálogo real con ubicación y estado Abierto/Cerrado (`GET /listar_notarias`) |
| `detalle_notaria/{id}` | `DetalleNotariaScreen` | Detalle con ubicación, horario y estado de atención (`GET /obtener_notaria/{id}`) |
| `mis_tramites` | `MisTramitesScreen` | Trámites del usuario, filtros, cancelación y eliminación (`GET /listar_tramites`, `PATCH /actualizar_tramite/{id}`, `DELETE /eliminar_tramite/{id}`) |
| `detalle_tramite/{id}` | `DetalleTramiteScreen` | Detalle completo: trámite, documentos, firma, antecedentes, pago y verificación |
| `chatbot` | `ChatbotConversacionScreen` | Historial y envío de mensajes (`GET /listar_mensajes`, `POST /enviar_mensaje`) |

### Pantallas conectadas a Xano (Fase 1)

| Pantalla | Endpoint | Estado |
|---|---|---|
| Login / Registro | `POST /login`, `POST /signup` | Sí |
| Perfil | `GET /me` | Sí |
| Notarías disponibles | `GET /listar_notarias` | Sí |
| Detalle notaría | `GET /obtener_notaria/{id}` | Sí |
| Mis trámites | `GET /listar_tramites` + `PATCH /actualizar_tramite/{id}` + `DELETE /eliminar_tramite/{id}` | Sí |
| Detalle trámite | `GET /obtener_tramite/{id}`, `GET /listar_documentos`, `GET /obtener_firma/{tramite_id}`, `GET /obtener_antecedentes/{tramite_id}`, `GET /obtener_pago/{tramite_id}`, `GET /obtener_verificacion/{tramite_id}` | Sí |
| Chatbot | `GET /listar_mensajes` + `POST /enviar_mensaje` | Sí |

Todas las pantallas anteriores manejan estados de **carga**, **error con reintento**, **lista vacía** y **datos reales**.

### Flujo de creación de trámites (Fase 2)

El catálogo del inicio permite elegir un trámite y comenzar directamente el flujo. El asistente queda como camino alternativo para quien no sabe qué trámite necesita.

1. Al elegir un trámite se crea en Xano con estado **Pendiente** (`POST /crear_tramite`).
2. Se guarda el tipo de firma y el método (`POST /crear_firma`).
3. Se guarda el documento (`POST /subir_documento`).
4. El cliente dibuja su firma sobre el documento en la pantalla **Firmar documento**. La firma es obligatoria para continuar y se guarda solo en el dispositivo (no se envía a Xano).
5. Se guardan los antecedentes legales (`POST /crear_antecedentes`).
6. Al confirmar el pago se registra la verificación de identidad sin foto (`POST /crear_verificacion`), se crea el pago (`POST /crear_pago`) y el trámite pasa a **En Revisión** (`PATCH /actualizar_tramite/{id}`).
7. La app navega al detalle del trámite recién creado (`GET /obtener_tramite/{id}`).

> **Documento simulado:** por ahora Xano recibe el nombre del archivo y una URL simulada (`https://simulado.notar-ia.local/documentos/...`). La subida real del archivo queda pendiente.

> **Verificación sin foto:** se envía `verificado = true` y `foto_url = null`; no se almacena evidencia visual.

> La notaría se muestra solo como información; el trámite no se asocia a una notaría en Xano.

### Firma de demostración (local)

La pantalla `FirmarDocumentoScreen` permite que el cliente dibuje su firma sobre el documento cargado:

- **Vista previa:** las imágenes se muestran tal cual y los PDF se renderizan con `PdfRenderer` (primera página, sin librerías externas). Si el formato no es compatible, se muestra un recuadro con el nombre del documento.
- **Firma:** zona de dibujo con el dedo (`Canvas` + `detectDragGestures`), con botones **Limpiar** y **Firmar documento**.
- **Obligatoria:** no se puede continuar sin dibujar la firma; no existe la opción “firmar después”.
- **Almacenamiento local:** se guardan dos PNG en el almacenamiento interno de la app, asociados al ID del trámite:
  - `firmas/tramite_{id}_firma.png`: firma sola, usada como miniatura en **Mis trámites**.
  - `firmas/tramite_{id}_firmado.png`: documento con la firma superpuesta, mostrado en el detalle.
- **Sin cambios en Xano:** la tabla `firma` sigue guardando solo `tipo_firma` y `metodo`. La imagen no se sube al servidor.

> **Aviso visible en la app:** *“Firma de demostración, sin validez legal. Se guarda solo en este dispositivo.”* No es una firma electrónica avanzada (Ley 19.799). Los archivos locales se pierden al reinstalar la app o cambiar de dispositivo.

### Detalle completo del trámite

`DetalleTramiteScreen` consulta el trámite (`GET /obtener_tramite/{id}`) y sus registros relacionados en paralelo:

| Sección | Endpoint |
|---|---|
| Documentos | `GET /listar_documentos?tramite_id={id}` |
| Firma | `GET /obtener_firma/{tramite_id}` |
| Antecedentes | `GET /obtener_antecedentes/{tramite_id}` |
| Pago | `GET /obtener_pago/{tramite_id}` |
| Verificación | `GET /obtener_verificacion/{tramite_id}` |

Si una etapa aún no tiene registro, el endpoint devuelve `null` o `404` y la sección muestra **Pendiente** sin afectar al resto del detalle. Las fechas en milisegundos se muestran como `dd/MM/yyyy HH:mm`.

### Cancelación y eliminación de trámites

Las acciones dependen del estado del trámite:

| Estado | Acción | Endpoint |
|---|---|---|
| `Pendiente` | **Eliminar** (definitivo) | `DELETE /eliminar_tramite/{id}` |
| `En Revisión` | **Cancelar** | `PATCH /actualizar_tramite/{id}` con `{"estado":"Cancelado"}` |
| `Cancelado` | Ninguna | — |

- **Eliminar** pide una confirmación explícita porque no se puede deshacer. Xano valida que el trámite esté en `Pendiente` y borra en una transacción sus registros de `documento`, `firma`, `antecedentes_legales`, `pago` y `verificacion_identidad` antes del trámite.
- **Cancelar** mantiene el historial: cambia el estado a `Cancelado` sin borrar registros. Xano acepta `Cancelado` como texto libre.
- La app no usa el trámite devuelto por el `PATCH` (la respuesta omite `created_at`) y en ambos casos recarga la lista desde `GET /listar_tramites`.
- El filtro por defecto es **Activos**, que oculta los cancelados. **Todos** y **Cancelado** permiten revisar el historial.
- Si Xano rechaza el borrado porque el trámite ya no está en `Pendiente`, la app muestra: *“Solo se pueden eliminar trámites en estado Pendiente.”*

### Estado de atención de notarías

- El campo `horario` de Xano debe tener un formato como `Lun-Vie 09:00 - 16:00`.
- El estado **Abierto/Cerrado** se calcula en la app con la zona horaria `America/Santiago`.
- Por ahora se asume lunes a viernes; sábado y domingo se muestran como **Cerrado**.
- El estado se actualiza cada minuto mientras la pantalla está visible.
- La ubicación se muestra en texto usando `direccion` y `comuna`.
- La app no solicita ubicación GPS: el modelo es 100% remoto y la notaría se muestra solo como información.

---

## Recursos nativos implementados

### 1. Cámara (`FaceCaptureScreen.kt`)
- Permiso: `android.permission.CAMERA` (solicitado en runtime).
- Uso: captura facial para la verificación de identidad del trámite.
- Manejo de permiso denegado y retorno del resultado a `PagoIdentidadScreen` mediante `SavedStateHandle`.

### 2. Selector de archivos (`CargarDocumentoScreen.kt`)
- Permisos en el manifest: `READ_EXTERNAL_STORAGE` (hasta API 32), `READ_MEDIA_IMAGES` y `READ_MEDIA_DOCUMENTS`.
- Uso: `rememberLauncherForActivityResult(ActivityResultContracts.GetContent())` con `launch("*/*")`.
- Obtiene el nombre real del archivo con `ContentResolver` + `OpenableColumns.DISPLAY_NAME`.
- La tarjeta y un botón permiten abrir el explorador del sistema; el campo manual sigue disponible como alternativa.

### 3. Firma en pantalla (`FirmarDocumentoScreen.kt`)
- Uso: `Canvas` de Compose con `detectDragGestures` para dibujar la firma con el dedo.
- Vista previa del documento con `PdfRenderer` (PDF, primera página) o `BitmapFactory` (imágenes).
- Guarda PNG en el almacenamiento interno; no requiere permisos adicionales.

### Permisos declarados en `AndroidManifest.xml`

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.READ_MEDIA_DOCUMENTS" />
```

> El selector usa el *Storage Access Framework*, por lo que no requiere permisos en tiempo de ejecución: el sistema entrega acceso temporal a la URI seleccionada.

---

## Ícono personalizado

- Logotipo: `app/src/main/res/drawable/logo_notar_ia.png`.
- El launcher usa `android:icon="@mipmap/ic_launcher"` y `android:roundIcon="@mipmap/ic_launcher_round"` (definidos en `res/mipmap-*`).
- Para regenerar los íconos: **app → New → Image Asset** y seleccionar `logo_notar_ia.png`.

---

## Pruebas

Las dependencias para pruebas ya están configuradas en `build.gradle.kts` (`junit`, `androidx.junit`, Espresso y Compose Test).

Se implementaron **7 pruebas unitarias** en `app/src/test/java/com/duoc/notar_ia/NotariaUnitTest.kt`:

1. `formularioRegistroValidoCuandoNoHayErrores()` — el formulario de registro es válido sin errores.
2. `formularioRegistroInvalidoCuandoHayError()` — el formulario de registro es inválido si hay errores.
3. `hashContrasenaEsConsistente()` — el hash de `HashUtil` es determinista con la misma sal.
4. `hashCambiaCuandoCambiaLaSal()` — sales distintas producen hashes distintos.
5. `hashNoContieneLaContrasenaOriginal()` — el hash no expone la contraseña en texto plano.
6. `formularioLoginValidoSinErrores()` — `LoginUiState.formularioValido` es `true` sin errores.
7. `formularioLoginInvalidoConError()` — `formularioValido` es `false` cuando hay error de correo.

Para ejecutarlas:

```bash
.\gradlew.bat testDebugUnitTest --no-daemon
```

---

## Generación del APK firmado (release)

1. **Build → Generate Signed Bundle / APK**.
2. Seleccionar **APK** y luego **Create new...** para generar un keystore (o usar uno existente).
3. Completar alias, contraseñas y validez (recomendado 25 años).
4. Seleccionar el build variant **release**.
5. El resultado se guarda en `app/release/app-release.apk`.
6. Guardar el `.jks` y sus contraseñas fuera del repositorio (sin versionar).

---

## Estado frente a la rúbrica

| Requisito | Estado | Detalle                               |
|---|--------|---------------------------------------|
| Consumo de APIs externas (mín. 7, ≥1 GET y ≥1 POST) | Sí     | 27 endpoints definidos; 22 conectados (GET, POST, PATCH y DELETE); Fase 1 + Fase 2 |
| Flujo de creación de trámites | Sí     | Trámite, firma, documento, antecedentes, verificación, pago y estado final |
| 2 recursos nativos (cámara, GPS, archivos o notificaciones) | Sí     | Cámara + selector de archivos         |
| Pruebas unitarias (al menos 2) | Sí     | 7 pruebas en `NotariaUnitTest.kt`     |
| Generación de APK firmado (release) | Parcial | Generado en otro equipo; falta verificarlo en este repositorio |
| Repositorio GIT actualizado | Sí     | Commit y push de la Fase 1            |
| Tablero Trello actualizado | Pendiente | Debe confirmarse en el tablero     |
| Documentación técnica en README | Sí     | Este documento                        |
| APK con ícono personalizado | Sí     | Ícono `ic_launcher` verificado en recursos |
