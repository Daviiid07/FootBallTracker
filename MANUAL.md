# Football Tracker – Manual del proyecto

## 1. Entorno

### 1.1. Equipo utilizado

Para el desarrollo de la aplicación he utilizado un ordenador portátil
MSI Thin GF63 12VE-021XES con las siguientes características:

| Componente | Características |
|---|---|
| Procesador | Intel Core i7-12650H |
| Memoria RAM | 16 GB |
| Tarjeta gráfica | NVIDIA GeForce RTX 4050 |
| Sistema operativo | Windows 11 |

### 1.2. Herramientas de desarrollo

Las herramientas y tecnologías utilizadas durante el proyecto han sido:

- **Android Studio:** entorno de desarrollo.
- **Kotlin:** lenguaje de programación.
- **Jetpack Compose:** desarrollo de interfaces gráficas.
- **Gradle:** gestión de dependencias y compilación.
- **Git y GitHub:** control de versiones y alojamiento del repositorio.
- **OpenCode:** agente de inteligencia artificial utilizado para el desarrollo.
- **Ollama:** ejecución y prueba inicial del modelo de IA local.

### 1.3. Configuración de OpenCode y modelo de IA

Inicialmente, instalé Ollama y descargué el modelo Qwen3 8B mediante
el siguiente comando:

`ollama pull qwen3:8b`

Amplié el contexto del modelo a 32.768 tokens para aumentar la cantidad
de información que puede procesar.

Utilicé los siguientes comandos para comprobar su funcionamiento:

- `ollama list`: muestra los modelos instalados localmente.
- `ollama ps`: muestra los modelos cargados en memoria, la distribución
  entre CPU y GPU y el tamaño del contexto asignado.

Conecté Ollama con OpenCode y comprobé el funcionamiento del modelo local.
El rendimiento fue lento incluso al responder una pregunta sencilla. No registré un tiempo exacto de respuesta.

Para el desarrollo de Football Tracker decidí utilizar el modelo
**DeepSeek V4.1 Flash Free**, disponible en OpenCode, dejando Qwen3
exclusivamente para la comprobación inicial del entorno local.

El proceso de configuración y comprobación del entorno quedó registrado
en el clip 1.

## 2. Especificación

Para definir el proyecto, utilicé la inteligencia artificial para obtener diferentes ideas de aplicaciones Android que utilizaran Room, DataStore y ficheros.

Durante la definición del proyecto, decidí incluir tres pantallas, menús desplegables, diálogos de confirmación y validación de los datos introducidos.

También decidí reservar la visualización y el filtrado del historial de partidos como funcionalidad que desarrollaré manualmente, sin ayuda de inteligencia artificial.

Una vez definidas las funcionalidades, solicité a la IA la generación del fichero `ESPECIFICACION.md`. Revisé la primera versión para comprobar que recogía las funcionalidades acordadas. Después, al compararla con la guía de la unidad, preparé la versión 1.1 con ayuda de la IA. Incorporé la tabla de versiones y el alcance, asigné identificadores a los requisitos, pantallas y diálogos, y detallé la persistencia, las validaciones y la arquitectura. También vinculé cada prueba de aceptación con los requisitos que comprueba. En la nueva numeración, RF-07 y RF-08 corresponden a la visualización y el filtrado del historial, que desarrollaré manualmente.


En la versión 1.2 se completó la lista de comprobación final exigida por la guía y se precisó el formato de los ficheros CSV para que coincidiera con el código desarrollado. Estos ajustes son documentales y no cambian las funcionalidades previstas. También se adaptaron las referencias de `AGENTS.md` a los identificadores RF-07 y RF-08.

## 3. Construcción

### 3.1. Creación del proyecto

Creé un nuevo proyecto en Android Studio utilizando Kotlin y Jetpack Compose. Ejecuté la aplicación inicial en el emulador para comprobar que compilaba y funcionaba correctamente.

### 3.2. Control de versiones

Creé un repositorio Git y realicé el primer commit antes de comenzar a trabajar con OpenCode, simplemente con el proyecto creado con la Empty Activity. Posteriormente, subí el proyecto a GitHub e incorporé el fichero `ESPECIFICACION.md`.

### 3.3. Configuración de AGENTS.md

Utilicé el comando /init de OpenCode para generar el fichero AGENTS.md a partir de la estructura del proyecto y de su especificación.

Tras revisar el fichero generado, adapté las instrucciones al castellano y añadí normas para mantener un código sencillo, respetar la arquitectura trabajada en clase y desarrollar el proyecto siguiendo el plan de implementación.

También mantuve la restricción que impide a la inteligencia artificial implementar la visualización y el filtrado del historial de partidos, ya que esta funcionalidad será desarrollada manualmente.

![Generación de AGENTS.md mediante OpenCode](./capturas/01_generacion_agents.png)

*Figura 1. Generación de AGENTS.md mediante el comando `/init`.*

### 3.4. Planificación del desarrollo

Utilicé OpenCode en modo Plan con el modelo DeepSeek V4.1 Flash Free, proporcionando el fichero `ESPECIFICACION.md` como referencia y solicitando que respetara las instrucciones de `AGENTS.md`.

Antes de generar el plan, el agente me realizó varias preguntas sobre la organización de los paquetes, la exportación del CSV, los equipos iniciales, la pantalla provisional del historial, la modificación y eliminación de partidos y las pruebas.

Decidí organizar los paquetes en castellano, utilizar el selector de archivos de Android para exportar el CSV, incluir un listado inicial de equipos y realizar las pruebas manualmente.

El agente generó un plan dividido en nueve pasos:

1. Dependencias y KSP.
2. Modelo de datos y Room.
3. Repositorios, DataStore, CSV y AppContainer.
4. Tema persistente.
5. Navegación y pantalla provisional del historial.
6. Pantalla de inicio.
7. Registro de partidos.
8. Modificación y eliminación.
9. Verificación final.

El plan respeta la funcionalidad reservada al desarrollo manual. La IA preparará el acceso a los datos y la navegación, pero no implementará la visualización, ordenación ni filtrado del historial.

Grabé el clip 2 durante el proceso de planificación y exporté la sesión de OpenCode.

![Prompt y preguntas durante la planificación](./capturas/02_prompt_planificacion.png)

*Figura 2. Prompt inicial y preguntas del agente.*

![Plan de implementación](./capturas/03_plan_implementacion.png)

*Figura 3. Fragmento del plan de implementación generado en modo Plan.*

### 3.5. Implementación

#### 3.5.1. Dependencias y KSP

Solicité a OpenCode que comenzara la implementación del proyecto siguiendo el plan aprobado.

El agente incorporó las dependencias necesarias para Room, DataStore Preferences, Navigation Compose y Lifecycle, además de configurar KSP para la generación automática del código de Room.

Durante la compilación apareció un error de compatibilidad entre KSP y el Kotlin integrado de AGP 9. Inicialmente, el agente solucionó el problema añadiendo la propiedad `android.disallowKotlinSourceSets=false` en `gradle.properties`.

Tras revisar esta solución, solicité al agente que buscara una alternativa que no necesitara utilizar dicha propiedad experimental.

El agente actualizó KSP de la versión `2.2.10-2.0.2` a la versión `2.3.15`, manteniendo las versiones del resto de las dependencias.

También aparecieron avisos relacionados con JDK 25 y el empaquetado de librerías nativas, que no impidieron la compilación del proyecto.

![Solución del error de KSP](./capturas/04_solucion_error_ksp.png)

*Figura 4. Resolución de la incompatibilidad entre KSP y AGP 9.*

#### 3.5.2. Modelo de datos y Room

Solicité a OpenCode que implementara el segundo paso del plan, correspondiente al modelo de datos y la base de datos Room.

El agente creó las entidades `Equipo` y `Partido`, sus correspondientes DAO y la clase de la base de datos.

Revisé los cambios mediante `/diff`, comprobando los atributos de las entidades, las claves primarias y foráneas, las consultas mediante `Flow` y las operaciones de escritura mediante funciones `suspend`.

Durante la revisión, Android Studio mostraba errores en los imports y las anotaciones de Room. El problema se debía a que las dependencias de Gradle no estaban sincronizadas. Tras sincronizar el proyecto, los errores desaparecieron sin necesidad de modificar el código generado.

Grabé el clip 3 durante la revisión de los cambios y decidí mantener la implementación realizada por el agente.

![Implementación de Room](./capturas/05_implementacion_room.png)

*Figura 5. Cambios realizados durante la implementación de Room.*

#### 3.5.3. Repositorios, DataStore, CSV y AppContainer

Solicité a OpenCode que implementara el tercer paso del plan, correspondiente a los repositorios y a los sistemas de almacenamiento de la aplicación.

El agente creó los siguientes repositorios:

- `PreferenciasRepositorio`: gestión del nombre del equipo, último rival seleccionado y tema de la aplicación mediante DataStore.
- `EquipoRepositorio`: consulta de equipos e importación inicial desde un fichero CSV.
- `PartidoRepositorio`: gestión de los partidos almacenados en Room y cálculo de estadísticas.
- `ArchivoRepositorio`: exportación del historial de partidos a un fichero CSV.

También creó el fichero `equipos.csv` con 15 equipos, el `AppContainer` para centralizar las dependencias y la clase `AplicacionFootballTracker` para inicializar el contenedor y realizar la carga inicial de los equipos.

La lectura y escritura de ficheros se realiza fuera del hilo principal mediante `Dispatchers.IO`.

Durante este paso no se produjeron errores de compilación y el proyecto compiló correctamente.

#### 3.5.4. Tema persistente

Solicité a OpenCode que implementara el cuarto paso del plan, correspondiente a la configuración del tema de la aplicación mediante DataStore.

El agente modificó `MainActivity.kt` para obtener el AppContainer y observar la preferencia del tema mediante `Flow` y `collectAsStateWithLifecycle()`.

Se contemplaron tres opciones: modo claro, modo oscuro y tema predeterminado del sistema. La preferencia seleccionada se utiliza para configurar `FootballTrackerTheme`.

La interfaz para cambiar el tema se implementará posteriormente en el menú de opciones de la pantalla principal.

Durante este paso no se produjeron errores y el proyecto compiló correctamente.

#### 3.5.5. Navegación y pantalla provisional del historial

Solicité a OpenCode que implementara el quinto paso del plan, correspondiente a la navegación entre las pantallas de la aplicación.

El agente creó las rutas de inicio, registro e historial, utilizando NavHost y NavController para gestionar la navegación. También creó las pantallas provisionales y añadió las flechas de regreso.

Se respetó la restricción del desarrollo manual, dejando la pantalla del historial sin ViewModel, UiState, listado de partidos, ordenación ni filtros.

Durante la compilación apareció un error al utilizar el icono de la flecha de regreso, debido a que el proyecto no incluía la dependencia `material-icons-core`.

El agente solucionó el problema añadiendo dicha dependencia al catálogo de versiones y al fichero de configuración del módulo.

Finalmente, el proyecto compiló correctamente.

#### 3.5.6. Pantalla de inicio

Solicité a OpenCode que implementara el sexto paso del plan, correspondiente a la pantalla principal de la aplicación.

El agente creó `InicioUiState`, `InicioViewModel` y su factoría, además de completar la interfaz de la pantalla de inicio.

El ViewModel obtiene mediante Flow el nombre del equipo, el tema seleccionado y las estadísticas calculadas a partir de los partidos almacenados en Room.

Se incorporó un menú de opciones que permite cambiar el nombre del equipo, modificar el tema de la aplicación y exportar el historial a un fichero CSV mediante el selector de archivos de Android.

También se añadieron mensajes mediante Snackbar para informar del resultado de la exportación.

La interfaz se diseñó utilizando tarjetas, componentes de Material 3 y un estilo visual relacionado con el fútbol. Todos los textos se definieron en `strings.xml`.

Durante este paso no se produjeron errores de compilación. Tanto la compilación como las pruebas unitarias existentes finalizaron correctamente.

#### 3.5.7. Registro de partidos

Solicité a OpenCode que implementara el séptimo paso del plan, correspondiente al registro de nuevos partidos.

El agente creó `RegistroUiState`, `RegistroViewModel` y su factoría, además de implementar la interfaz del formulario.

Se incorporó un menú desplegable para seleccionar el equipo rival, un selector de fecha, controles para indicar si el partido se juega como local o visitante y campos para introducir los goles a favor y en contra.

También se implementaron las validaciones necesarias para impedir el registro de partidos con campos vacíos, goles negativos, valores no enteros o fechas futuras.

Antes de almacenar un partido en Room, se muestra un diálogo de confirmación. Además, el resultado se calcula automáticamente y el último rival seleccionado se almacena mediante DataStore.

Los datos del formulario se gestionan mediante el ViewModel para conservarlos durante los cambios de configuración del dispositivo.

Durante este paso no se produjeron errores de compilación. Tanto la compilación como las pruebas unitarias existentes finalizaron correctamente.

Al ejecutar la aplicación desde Android Studio apareció un error relacionado con las instantáneas de la compilación incremental de Gradle: `Number of loaded files in snapshots differs`.

Para solucionarlo, detuve los procesos de Gradle, limpié el proyecto y volví a compilarlo mediante los siguientes comandos:

```powershell
.\gradlew.bat --stop
.\gradlew.bat clean
.\gradlew.bat assembleDebug
```

Después, sincronicé nuevamente el proyecto con Gradle y ejecuté la aplicación.

El problema quedó resuelto sin necesidad de modificar el código ni las dependencias. Comprobé el funcionamiento de la aplicación en el emulador y verifiqué que funcionaba correctamente.

#### 3.5.8. Modificación y eliminación de partidos

Solicité a OpenCode que implementara el octavo paso del plan, correspondiente a la modificación y eliminación de partidos.

El agente reutilizó la pantalla de registro para permitir la edición de partidos existentes. Para ello, modificó la navegación, el ViewModel y el UiState, incorporando el identificador del partido que se desea editar.

En el modo edición, se recuperan los datos del partido almacenado en Room, se rellenan los campos del formulario y se actualiza el registro existente en lugar de insertar uno nuevo.

Para la eliminación de partidos, se mantuvieron las operaciones disponibles en el DAO y el repositorio y se creó un diálogo de confirmación reutilizable.

La conexión de estas funcionalidades con la pantalla del historial quedó pendiente para mi desarrollo manual.

Durante este paso apareció un aviso del compilador relacionado con una rama redundante en una expresión `when`. El agente corrigió el aviso utilizando una variable local.

Finalmente, tanto la compilación como las pruebas unitarias existentes finalizaron correctamente. Las pruebas de modificación y eliminación desde el historial quedan pendientes de la implementación manual de dicha pantalla.

#### 3.5.9. Verificación final

Solicité a OpenCode que realizara una revisión final del proyecto, comprobando el cumplimiento de los requisitos de `ESPECIFICACION.md` y las instrucciones de `AGENTS.md`.

El agente revisó la arquitectura, los sistemas de almacenamiento, la navegación, las dependencias y las funcionalidades implementadas.

La compilación y las pruebas unitarias existentes finalizaron correctamente mediante el comando:

```powershell
.\gradlew.bat clean assembleDebug test
```

También se comprobó que KSP generaba correctamente las clases de Room y que el fichero `equipos.csv` estaba incluido en el APK.

No se ejecutaron las pruebas instrumentadas debido a que el agente no disponía de ADB en su entorno. Las comprobaciones funcionales completas se realizarán manualmente en el emulador.

La revisión confirmó que la visualización, ordenación y filtrado del historial, así como la integración de las acciones de edición y eliminación desde dicha pantalla, permanecían pendientes para mi desarrollo manual.

Con este paso finalizó la fase de desarrollo planificada con inteligencia artificial.

## 4. Funcionalidad hecha a mano

La funcionalidad seleccionada para desarrollar manualmente es la visualización, ordenación y filtrado del historial de partidos (RF-07 y RF-08). También queda pendiente integrar la edición y eliminación desde el historial.

Pendiente de completar con los ficheros y la explicación de la implementación realizada por el alumno, después de programarla sin IA.

## 5. Arquitectura

La aplicación utiliza Kotlin, Jetpack Compose y Material 3. Separa la interfaz, el estado y la lógica de presentación de las fuentes de datos mediante ViewModels y repositorios.

### 5.1. Datos y persistencia

| Clase | Responsabilidad |
|---|---|
| `Equipo` | Entidad Room que contiene el identificador y nombre del rival. |
| `Partido` | Entidad Room con rival, fecha, condición local o visitante y goles. |
| `PartidoConEquipo` | Representa un partido junto al nombre de su rival. |
| `EquipoDao` | Consulta, cuenta e inserta equipos. |
| `PartidoDao` | Consulta, inserta, actualiza y elimina partidos. |
| `BaseDatosFootballTracker` | Define las entidades y da acceso a los DAO de Room. |
| `PreferenciasRepositorio` | Lee y escribe el nombre del equipo, último rival y tema mediante Preferences DataStore. |

Las lecturas observables usan `Flow` y las escrituras y consultas puntuales usan funciones `suspend`. La clave foránea `equipoRivalId` relaciona cada partido con un equipo.

### 5.2. Repositorios

| Clase | Responsabilidad |
|---|---|
| `EquipoRepositorio` | Consulta los equipos e importa `res/raw/equipos.csv` cuando la tabla está vacía. |
| `PartidoRepositorio` | Gestiona los partidos y calcula estadísticas sin almacenar datos redundantes. |
| `ArchivoRepositorio` | Exporta todos los partidos a un CSV en el destino elegido mediante el selector de Android. |

La importación y la exportación se ejecutan mediante `withContext(Dispatchers.IO)`, fuera del hilo principal, para evitar bloquear la interfaz durante las operaciones de fichero.

### 5.3. Contenedor de dependencias

`AplicacionFootballTracker`, registrada en el manifiesto, crea el `AppContainer` en `onCreate()` e inicia la importación de datos. El contenedor crea la base de datos `footballtracker.db` y los cuatro repositorios, y utiliza un alcance de corrutinas de aplicación para la carga inicial. `MainActivity` obtiene el contenedor desde la instancia de `Application`.

### 5.4. Modelos auxiliares

`EstadisticasEquipo` representa los totales y el porcentaje de victorias; `ResultadoPartido` identifica victoria, empate o derrota, y `TemaAplicacion` representa claro, oscuro y sistema. Los resultados y estadísticas se calculan a partir de los datos almacenados.

### 5.5. ViewModels y estados

| Clase | Responsabilidad |
|---|---|
| `InicioViewModel` | Gestiona estadísticas, nombre, tema y exportación. |
| `InicioUiState` | Representa los datos y el estado de Inicio, incluidos los diálogos y mensajes. |
| `InicioViewModelFactory` | Crea el ViewModel con los repositorios del contenedor. |
| `RegistroViewModel` | Gestiona el formulario, el alta y la edición de partidos. |
| `RegistroUiState` | Representa el formulario, el resultado calculado y las validaciones. |
| `RegistroViewModelFactory` | Proporciona los repositorios y el identificador del partido al ViewModel. |

Las factorías son necesarias porque los ViewModels reciben dependencias por constructor que el proveedor predeterminado no conoce. Los estados se exponen mediante `StateFlow` y las pantallas los observan con `collectAsStateWithLifecycle()`.

La descripción del ViewModel, UiState y factoría del historial se completará después del desarrollo manual.

### 5.6. Interfaz y navegación

| Componente | Responsabilidad |
|---|---|
| `MainActivity` | Obtiene las dependencias, observa el tema e inicia la navegación. |
| `PantallaInicio` | Muestra estadísticas, menú y accesos al registro y al historial. |
| `PantallaRegistro` | Muestra el formulario de alta o edición, validaciones y confirmación. |
| `PantallaHistorial` | Pantalla provisional, pendiente de desarrollo manual. |
| `DialogoEliminarPartido` | Diálogo reutilizable de confirmación de borrado, pendiente de conectar desde el historial. |
| `NavegacionApp` | Define el `NavHost` y gestiona las rutas. |
| `Rutas` | Centraliza las rutas y el argumento de edición. |

Los textos se centralizan en `strings.xml`. Los ficheros `Color.kt`, `Theme.kt` y `Type.kt` del paquete `ui.theme` definen el estilo visual.

### 5.7. Comunicación entre capas

La pantalla envía las acciones del usuario al ViewModel, que usa los repositorios para consultar o modificar Room, DataStore y los ficheros. Los cambios observados actualizan el UiState y la interfaz.

## 6. Pruebas

Antes del desarrollo manual comprobé los 12 criterios que no dependían del historial de la especificación inicial. Al adaptar la especificación a la guía, se han reorganizado las pruebas y añadido casos más concretos. La tabla siguiente usa la numeración actual; los casos ampliados no se dan por superados hasta comprobarlos expresamente en el emulador.

| ID | RF | Qué haces | Qué debe pasar | Resultado |
|---|---|---|---|---|
| PA-01 | RF-02, RF-06 | Abres la app con datos limpios. | El selector muestra los rivales importados y las estadísticas están a cero. | Correcto |
| PA-02 | RF-02 | Cierras y vuelves a abrir la app. | Los rivales aparecen una sola vez. | Correcto |
| PA-03 | RF-01 | Cambias el nombre del equipo y reabres la app. | Inicio muestra y conserva el nuevo nombre. | Correcto (reapertura del nombre incluida en las comprobaciones previas de persistencia) |
| PA-04 | RF-01 | Intentas cambiar el nombre por un texto formado solo por espacios. | Se conserva el nombre anterior. | Pendiente de comprobar el nombre formado solo por espacios |
| PA-05 | RF-04 | Pruebas por separado un campo obligatorio vacío, un gol negativo, decimal o superior a `Int.MAX_VALUE` y una fecha futura. | Guardar queda deshabilitado en cada caso. | Parcial: validaciones anteriores correctas; falta comprobar específicamente decimal y valor superior a `Int.MAX_VALUE` |
| PA-06 | RF-05 | Rellenas el formulario con datos válidos, pulsas Guardar y cancelas D-01. | Se muestra el diálogo y el partido no se guarda. | Correcto |
| PA-07 | RF-03, RF-04, RF-05, RF-06 | Confirmas una victoria 2-1, un empate 0-0 y una derrota 0-1. | Se guardan tres partidos. Inicio muestra una victoria, un empate, una derrota, dos goles a favor, dos en contra, diferencia 0 y aproximadamente un 33,33 % de victorias. | Parcial: alta y estadísticas comprobadas; falta verificar la secuencia exacta y todos los totales de esta prueba |
| PA-08 | RF-07 | Registras partidos en tres fechas distintas y abres el historial. | Aparecen ordenados de la fecha más reciente a la más antigua. | Pendiente: desarrollo manual |
| PA-09 | RF-08 | Con una victoria, un empate y una derrota, seleccionas cada filtro y vuelves a Todos. | Cada filtro muestra un único partido del resultado elegido. Todos muestra los tres. | Pendiente: desarrollo manual |
| PA-10 | RF-07, RF-08 | Abres un historial vacío o eliges un filtro sin coincidencias. | Aparece M-01. | Pendiente: desarrollo manual |
| PA-11 | RF-09, RF-06 | En el historial editas una victoria 2-1, la cambias a 1-1 y confirmas. | Se actualiza el mismo partido y las estadísticas pasan a contar ese resultado como empate. | Pendiente: desarrollo manual |
| PA-12 | RF-10, RF-06 | Intentas eliminar un partido, cancelas y después repites y confirmas. | Al cancelar permanece. Al confirmar desaparece y se actualizan las estadísticas. | Pendiente: desarrollo manual |
| PA-13 | RF-12 | Exportas con varios partidos registrados y abres el fichero elegido. | El CSV contiene todos los partidos con la cabecera y los datos definidos en el apartado 5, incluido el resultado. | Parcial: exportación comprobada; falta contrastar todas las columnas con el formato detallado |
| PA-14 | RF-11 | Seleccionas Claro, Oscuro y Sistema. Cierras y reabres con Oscuro seleccionado. | La interfaz aplica cada opción y conserva Oscuro al reabrir. | Parcial: temas y persistencia comprobados; falta confirmar la secuencia completa Claro/Oscuro/Sistema |
| PA-15 | RF-03, RF-13 | Guardas un partido, cierras la app y vuelves a abrir el formulario. | El partido sigue guardado y el último rival aparece seleccionado para un nuevo registro. | Parcial: persistencia comprobada; falta confirmar específicamente el último rival en un nuevo registro |
| PA-16 | RF-03 | Giras el dispositivo con el formulario a medio rellenar. | Los datos introducidos se mantienen. | Correcto |

Los cinco casos relacionados con el historial quedan pendientes hasta finalizar la funcionalidad manual. También deben completarse los casos ampliados de la nueva especificación.

## 7. Conclusiones

### Aspectos positivos

OpenCode con DeepSeek V4.1 Flash Free me permitió organizar el desarrollo en nueve pasos y agilizar la implementación. El agente respetó la arquitectura, los tres sistemas de almacenamiento y la restricción de no implementar el historial definitivo. También ayudó a identificar y corregir errores de compilación.

### Aspectos negativos e intervención personal

La primera versión de KSP elegida por el agente presentó problemas de compatibilidad con AGP 9. Su solución inicial utilizaba una propiedad experimental de Gradle. Tras revisar los cambios, solicité una alternativa y se actualizó KSP. También tuve que sincronizar Gradle cuando Android Studio no reconocía Room y detener sus procesos, limpiar y volver a compilar el proyecto al aparecer un error de compilación incremental.

Revisé el código mediante `/diff`, las decisiones del plan y el funcionamiento en el emulador. Una compilación correcta no sustituye las pruebas funcionales.

### Valoración del modelo local

Probé Qwen3 8B mediante Ollama con un contexto de 32.768 tokens. En mi equipo tardó mucho en responder una petición sencilla, por lo que utilicé DeepSeek para desarrollar la aplicación. Los modelos locales ofrecen mayor control sobre los datos, pero su rendimiento depende del equipo.

### Valoración general

La IA ha sido útil como herramienta de apoyo, pero considero necesario entender y revisar el código generado, comprobar su funcionamiento y mantener el control sobre las decisiones del proyecto.

## 8. Enlaces a los vídeos

**Carpeta de Google Drive (`U2a1_garrido_clips`):** Pendiente de subir y compartir con el profesor con permiso de lector.

| Clip | Contenido | Enlace |
|---|---|---|
| 1 | Configuración del entorno (`U2a1_garrido_1_entorno`) | https://drive.google.com/file/d/1Sjrf9nj-gQzFysEDPoHWQHUAL9_T5OGm/view?usp=drive_link |
| 2 | Planificación (`U2a1_garrido_2_plan`) | https://drive.google.com/file/d/19xNCtOBgb1rTBtQtP9mGW9H2SLiRlNhy/view?usp=drive_link |
| 3 | Revisión de un cambio (`U2a1_garrido_3_revision`) | https://drive.google.com/file/d/16mUKUQwjoCxF3ty9O2mkN7B6i0WagZ9X/view?usp=drive_link |
| 4 | Funcionalidad hecha a mano (`U2a1_garrido_4_a_mano`) | Pendiente |
| 5 | Pruebas de la aplicación (`U2a1_garrido_5_pruebas`) | Pendiente |
| 6 | Explicación de la arquitectura (`U2a1_garrido_6_explicaArquitec`) | Pendiente |
