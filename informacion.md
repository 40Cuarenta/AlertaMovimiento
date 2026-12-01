# Análisis Técnico y Arquitectónico del Proyecto: AlertaMovimiento

Este documento recopila de manera detallada y precisa la arquitectura, organización por capas, gestión de rutas y navegación, acceso al hardware, lógica de negocio, flujo reactivo, componentes de interfaz de usuario y pruebas implementadas en el proyecto **AlertaMovimiento**.

---

## 1. Información General y Stack Tecnológico

* **Nombre de la aplicación:** `AlertaMovimiento`
* **Paquete / `applicationId` / `namespace`:** `com.moviles.alertamovimiento`
* **Versión:** `1.0` (`versionCode = 1`)
* **Lenguaje:** Java 17 (`sourceCompatibility` y `targetCompatibility` en `JavaVersion.VERSION_17`)
* **SDK de Android:**
  * `minSdk`: `24` (Android 7.0)
  * `compileSdk`: `35`
  * `targetSdk`: `35`
* **Sistema de construcción:**
  * Gradle Wrapper `9.3.1` (`gradle/wrapper/gradle-wrapper.properties`)
  * Android Gradle Plugin `9.1.0` (`build.gradle`)
  * `android.useAndroidX=true`, `android.nonTransitiveRClass=true`, `android.builtInKotlin=false` (`gradle.properties`)
* **Dependencias declaradas (`app/build.gradle`):**
  * `androidx.appcompat:appcompat:1.7.0` — Compatibilidad de actividades y recursos.
  * `com.google.android.material:material:1.12.0` — Componentes Material 3 (`BottomNavigationView`, `MaterialButton`, `Snackbar`, `MaterialAlertDialogBuilder`).
  * `androidx.constraintlayout:constraintlayout:2.2.1` — Layout principal de `MainActivity`.
  * `androidx.fragment:fragment:1.8.6` — Gestión de fragmentos y `FragmentContainerView`.
  * `androidx.lifecycle:lifecycle-viewmodel:2.8.7` — `ViewModel` y `ViewModelProvider`.
  * `androidx.lifecycle:lifecycle-livedata:2.8.7` — Observación reactiva mediante `LiveData` / `MutableLiveData`.
  * `androidx.recyclerview:recyclerview:1.4.0` — Listado eficiente del historial de eventos (`RecyclerView`, `ListAdapter`, `DiffUtil`).
  * `junit:junit:4.13.2` (`testImplementation`) — Pruebas unitarias en JVM.
* **Configuración del Manifiesto (`app/src/main/AndroidManifest.xml`):**
  * Declaración de característica de hardware:
    ```xml
    <uses-feature
        android:name="android.hardware.sensor.accelerometer"
        android:required="false" />
    ```
    Al establecer `android:required="false"`, la aplicación puede instalarse en dispositivos sin acelerómetro físico y verifica la disponibilidad del sensor en tiempo de ejecución.
  * Clase `Application` personalizada: `.AlertaMovimientoApp`.
  * Punto de entrada (`MAIN` / `LAUNCHER`): `.presentation.main.MainActivity` (`android:exported="true"`).

---

## 2. Arquitectura y Patrones de Diseño Aplicados

El proyecto combina **Clean Architecture (Arquitectura Limpia)** para separar las responsabilidades por capas con **MVVM (Model-View-ViewModel)** en la capa de presentación, apoyándose en inyección de dependencias manual.

### 2.1. Clean Architecture (Separación en Capas)
El código fuente se divide en tres capas principales más un paquete de composición/inyección de dependencias:
1. **`domain` (Dominio):** Contiene las reglas de negocio, modelos puros, contratos de repositorio y casos de uso. **No tiene ninguna dependencia del SDK de Android** (`android.*` o `androidx.*`), lo que permite probarla directamente sobre la JVM.
2. **`data` (Datos):** Implementa los contratos definidos en `domain.repository` y encapsula el acceso a fuentes externas: el hardware del dispositivo (`SensorManager`) y el almacenamiento local (`SharedPreferences`).
3. **`presentation` (Presentación):** Contiene la interfaz de usuario (`Activity`, `Fragment`, `Adapter`, `Custom Views`), el `ViewModel` y su `Factory`. Se comunica exclusivamente con `domain` (a través de `MonitoreoViewModel` y constantes de `ConfiguracionUmbrales`), sin acceder directamente a `data`.
4. **`di` + `AlertaMovimientoApp` (Composition Root / Inyección Manual):** Centraliza la creación y provisión de dependencias sin recurrir a frameworks externos como Hilt o Dagger.

### 2.2. Patrón MVVM (Model-View-ViewModel)
* **Model:** Modelos inmutables del dominio (`LecturaAcelerometro`, `ResultadoEvaluacion`, `EventoMovimiento`, `NivelMovimiento`, `ConfiguracionUmbrales`).
* **View:** `MainActivity`, `InicioFragment`, `SensorFragment` y `EventosFragment`. Se suscriben de forma pasiva a los flujos `LiveData` expuestos por el `ViewModel` respetando el ciclo de vida (`this` en la Activity, `getViewLifecycleOwner()` en los Fragments).
* **ViewModel:** `MonitoreoViewModel` actúa como único estado compartido a nivel de `Activity` (`new ViewModelProvider(requireActivity()).get(MonitoreoViewModel.class)`), sobreviviendo a cambios de configuración y manteniendo sincronizadas las tres pestañas.

### 2.3. Otros Patrones y Principios Aplicados
* **Inversión de Dependencias (DIP - SOLID):** `domain.repository` define interfaces (`AcelerometroRepository`, `EventoRepository`) que son implementadas por `data.repository` (`AcelerometroRepositoryImpl`, `EventoRepositoryImpl`).
* **Patrón Repository + Data Source:** Los repositorios abstraen la procedencia de los datos y delegan el detalle técnico a `AndroidAcelerometroDataSource` y `SharedPrefsEventoDataSource`.
* **Patrón Use Case (Interactor):** Cada acción de negocio se encapsula en una clase dedicada con método `ejecutar(...)` (o métodos de consulta específicos en `VerificarSensorUseCase`).
* **Service Locator / Contenedor Manual + Factory Pattern:** `AppContainer` instancia las dependencias compartidas y actúa como fábrica de casos de uso; `MonitoreoViewModelFactory` implementa `ViewModelProvider.Factory` para inyectarlos en `MonitoreoViewModel`.
* **Inmutabilidad y Seguridad en Concurrencia:** Todos los modelos de dominio tienen campos `private final`; `EventoRepositoryImpl` retorna listas inmutables (`Collections.unmodifiableList`); y los métodos críticos de lectura/escritura y evaluación usan `synchronized` junto con `postValue(...)` cuando las lecturas llegan desde callbacks del sensor.
* **Patrón Adapter + `DiffUtil`:** `EventoAdapter` extiende `ListAdapter` con `DiffUtil.ItemCallback` para calcular diferencias de forma eficiente al actualizar el historial.

---

## 3. Organización Detallada en Capas y Paquetes

```text
com.moviles.alertamovimiento
├── AlertaMovimientoApp.java
├── di/
│   └── AppContainer.java
├── domain/
│   ├── model/
│   │   ├── ConfiguracionUmbrales.java
│   │   ├── EventoMovimiento.java
│   │   ├── LecturaAcelerometro.java
│   │   ├── NivelMovimiento.java
│   │   └── ResultadoEvaluacion.java
│   ├── repository/
│   │   ├── AcelerometroRepository.java
│   │   └── EventoRepository.java
│   └── usecase/
│       ├── EvaluarMovimientoUseCase.java
│       ├── LimpiarEventosUseCase.java
│       ├── ObtenerEventosUseCase.java
│       ├── RegistrarEventoUseCase.java
│       └── VerificarSensorUseCase.java
├── data/
│   ├── local/
│   │   └── SharedPrefsEventoDataSource.java
│   ├── repository/
│   │   ├── AcelerometroRepositoryImpl.java
│   │   └── EventoRepositoryImpl.java
│   └── sensor/
│       └── AndroidAcelerometroDataSource.java
└── presentation/
    ├── common/
    │   └── DotMatrixTextView.java
    ├── eventos/
    │   ├── EventoAdapter.java
    │   └── EventosFragment.java
    ├── inicio/
    │   ├── InicioFragment.java
    │   └── SageOrbView.java
    ├── main/
    │   ├── MainActivity.java
    │   ├── MonitoreoViewModel.java
    │   └── MonitoreoViewModelFactory.java
    └── sensor/
        ├── IntensidadChartView.java
        ├── RgbActivityOrbView.java
        └── SensorFragment.java
```

### 3.1. Raíz e Inyección de Dependencias (`AlertaMovimientoApp` y `di`)
* **`AlertaMovimientoApp` (`Application`):** Se ejecuta al iniciar el proceso de la app (`onCreate()`) y crea una única instancia de `AppContainer`, accesible mediante `getAppContainer()`.
* **`AppContainer`:**
  * Mantiene instancias únicas (*singleton* de aplicación) de `ConfiguracionUmbrales` (`porDefecto()`), `AcelerometroRepository` (`AcelerometroRepositoryImpl` con `AndroidAcelerometroDataSource`) y `EventoRepository` (`EventoRepositoryImpl` con `SharedPrefsEventoDataSource`).
  * Provee métodos fábrica para cada caso de uso: `crearVerificarSensorUseCase()`, `crearEvaluarMovimientoUseCase()`, `crearObtenerEventosUseCase()`, `crearRegistrarEventoUseCase()` y `crearLimpiarEventosUseCase()`.

### 3.2. Capa de Dominio (`domain`)

#### Modelos (`domain.model`)
* **`NivelMovimiento` (enum):** Define los tres estados de clasificación del movimiento:
  * `NORMAL("Movimiento normal", false)`
  * `MOVIMIENTO_FUERTE("Movimiento fuerte", true)`
  * `POSIBLE_CAIDA("Posible caída", true)`
  * Expone `getEtiqueta()` y `requiereRegistro()`.
* **`ConfiguracionUmbrales`:** Value object con validaciones en el constructor y constantes por defecto:
  * `GRAVEDAD_TERRESTRE = 9.80665f` m/s²
  * `UMBRAL_MOVIMIENTO_FUERTE_DEFAULT = 6.0f` m/s²
  * `UMBRAL_POSIBLE_CAIDA_DEFAULT = 14.0f` m/s²
  * `VENTANA_ENFRIAMIENTO_DEFAULT_MS = 1500L` ms
* **`LecturaAcelerometro`:** Encapsula una muestra cruda del sensor: ejes `x`, `y`, `z` (en m/s²) y `timestampMs`.
* **`ResultadoEvaluacion`:** Agrupa la `LecturaAcelerometro`, la `intensidad` neta calculada, el `NivelMovimiento` clasificado y un `EventoMovimiento` opcional (`debeRegistrarEvento()` retorna `eventoGenerado != null`).
* **`EventoMovimiento`:** Entidad persistible del historial con `id` (UUID), `fecha` (`dd/MM/yyyy`), `hora` (`HH:mm:ss`), `timestampMs`, ejes `x`, `y`, `z`, `intensidad` y `nivel`. Implementa `equals()` y `hashCode()` para la comparación en `DiffUtil`.

#### Contratos de Repositorio (`domain.repository`)
* **`AcelerometroRepository`:**
  * Interfaz interna `Listener { void onLectura(LecturaAcelerometro lectura); }`.
  * Métodos: `tieneAcelerometro()`, `obtenerNombreSensor()`, `iniciarMonitoreo(Listener listener)`, `detenerMonitoreo()`.
* **`EventoRepository`:**
  * Métodos: `obtenerEventos()`, `guardarEvento(EventoMovimiento evento)`, `limpiarEventos()`.

#### Casos de Uso (`domain.usecase`)
* **`VerificarSensorUseCase`:** Consulta disponibilidad (`tieneAcelerometro()`) y nombre del hardware (`obtenerNombreSensor()`).
* **`EvaluarMovimientoUseCase`:** Calcula la intensidad neta, clasifica según `ConfiguracionUmbrales` y aplica lógica de histéresis/enfriamiento para decidir si corresponde emitir un `EventoMovimiento`. Incluye `reiniciarEstado()`.
* **`RegistrarEventoUseCase`:** Valida que el evento no sea `null` ni tenga nivel `NORMAL` (si lo tiene, lanza `IllegalArgumentException`) antes de persistirlo en `EventoRepository`.
* **`ObtenerEventosUseCase`:** Recupera la lista de eventos almacenados desde `EventoRepository`.
* **`LimpiarEventosUseCase`:** Elimina todo el historial a través de `EventoRepository`.

### 3.3. Capa de Datos (`data`)

* **`AndroidAcelerometroDataSource` (`data.sensor`):**
  * Obtiene `SensorManager` del `ApplicationContext` y el sensor por defecto `Sensor.TYPE_ACCELEROMETER`.
  * Registra un `SensorEventListener` con frecuencia `SensorManager.SENSOR_DELAY_UI`.
  * Convierte cada `SensorEvent` (validando `event.values != null && event.values.length >= 3`) en `LecturaAcelerometro` con `System.currentTimeMillis()`.
  * Desregistra el listener en `detener()` (métodos `iniciar` y `detener` son `synchronized`).
* **`SharedPrefsEventoDataSource` (`data.local`):**
  * Persiste el historial localmente en `SharedPreferences` (`PREFS_NAME = "alerta_movimiento_prefs"`, `MODE_PRIVATE`) bajo la clave `KEY_EVENTOS = "eventos_json"`.
  * Serializa y deserializa la lista de `EventoMovimiento` manualmente usando `org.json.JSONArray` y `org.json.JSONObject` (sin dependencias externas como Gson).
  * Si ocurre `JSONException` o `IllegalArgumentException` al leer, devuelve una lista vacía de forma segura.
* **`AcelerometroRepositoryImpl` (`data.repository`):** Implementa `AcelerometroRepository` delegando en `AndroidAcelerometroDataSource`.
* **`EventoRepositoryImpl` (`data.repository`):** Implementa `EventoRepository` usando `SharedPrefsEventoDataSource` respaldado por una caché en memoria (`cacheEventos`).
  * Carga los datos al construirse.
  * Inserta los nuevos eventos en la posición `0` (`cacheEventos.add(0, evento)`) para mantener orden cronológico inverso (más recientes primero) y persiste inmediatamente.
  * Todos sus métodos son `synchronized` y `obtenerEventos()` devuelve una copia inmutable.

### 3.4. Capa de Presentación (`presentation`)

* **`MonitoreoViewModel` y `MonitoreoViewModelFactory` (`presentation.main`):**
  * Expone 6 `LiveData` públicos:
    1. `sensorDisponible` (`Boolean`)
    2. `nombreSensor` (`String`)
    3. `monitoreoActivo` (`Boolean`, inicializado en `false`)
    4. `lecturaActual` (`ResultadoEvaluacion`, inicializado con valores en `0`)
    5. `eventos` (`List<EventoMovimiento>`, inicializado desde `ObtenerEventosUseCase`)
    6. `mensajeUi` (`String`, para notificaciones efímeras con `consumirMensajeUi()`)
  * Operaciones públicas: `iniciarMonitoreo()`, `detenerMonitoreo()`, `limpiarEventos()`, `consumirMensajeUi()`.
  * En `onCleared()`, garantiza el desregistro del sensor llamando a `acelerometroRepository.detenerMonitoreo()`.
* **`MainActivity` (`presentation.main`):**
  * Contenedor único de la aplicación (`activity_main.xml`).
  * Administra la cabecera superior (logo, título dinámico `tv_header_title`, botón de acceso rápido al sensor `btn_header_status` cuyo icono cambia a verde `status_normal` cuando el monitoreo está activo), el `FragmentContainerView` y el `BottomNavigationView`.
  * Observa `mensajeUi` para mostrar alertas en `Snackbar` anclado sobre el `BottomNavigationView`.
* **`InicioFragment` (`presentation.inicio`):**
  * Pantalla de resumen (*Overview*). Muestra tarjetas métricas superiores (total de eventos, total de caídas y estado `ON`/`OFF` del monitor), el orbe `SageOrbView` con el estado del hardware y nombre del sensor, y un panel inferior con los umbrales configurados (`6.0` y `14` m/s²) y botones de acceso directo al detector.
* **`SensorFragment` (`presentation.sensor`):**
  * Pantalla de monitoreo en tiempo real. Muestra tarjetas para los ejes `X`, `Y`, `Z` (`m/s²`), aviso si falta hardware (`tv_sensor_aviso_hardware`), botones cápsula `Iniciar` y `Detener` (habilitados/deshabilitados con opacidad `1.0f` / `0.45f`), el orbe animado `RgbActivityOrbView`, badge de nivel actual (`En espera`, `Movimiento normal`, `Movimiento fuerte`, `Posible caída`) y la gráfica en tiempo real `IntensidadChartView`.
* **`EventosFragment` y `EventoAdapter` (`presentation.eventos`):**
  * Pantalla de historial. Muestra contador total de eventos, botón `Limpiar` con confirmación mediante `MaterialAlertDialogBuilder`, estado vacío (`tv_eventos_vacio`) y un `RecyclerView` con `LinearLayoutManager` y `EventoAdapter` (`ListAdapter` + `DiffUtil`). Cada ítem (`item_evento.xml`) muestra indicador de color según gravedad, etiqueta del nivel, intensidad en `DotMatrixTextView`, fecha/hora y coordenadas `X Y Z`.
* **Vistas Personalizadas (`Custom Views`):**
  * `DotMatrixTextView` (`presentation.common`)
  * `SageOrbView` (`presentation.inicio`)
  * `RgbActivityOrbView` (`presentation.sensor`)
  * `IntensidadChartView` (`presentation.sensor`)

---

## 4. Rutas y Navegación (Routes)

El proyecto **no utiliza Jetpack Navigation Component** (`nav_graph.xml`) ni múltiples `Activity`. En su lugar, implementa una arquitectura **Single-Activity + Multi-Fragment** controlada directamente por `MainActivity` mediante `FragmentManager` y `FragmentTransaction`.

### 4.1. Mapa de Rutas / Destinos

| Identificador de Menú (`bottom_nav_menu.xml`) | Tag de Ruta (`MainActivity`) | Fragment Destino | Título en Cabecera (`strings.xml`) | Propósito |
| :--- | :--- | :--- | :--- | :--- |
| `R.id.nav_inicio` | `TAG_INICIO = "tab_inicio"` | `InicioFragment` | `"Overview"` (`header_inicio`) | Resumen general, estado del hardware y umbrales |
| `R.id.nav_sensor` | `TAG_SENSOR = "tab_sensor"` | `SensorFragment` | `"Sensor"` (`header_sensor`) | Lectura en vivo, controles y gráfica de intensidad |
| `R.id.nav_eventos` | `TAG_EVENTOS = "tab_eventos"` | `EventosFragment` | `"Eventos"` (`header_eventos`) | Historial persistido de alertas y limpieza |

### 4.2. Estrategia de Transacciones (`add / hide / show`)
En `MainActivity.inicializarFragments(savedInstanceState)`:
* En el primer arranque (`savedInstanceState == null`), se instancian los tres fragmentos y se añaden al contenedor `R.id.fragment_container` en una sola transacción:
  * Se añade `eventosFragment` (`TAG_EVENTOS`) y se oculta (`hide`).
  * Se añade `sensorFragment` (`TAG_SENSOR`) y se oculta (`hide`).
  * Se añade `inicioFragment` (`TAG_INICIO`), quedando visible como ruta inicial por defecto.
* Al cambiar de pestaña en `mostrarFragment(String tagDestino)`:
  * Se ocultan todos los fragmentos existentes (`hide`) y únicamente se muestra (`show`) el fragmento correspondiente al tag destino.
  * **Ventaja técnica:** No se destruyen ni recrean las vistas de los fragmentos al navegar entre pestañas; la gráfica `IntensidadChartView` conserva su historial de muestras en curso y se mantiene la fluidez.
* **Preservación ante rotación / recreación:** `onSaveInstanceState` guarda la ruta activa bajo la clave `KEY_TAB_ACTUAL = "tab_actual"`. Al recrear la actividad, `fm.findFragmentByTag(...)` recupera las instancias previas gestionadas por `FragmentManager` y restaura la pestaña activa sin duplicar fragmentos.

### 4.3. Puntos de Navegación Programática
Además de pulsar directamente los ítems del `BottomNavigationView`, la app ofrece navegación cruzada hacia el detector mediante `MainActivity.navegarASensor()` (que ejecuta `bottomNavigationView.setSelectedItemId(R.id.nav_sensor)`, disparando el listener de navegación y sincronizando el ítem seleccionado):
1. Botón de estado en la barra superior (`btn_header_status` en `MainActivity`).
2. Botón píldora `"Ir al sensor"` (`btn_inicio_pill_sensor` en `InicioFragment`).
3. Orbe central interactivo (`orb_inicio_container` en `InicioFragment`).
4. Botón inferior `"Abrir detector"` (`btn_inicio_ir_sensor` en `InicioFragment`).

---

## 5. Lógica de Negocio y Procesamiento del Acelerómetro

Toda la lógica de detección reside en `EvaluarMovimientoUseCase` junto con `ConfiguracionUmbrales`:

1. **Cálculo de Intensidad Neta (`calcularIntensidad`):**
   Se obtiene la magnitud del vector aceleración en 3 ejes y se resta la gravedad terrestre ($g = 9.80665\text{ m/s}^2$) en valor absoluto para aislar la aceleración producida por el movimiento del usuario respecto al reposo:
   $$\text{magnitudTotal} = \sqrt{x^2 + y^2 + z^2}$$
   $$\text{intensidad} = |\text{magnitudTotal} - 9.80665|$$

2. **Clasificación por Umbrales (`clasificarIntensidad`):**
   * Si $\text{intensidad} \ge 14.0\text{ m/s}^2$ $\rightarrow$ `NivelMovimiento.POSIBLE_CAIDA` (requiere registro).
   * Si $\text{intensidad} \ge 6.0\text{ m/s}^2$ $\rightarrow$ `NivelMovimiento.MOVIMIENTO_FUERTE` (requiere registro).
   * En otro caso ($< 6.0\text{ m/s}^2$) $\rightarrow$ `NivelMovimiento.NORMAL` (no requiere registro).

3. **Control Anti-Duplicados (Histéresis + Ventana de Enfriamiento):**
   Para evitar que una sola sacudida o caída genere decenas de eventos repetidos (dado el muestreo continuo de `SENSOR_DELAY_UI`), `EvaluarMovimientoUseCase.ejecutar(...)` combina dos mecanismos:
   * **Histéresis (`enMovimientoBrusco`):** Una vez detectado un evento brusco, `enMovimientoBrusco` pasa a `true` y no vuelve a `false` hasta que el sensor registre una lectura en `NivelMovimiento.NORMAL`. Así, múltiples muestras consecutivas dentro del mismo pico se ignoran.
   * **Ventana de enfriamiento (*cooldown*):** Aunque el dispositivo regrese brevemente a `NORMAL`, no se registrará un nuevo evento hasta que hayan transcurrido al menos `1500 ms` (`VENTANA_ENFRIAMIENTO_DEFAULT_MS`) desde `ultimoEventoTimestampMs`.
   * Al generar el `EventoMovimiento`, se asigna un `UUID.randomUUID().toString()` y se formatea la marca temporal con `dd/MM/yyyy` y `HH:mm:ss`.

---

## 6. Flujo de Datos End-to-End

1. **Inicio del monitoreo:** El usuario pulsa **Iniciar** en `SensorFragment` $\rightarrow$ `MonitoreoViewModel.iniciarMonitoreo()` verifica la existencia del sensor (`VerificarSensorUseCase`), reinicia el estado de `EvaluarMovimientoUseCase`, actualiza `monitoreoActivo = true`, publica `"Monitoreo iniciado"` en `mensajeUi` y suscribe el callback `this::procesarLectura` en `AcelerometroRepository`.
2. **Captura de hardware:** `AndroidAcelerometroDataSource` recibe `onSensorChanged(SensorEvent)` desde el sistema Android y construye una `LecturaAcelerometro`.
3. **Evaluación:** `MonitoreoViewModel.procesarLectura` invoca `evaluarMovimientoUseCase.ejecutar(lectura)` y actualiza `lecturaActual.postValue(resultado)`.
4. **Persistencia condicional:** Si `resultado.debeRegistrarEvento()` es `true`:
   * Llama a `registrarEventoUseCase.ejecutar(evento)` $\rightarrow$ `EventoRepositoryImpl` lo inserta al inicio de la lista en caché y lo guarda en `SharedPreferences` como JSON.
   * Actualiza `eventos.postValue(obtenerEventosUseCase.ejecutar())`.
   * Emite la alerta correspondiente en `mensajeUi.postValue(...)`:
     * `"¡ALERTA CRÍTICA: Posible caída detectada!"` para `POSIBLE_CAIDA`.
     * `"Alerta: Movimiento fuerte detectado"` para `MOVIMIENTO_FUERTE`.
5. **Reacción en UI:**
   * `SensorFragment` actualiza los valores `X`, `Y`, `Z`, intensidad, `RgbActivityOrbView`, `IntensidadChartView` y el badge de nivel.
   * `InicioFragment` actualiza los contadores de eventos totales, caídas y estado del monitor/orbe.
   * `EventosFragment` actualiza la lista en `RecyclerView` vía `ListAdapter` + `DiffUtil`.
   * `MainActivity` colorea el indicador superior y muestra el `Snackbar` consumiendo el mensaje.
6. **Cierre / Detención:** Al pulsar **Detener** o destruirse el `ViewModel` (`onCleared()`), se desregistra `SensorEventListener` para evitar fugas de memoria y consumo innecesario de batería.

---

## 7. Componentes Visuales Personalizados y Sistema de Diseño

### 7.1. Custom Views (`Canvas` y Animaciones)
1. **`DotMatrixTextView` (`presentation.common`):**
   * Extiende `View` e implementa tipografía tipo matriz de puntos LED de 7 filas (`ROWS = 7`) con glifos binarios predefinidos para dígitos (`0–9`), símbolos (`.`, `,`, `:`, `-`, `+`, `°`, `/`, `%`, espacio) y letras (`A, C, E, F, I, K, N, O, S, X, Y, Z`).
   * Soporta atributos XML personalizados declarados en `res/values/attrs.xml`: `dmText`, `dmTextSize`, `dmTextColor`, `dmCenter`.
2. **`SageOrbView` (`presentation.inicio`):**
   * Orbe estático con `RadialGradient` para halo exterior, cuerpo esférico y un anillo interno de `56` puntos LED. Cambia su paleta (salvia activo, salvia en espera o tono rojizo si no hay acelerómetro disponible).
3. **`RgbActivityOrbView` (`presentation.sensor`):**
   * Orbe interactivo con `ValueAnimator` infinito (`4200 ms`, `LinearInterpolator`) cuyo avance de fase (`huePhase`) acelera dinámicamente en función de la intensidad suavizada (`intensidadSuavizada`, tope `20.0f`).
   * Dibuja 5 capas sobre `Canvas`: halo exterior reactivo, aro con `SweepGradient` rotatorio de 8 paradas RGB (`RGB_SPECTRUM`), núcleo oscuro con `RadialGradient`, resplandor interior RGB y anillo de `56` puntos LED iluminados proporcionalmente a la intensidad.
   * Gestiona el ciclo de vida de la animación en `onAttachedToWindow()` y `onDetachedFromWindow()`.
4. **`IntensidadChartView` (`presentation.sensor`):**
   * Gráfica de actividad en tiempo real con búfer deslizante de `36` muestras (`CAPACIDAD_MUESTRAS = 36`) y escala vertical de `0` a `20.0f` m/s².
   * Dibuja líneas horizontales punteadas (`DashPathEffect`) en los umbrales `6` y `14`, suaviza la curva con `Path.cubicTo(...)` (curvas cúbicas de Bézier), aplica degradados horizontales RGB animados (`LinearGradient` + `Matrix` con `ValueAnimator` de `3600 ms`) tanto al trazo como al relleno bajo la curva, y destaca el punto actual al final de la serie.

### 7.2. Sistema de Diseño y Recursos (`res/`)
* **Tema:** `Theme.Material3.Light.NoActionBar` (`res/values/themes.xml`) con barra de estado clara (`windowLightStatusBar = true`) y soporte para barra de navegación clara en API 27+ (`res/values-v27/themes.xml`).
* **Paleta de colores (`res/values/colors.xml`):** Estética minimalista industrial (*sage & alabaster*): fondo `#EAECEB`, superficies perla `#F4F5F4` y blanco `#FFFFFF`, tonos salvia (`#A4C3B4`, `#83A796`, `#6F9382`), carbón (`#1B1E1C`, `#1D2320`) y colores semánticos (`status_normal`, `status_fuerte`, `status_caida`).
* **Drawables vectoriales y formas XML (`res/drawable/`):** Fondos redondeados y paneles (`bg_tile_pearl`, `bg_panel_sage`, `bg_panel_dark`, `bg_pill_glass`, `bg_circle_white`) e iconografía vectorial (`ic_home`, `ic_sensors`, `ic_history`, `ic_play`, `ic_stop`, `ic_alert_triangle`, `ic_arrow_up_right`, `ic_sunburst_logo`, `ic_app_launcher`).

---

## 8. Estrategia de Pruebas (`app/src/test`)

El proyecto incluye pruebas unitarias puras en JVM usando **JUnit 4** (`junit:junit:4.13.2`), enfocadas en la capa de dominio (sin requerir emulador ni mocks de Android):

* **`EvaluarMovimientoUseCaseTest.java`** (7 casos de prueba):
  1. `lecturaEnReposoEsNormalYNoRegistraEvento`: Verifica que $\approx 9.81\text{ m/s}^2$ produzca `NORMAL` sin evento.
  2. `lecturaBajoUmbralSeIgnora`: Verifica que una intensidad neta inferior a `6.0` no genere evento.
  3. `movimientoFuerteRegistraEventoConFechaHoraYEjes`: Verifica clasificación `MOVIMIENTO_FUERTE` y correcta asignación de fecha, hora y ejes `x, y, z`.
  4. `intensidadSobreSegundoUmbralClasificaComoPosibleCaida`: Verifica clasificación `POSIBLE_CAIDA` cuando la intensidad supera `14.0`.
  5. `noRegistraMultiplesEventosConsecutivosDelMismoMovimiento`: Valida la supresión de eventos repetidos mientras persiste un mismo pico.
  6. `respetaVentanaEnfriamientoYPermiteNuevoEventoTrasVolverANormal`: Valida que tras volver a `NORMAL`, un nuevo pico antes de `1500 ms` es ignorado y después de `1500 ms` sí se registra.
  7. `reiniciarEstadoPermiteDetectarDeInmediato`: Comprueba el reseteo de histéresis y cooldown mediante `reiniciarEstado()`.

* **`RegistrarEventoUseCaseTest.java`** (2 casos de prueba con doble de prueba `FakeEventoRepository` en memoria):
  1. `guardaEventoCuandoNivelRequiereRegistro`: Verifica el almacenamiento en el repositorio cuando el evento es válido (`MOVIMIENTO_FUERTE`).
  2. `rechazaEventoNormal`: Comprueba que intentar registrar un evento con nivel `NORMAL` lanza `IllegalArgumentException`.

*(Nota: No existen pruebas instrumentadas en `src/androidTest`; la verificación automatizada se concentra en las reglas de negocio puras del dominio.)*
