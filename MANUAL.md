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

Una vez definidas las funcionalidades, solicité a la IA la generación del fichero `ESPECIFICACION.md`. Revisé su contenido y consideré que se ajustaba a los requisitos de la actividad y a las funcionalidades acordadas, por lo que no fue necesario realizar modificaciones posteriores.

## 3. Construcción

### 3.1. Creación del proyecto

Creé un nuevo proyecto en Android Studio utilizando Kotlin y Jetpack Compose. Ejecuté la aplicación inicial en el emulador para comprobar que compilaba y funcionaba correctamente.

### 3.2. Control de versiones

Creé un repositorio Git y realicé el primer commit antes de comenzar a trabajar con OpenCode, simplemente con el proyecto creado con la Empty Activity. Posteriormente, subí el proyecto a GitHub e incorporé el fichero `ESPECIFICACION.md`.

### 3.3. Configuración de AGENTS.md

Utilicé el comando /init de OpenCode para generar el fichero AGENTS.md a partir de la estructura del proyecto y de su especificación.

Tras revisar el fichero generado, adapté las instrucciones al castellano y añadí normas para mantener un código sencillo, respetar la arquitectura trabajada en clase y desarrollar el proyecto siguiendo el plan de implementación.

También mantuve la restricción que impide a la inteligencia artificial implementar la visualización y el filtrado del historial de partidos, ya que esta funcionalidad será desarrollada manualmente.

![Generación del fichero AGENTS.md mediante OpenCode](./capturas/01_generacion_agents.png)

*Figura 1. Generación del fichero AGENTS.md mediante el comando `/init` de OpenCode.*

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

*Figura 2. Prompt inicial y preguntas realizadas por DeepSeek para aclarar los requisitos del proyecto.*

![Plan de implementación generado por OpenCode](./capturas/03_plan_implementacion.png)

*Figura 3. Fragmento del plan de implementación generado por DeepSeek en el modo Plan de OpenCode.*

### 3.5. Implementación

#### 3.5.1. Dependencias y KSP

Solicité a OpenCode que comenzara la implementación del proyecto siguiendo el plan aprobado.

El agente incorporó las dependencias necesarias para Room, DataStore Preferences, Navigation Compose y Lifecycle, además de configurar KSP para la generación automática del código de Room.

Durante la compilación apareció un error de compatibilidad entre KSP y el Kotlin integrado de AGP 9. Inicialmente, el agente solucionó el problema añadiendo la propiedad `android.disallowKotlinSourceSets=false` en `gradle.properties`.

Tras revisar esta solución, solicité al agente que buscara una alternativa que no necesitara utilizar dicha propiedad experimental.

El agente actualizó KSP de la versión `2.2.10-2.0.2` a la versión `2.3.15`, manteniendo las versiones del resto de las dependencias.

También aparecieron avisos relacionados con JDK 25 y el empaquetado de librerías nativas, que no impidieron la compilación del proyecto.

![Resolución del problema de compatibilidad entre KSP y AGP](./capturas/04_solucion_error_ksp.png)

*Figura 4. Resolución del problema de compatibilidad entre KSP y AGP 9 mediante la actualización de la versión de KSP.*

#### 3.5.2. Modelo de datos y Room

Solicité a OpenCode que implementara el segundo paso del plan, correspondiente al modelo de datos y la base de datos Room.

El agente creó las entidades `Equipo` y `Partido`, sus correspondientes DAO y la clase de la base de datos.

Revisé los cambios mediante `/diff`, comprobando los atributos de las entidades, las claves primarias y foráneas, las consultas mediante `Flow` y las operaciones de escritura mediante funciones `suspend`.

Durante la revisión, Android Studio mostraba errores en los imports y las anotaciones de Room. El problema se debía a que las dependencias de Gradle no estaban sincronizadas. Tras sincronizar el proyecto, los errores desaparecieron sin necesidad de modificar el código generado.

Grabé el clip 3 durante la revisión de los cambios y decidí mantener la implementación realizada por el agente.

![Implementación del modelo de datos y Room](./capturas/05_implementacion_room.png)

*Figura 5. Resumen de los cambios realizados por DeepSeek durante la implementación de las entidades, los DAO y la base de datos Room.*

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

## 5. Arquitectura de la aplicación

La aplicación está desarrollada en Kotlin utilizando Jetpack Compose y Material 3. Sigue una arquitectura por capas que permite separar el acceso a los datos, la lógica de la aplicación y la interfaz de usuario.

### 5.1. Capa de datos: Room

Dentro del paquete `datos.local` se encuentran las clases encargadas de gestionar la base de datos.

| Clase | Responsabilidad |
| --- | --- |
| `Equipo` | Entidad que representa a los equipos rivales disponibles. Contiene un identificador y el nombre del equipo. |
| `Partido` | Entidad que almacena los partidos disputados, incluyendo el rival, la fecha, la condición de local o visitante y los goles a favor y en contra. |
| `PartidoConEquipo` | Clase que permite obtener los datos de un partido junto con el nombre del equipo rival mediante una consulta SQL. |
| `EquipoDao` | Permite consultar, contar e insertar los equipos rivales. |
| `PartidoDao` | Permite consultar, insertar, actualizar y eliminar partidos. |
| `BaseDatosFootballTracker` | Define la base de datos Room, sus entidades y proporciona acceso a los DAO. |

Las entidades `Equipo` y `Partido` mantienen una relación de uno a muchos mediante la clave externa `equipoRivalId`.

Las consultas que necesitan observar cambios en la base de datos utilizan `Flow`, mientras que las operaciones de escritura y las consultas puntuales utilizan funciones `suspend`.

### 5.2. DataStore

Dentro del paquete `datos.preferencias` se encuentra la clase `PreferenciasRepositorio`, encargada de gestionar las preferencias de la aplicación mediante Preferences DataStore.

Las preferencias almacenadas son:

- Nombre del equipo propio.
- Identificador del último equipo rival seleccionado.
- Tema de la aplicación: claro, oscuro o del sistema.

Estas preferencias se mantienen al cerrar y volver a abrir la aplicación. Su lectura se realiza mediante `Flow`.

### 5.3. Repositorios

El paquete `repositorio` contiene las clases que actúan como intermediarias entre los ViewModels y las fuentes de datos.

| Clase | Responsabilidad |
| --- | --- |
| `EquipoRepositorio` | Proporciona acceso a los equipos rivales y realiza la importación inicial de los equipos desde el fichero CSV. |
| `PartidoRepositorio` | Gestiona las operaciones sobre los partidos almacenados en Room y calcula las estadísticas del equipo. |
| `ArchivoRepositorio` | Permite exportar los partidos almacenados en Room a un fichero CSV. |

La importación inicial de los equipos se realiza desde el fichero `equipos.csv`, ubicado en `res/raw`. Solo se realiza cuando la tabla de equipos está vacía, evitando que se dupliquen los datos.

La exportación permite generar un fichero `partidos.csv` en la ubicación seleccionada por el usuario.

Las operaciones de lectura y escritura de ficheros se realizan mediante `Dispatchers.IO` para evitar bloquear el hilo principal.

### 5.4. Contenedor de dependencias

| Clase | Responsabilidad |
| --- | --- |
| `AppContainer` | Crea la instancia de la base de datos Room y los repositorios utilizados por la aplicación. También inicia la importación de los equipos rivales. |
| `AplicacionFootballTracker` | Extiende de `Application` y crea el `AppContainer` al iniciar la aplicación. |

El uso de `AppContainer` permite centralizar la creación de las dependencias y compartir las mismas instancias de los repositorios entre los distintos ViewModels.

### 5.5. Modelos auxiliares

El paquete `modelo` contiene las clases utilizadas para representar información y valores de la aplicación.

| Clase | Responsabilidad |
| --- | --- |
| `EstadisticasEquipo` | Almacena las estadísticas calculadas: partidos jugados, victorias, empates, derrotas, goles a favor, goles en contra, diferencia de goles y porcentaje de victorias. |
| `ResultadoPartido` | Enumeración que representa los posibles resultados de un partido: victoria, empate o derrota. |
| `TemaAplicacion` | Enumeración que representa los tres temas disponibles: claro, oscuro y sistema. |

Los resultados y las estadísticas se calculan a partir de los datos almacenados en Room, evitando guardar información redundante en la base de datos.

### 5.6. ViewModels y estados de la interfaz

Cada pantalla con lógica propia dispone de un ViewModel y un UiState que permiten separar la lógica de la interfaz gráfica.

#### Pantalla de inicio

| Clase | Responsabilidad |
| --- | --- |
| `InicioViewModel` | Gestiona las estadísticas, el nombre del equipo, el cambio de tema y la exportación de partidos. |
| `InicioUiState` | Representa el estado de la pantalla de inicio. |
| `InicioViewModelFactory` | Crea el ViewModel proporcionando los repositorios necesarios. |

#### Pantalla de registro

| Clase | Responsabilidad |
| --- | --- |
| `RegistroViewModel` | Gestiona la introducción de datos, la validación del formulario y el registro o actualización de partidos. |
| `RegistroUiState` | Almacena el estado del formulario, los datos introducidos y la información necesaria para validar el registro. |
| `RegistroViewModelFactory` | Crea el ViewModel proporcionando los repositorios y el identificador del partido cuando se realiza una edición. |

Los ViewModels exponen el estado de sus pantallas mediante `StateFlow`. Las pantallas observan estos cambios mediante `collectAsStateWithLifecycle()`.

#### Pantalla de historial

La arquitectura definitiva de esta pantalla se documentará una vez finalizada la funcionalidad desarrollada manualmente.

### 5.7. Interfaz de usuario

La interfaz está desarrollada mediante funciones composables de Jetpack Compose y componentes de Material 3.

| Componente | Responsabilidad |
| --- | --- |
| `MainActivity` | Es la actividad principal de la aplicación. Obtiene las dependencias, observa el tema almacenado en DataStore e inicia la navegación. |
| `PantallaInicio` | Muestra las estadísticas del equipo y permite acceder al registro, al historial y al menú de opciones. |
| `PantallaRegistro` | Muestra el formulario para registrar o editar un partido, incluyendo sus validaciones y el diálogo de confirmación. |
| `PantallaHistorial` | Pantalla provisional preparada para incorporar el historial de partidos desarrollado manualmente. |
| `DialogoEliminarPartido` | Componente reutilizable que permite solicitar la confirmación antes de eliminar un partido. |

Los textos de la interfaz se gestionan mediante el fichero `strings.xml`.

El paquete `ui.theme` contiene los ficheros `Color.kt`, `Theme.kt` y `Type.kt`, encargados de definir los colores, el tema y la tipografía de la aplicación.

### 5.8. Navegación

El paquete `navegacion` contiene los componentes encargados de gestionar la navegación entre las pantallas.

| Componente | Responsabilidad |
| --- | --- |
| `NavegacionApp` | Define el `NavHost` y gestiona la navegación entre las pantallas de inicio, registro e historial. |
| `Rutas` | Centraliza las rutas de navegación y permite indicar el identificador de un partido para acceder al formulario en modo edición. |

### 5.9. Comunicación entre las capas

La comunicación entre las diferentes capas sigue la siguiente estructura:

    Pantalla (Jetpack Compose)
              ↕
       ViewModel / UiState
              ↕
          Repositorio
              ↕
       Fuente de datos
    (Room, DataStore o CSV)

Las pantallas envían las acciones realizadas por el usuario a los ViewModels. Estos utilizan los repositorios para realizar las operaciones necesarias sobre las fuentes de datos.

Cuando se producen cambios en los datos, los ViewModels actualizan el UiState y la interfaz se actualiza automáticamente.

## 6. Pruebas

## 6. Pruebas

Para comprobar el funcionamiento de la aplicación, he realizado las pruebas definidas en los criterios de aceptación del fichero `ESPECIFICACION.md`, utilizando el emulador de Android Studio.

| Nº | Prueba realizada | Resultado esperado | Resultado |
|---|---|---|---|
| 1 | Abrir la aplicación por primera vez. | Se cargan los equipos desde el CSV y las estadísticas aparecen a cero. | Correcto |
| 2 | Cerrar y volver a abrir la aplicación. | Los equipos no se duplican en Room. | Correcto |
| 3 | Cambiar el nombre del equipo. | Se actualiza el nombre mostrado en Inicio. | Correcto |
| 4 | Introducir goles negativos, campos vacíos o una fecha futura. | La aplicación no permite guardar el partido. | Correcto |
| 5 | Introducir un resultado válido y pulsar Guardar. | Aparece un diálogo de confirmación. | Correcto |
| 6 | Cancelar el diálogo de confirmación. | El partido no se almacena. | Correcto |
| 7 | Confirmar un partido ganado por 2-1. | Se guarda en Room y se actualizan las estadísticas. | Correcto |
| 8 | Registrar otro partido con empate y otro con derrota. | Las estadísticas muestran una victoria, un empate y una derrota. | Correcto |
| 9 | Acceder al historial. | Los partidos aparecen ordenados del más reciente al más antiguo. | Pendiente |
| 10 | Seleccionar el filtro Victorias. | Solo aparecen los partidos ganados. | Pendiente |
| 11 | Seleccionar los filtros Empates y Derrotas. | Solo aparecen los partidos correspondientes a cada filtro. | Pendiente |
| 12 | Modificar el resultado de un partido. | Se actualizan el historial y las estadísticas. | Pendiente |
| 13 | Eliminar un partido y confirmar la acción. | El partido desaparece y se actualizan las estadísticas. | Pendiente |
| 14 | Exportar el historial. | Se genera un fichero CSV con todos los partidos registrados. | Correcto |
| 15 | Cerrar completamente la aplicación y volver a abrirla. | Los partidos y las preferencias se conservan. | Correcto |
| 16 | Girar el dispositivo mientras se rellena el formulario. | Los datos introducidos se mantienen. | Correcto |
| 17 | Cambiar entre modo claro y oscuro. | La interfaz se visualiza correctamente en ambos modos. | Correcto |

Las 12 pruebas realizadas hasta el momento han finalizado correctamente. Las 5 pruebas restantes están pendientes de la implementación manual de la pantalla del historial.

## 7. Conclusiones

### 7.1. Aspectos positivos del uso de la inteligencia artificial

El uso de OpenCode con el modelo DeepSeek V4.1 Flash Free me ha permitido agilizar considerablemente el desarrollo de la aplicación.

Uno de los aspectos que más positivamente valoro es la capacidad de generar un plan de implementación a partir de las especificaciones del proyecto. Esto me ha permitido dividir el desarrollo en diferentes pasos y revisar los cambios realizados antes de continuar con el siguiente.

La inteligencia artificial ha respetado la arquitectura establecida en las especificaciones, organizando correctamente las entidades, los DAO, los repositorios, los ViewModels y las pantallas.

También ha respetado las instrucciones del fichero `AGENTS.md`, especialmente la restricción de no implementar la visualización y el filtrado del historial de partidos, ya que esta funcionalidad está reservada para mi desarrollo manual.

Otro aspecto positivo ha sido su capacidad para identificar y solucionar errores de compilación y proponer alternativas cuando aparecían problemas durante el desarrollo.

### 7.2. Aspectos negativos del uso de la inteligencia artificial

Aunque el resultado del desarrollo asistido por inteligencia artificial ha sido satisfactorio, el agente no siempre ha tomado las mejores decisiones desde el principio.

Un ejemplo fue la selección inicial de una versión de KSP que presentó problemas de compatibilidad con AGP 9. Inicialmente, el agente solucionó el problema mediante una propiedad experimental de Gradle, pero posteriormente, tras solicitarle que revisara esta solución, actualizó KSP a una versión más adecuada y eliminó dicha propiedad.

Esto demuestra que, aunque la inteligencia artificial sea capaz de solucionar problemas, sus primeras soluciones no siempre son las más apropiadas.

También considero que es necesario revisar el código generado y comprobar el funcionamiento de la aplicación, ya que una compilación correcta no garantiza que todas las funcionalidades se comporten como se espera.

### 7.3. Mi intervención durante el desarrollo

Durante el desarrollo no me he limitado a aceptar automáticamente todos los cambios realizados por la inteligencia artificial.

He participado en la definición de las funcionalidades, la revisión de las especificaciones, la adaptación del fichero `AGENTS.md` y la revisión del plan de implementación.

También he revisado los cambios realizados en el código mediante el comando `/diff` de OpenCode y he comprobado el funcionamiento de la aplicación en Android Studio.

Entre los problemas en los que he tenido que intervenir destacan:

- Solicitar una revisión de la solución inicial al problema de compatibilidad entre KSP y AGP 9.
- Sincronizar el proyecto con Gradle cuando Android Studio no reconocía correctamente las dependencias de Room.
- Resolver un error de Gradle deteniendo sus procesos, limpiando el proyecto, compilándolo nuevamente y realizando una nueva sincronización.
- Comprobar que la inteligencia artificial respetaba las restricciones establecidas para la funcionalidad reservada al desarrollo manual.

### 7.4. Valoración del modelo local

Inicialmente, probé el modelo Qwen3 8B mediante Ollama, configurando un contexto de 32.768 tokens y conectándolo con OpenCode.

En mi equipo, el rendimiento del modelo local no fue satisfactorio, ya que tardaba demasiado tiempo en responder incluso a peticiones sencillas.

Por este motivo, decidí utilizar DeepSeek V4.1 Flash Free para el desarrollo de la aplicación, obteniendo una experiencia de trabajo más fluida.

Considero que utilizar un modelo local tiene ventajas, como la posibilidad de trabajar sin conexión a Internet y disponer de un mayor control sobre los datos. Sin embargo, su rendimiento depende considerablemente de las características del equipo utilizado.

### 7.5. Valoración final

Mi valoración general del uso de la inteligencia artificial como herramienta de desarrollo es positiva.

OpenCode me ha permitido reducir el tiempo dedicado a implementar funcionalidades y configurar el proyecto. Además, trabajar mediante un plan dividido en pasos me ha permitido mantener un mayor control sobre el desarrollo.

Sin embargo, considero que la inteligencia artificial debe utilizarse como una herramienta de apoyo y no como un sustituto del programador. Es necesario comprender el código generado, revisar los cambios, detectar posibles errores y comprobar que el resultado cumple los requisitos establecidos.

Esta actividad me ha permitido conocer una nueva forma de desarrollar aplicaciones utilizando agentes de inteligencia artificial, manteniendo el control sobre las decisiones y la calidad del proyecto.

## 8. Enlaces a los vídeos

| Clip | Contenido | Enlace |
|---|---|---|
| 1 | Configuración del entorno | Pendiente |
| 2 | Planificación | Pendiente |
| 3 | Revisión de un cambio | Pendiente |
| 4 | Funcionalidad hecha a mano | Pendiente |
| 5 | Pruebas de la aplicación | Pendiente |