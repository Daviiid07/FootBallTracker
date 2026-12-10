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
El tiempo aproximado de respuesta fue muy malo ya que tardo mucho en responder una simple pregunta.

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

## 3. Construcción

### 3.1. Creación del proyecto

Creé un nuevo proyecto en Android Studio utilizando Kotlin y Jetpack Compose. Ejecuté la aplicación inicial en el emulador para comprobar que compilaba y funcionaba correctamente.

### 3.2. Control de versiones

Creé un repositorio Git y realicé el primer commit antes de comenzar a trabajar con OpenCode, simplemente con el proyecto creado con la Empty Activiti. Posteriormente, subí el proyecto a GitHub e incorporé el fichero `ESPECIFICACION.md`.

### 3.3. Configuración de AGENTS.md

Utilicé el comando /init de OpenCode para generar el fichero AGENTS.md a partir de la estructura del proyecto y de su especificación.

Tras revisar el fichero generado, adapté las instrucciones al castellano y añadí normas para mantener un código sencillo, respetar la arquitectura trabajada en clase y desarrollar el proyecto siguiendo el plan de implementación.

También mantuve la restricción que impide a la inteligencia artificial implementar la visualización y el filtrado del historial de partidos, ya que esta funcionalidad será desarrollada manualmente.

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

### 3.5. Implementación

#### 3.5.1. Dependencias y KSP

Solicité a OpenCode que comenzara la implementación del proyecto siguiendo el plan aprobado.

El agente incorporó las dependencias necesarias para Room, DataStore Preferences, Navigation Compose y Lifecycle, además de configurar KSP para la generación automática del código de Room.

Durante la compilación apareció un error de compatibilidad entre KSP y el Kotlin integrado de AGP 9. Inicialmente, el agente solucionó el problema añadiendo la propiedad `android.disallowKotlinSourceSets=false` en `gradle.properties`.

Tras revisar esta solución, solicité al agente que buscara una alternativa que no necesitara utilizar dicha propiedad experimental.

El agente actualizó KSP de la versión `2.2.10-2.0.2` a la versión `2.3.15`, manteniendo las versiones del resto de las dependencias.

También aparecieron avisos relacionados con JDK 25 y el empaquetado de librerías nativas, que no impidieron la compilación del proyecto.

#### 3.5.2. Modelo de datos y Room

Solicité a OpenCode que implementara el segundo paso del plan, correspondiente al modelo de datos y la base de datos Room.

El agente creó las entidades `Equipo` y `Partido`, sus correspondientes DAO y la clase de la base de datos.

Revisé los cambios mediante `/diff`, comprobando los atributos de las entidades, las claves primarias y foráneas, las consultas mediante `Flow` y las operaciones de escritura mediante funciones `suspend`.

Durante la revisión, Android Studio mostraba errores en los imports y las anotaciones de Room. El problema se debía a que las dependencias de Gradle no estaban sincronizadas. Tras sincronizar el proyecto, los errores desaparecieron sin necesidad de modificar el código generado.

Grabé el clip 3 durante la revisión de los cambios y decidí mantener la implementación realizada por el agente.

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

La funcionalidad seleccionada para desarrollar manualmente es la visualización y el filtrado del historial de partidos.

## 5. Arquitectura

## 6. Pruebas

## 7. Conclusiones

## 8. Enlaces a los vídeos

| Clip | Contenido | Enlace |
|---|---|---|
| 1 | Configuración del entorno | Pendiente |
| 2 | Planificación | Pendiente |
| 3 | Revisión de un cambio | Pendiente |
| 4 | Funcionalidad hecha a mano | Pendiente |
| 5 | Pruebas de la aplicación | Pendiente |
