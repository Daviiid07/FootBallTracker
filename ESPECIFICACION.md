# Football Tracker

## 1. Descripción

Football Tracker es una aplicación Android dirigida a aficionados al fútbol que permite registrar los partidos disputados por su equipo, consultar el historial de resultados y visualizar sus estadísticas.

La aplicación funcionará sin conexión a Internet y utilizará Room, Preferences DataStore y ficheros CSV para el almacenamiento local de datos.

## 2. Funcionalidades

1. Configurar el nombre del equipo propio.
2. Cargar un listado inicial de equipos rivales desde un fichero CSV.
3. Registrar partidos indicando el rival, la fecha, la condición de local o visitante y los goles a favor y en contra.
4. Validar los datos introducidos y solicitar confirmación antes de guardar un partido.
5. Consultar las estadísticas del equipo: partidos disputados, victorias, empates, derrotas, goles a favor, goles en contra, diferencia de goles y porcentaje de victorias.
6. Consultar el historial de partidos ordenado del más reciente al más antiguo.
7. Filtrar el historial por victorias, empates y derrotas.
8. Modificar y eliminar partidos registrados, solicitando confirmación antes de eliminarlos.
9. Cambiar el tema de la aplicación entre claro, oscuro y predeterminado del sistema.
10. Exportar el historial completo de partidos a un fichero CSV.

**Desarrollo manual:** las funcionalidades 6 y 7 serán implementadas por el alumno sin ayuda de inteligencia artificial. El agente no debe implementar el ViewModel, el UiState ni la interfaz definitiva del historial. Únicamente preparará los repositorios, las operaciones de acceso a datos y una pantalla provisional para permitir la navegación.

## 3. Modelo de datos

### Entidad Equipo

Tabla `equipos`.

| Campo | Tipo | Descripción |
|---|---|---|
| id | Int | Clave primaria obtenida del CSV. |
| nombre | String | Nombre del equipo rival. |

### Entidad Partido

Tabla `partidos`.

| Campo | Tipo | Descripción |
|---|---|---|
| id | Int | Clave primaria autogenerada. |
| equipoRivalId | Int | Clave foránea a Equipo. |
| fecha | Long | Fecha del partido en milisegundos. |
| esLocal | Boolean | Indica si el equipo juega como local. |
| golesFavor | Int | Goles del equipo propio. |
| golesContra | Int | Goles del equipo rival. |

La relación entre Equipo y Partido será de uno a muchos.

El resultado del partido y las estadísticas se calcularán a partir de los datos almacenados, evitando guardar información redundante.

## 4. Almacenamiento

### Room

Almacena los equipos rivales y los partidos registrados, permitiendo realizar operaciones de inserción, consulta, modificación y eliminación.

Las lecturas de los DAO serán mediante `Flow` y las escrituras mediante funciones `suspend`.

### DataStore

Almacena las preferencias del usuario:

- Nombre del equipo propio.
- Identificador del último rival seleccionado.
- Tema de la aplicación: claro, oscuro o sistema.

Las preferencias se conservarán al cerrar y volver a abrir la aplicación.

### Ficheros

El fichero `equipos.csv`, situado en `app/src/main/res/raw/`, contendrá un listado inicial de equipos con el formato:

`id;nombre`

Al iniciar la aplicación, si la tabla de equipos está vacía, se leerá el CSV y se insertarán sus datos en Room. No se duplicarán los equipos en posteriores ejecuciones.

También se permitirá generar un fichero `partidos.csv` con el historial completo de partidos.

### Datos no persistentes

Los campos del formulario antes de guardar, el filtro seleccionado en el historial y el estado de los diálogos se gestionarán mediante el UiState o el estado de la interfaz, según corresponda.

## 5. Pantallas

### Inicio

- Nombre del equipo propio.
- Estadísticas de los partidos registrados.
- Botón para registrar un partido.
- Botón para acceder al historial.
- Menú de opciones para cambiar el nombre del equipo, cambiar el tema y exportar el historial.

### Registro de partidos

- Menú desplegable para seleccionar el equipo rival.
- Selector de fecha.
- Selector de local o visitante.
- Campos para introducir los goles a favor y en contra.
- Resultado calculado automáticamente.
- Botón para guardar el partido.

No se permitirán goles negativos, valores no enteros, campos obligatorios vacíos ni fechas futuras. Antes de guardar se mostrará un diálogo de confirmación.

Esta pantalla también se utilizará para modificar partidos existentes.

### Historial

- Listado de partidos del más reciente al más antiguo.
- Nombre del rival, fecha, condición de local o visitante, marcador y resultado.
- Diferenciación visual entre victorias, empates y derrotas.
- Menú desplegable para filtrar por todos los partidos, victorias, empates o derrotas.
- Opciones para modificar y eliminar partidos.
- Diálogo de confirmación antes de eliminar.
- Mensaje informativo cuando no existan partidos que mostrar.

La navegación se realizará mediante NavHost, permitiendo acceder al registro y al historial desde la pantalla de inicio y regresar mediante una flecha en la barra superior.

### Requisitos técnicos comunes

- Kotlin y Jetpack Compose con Material 3.
- Entidades, DAO y base de datos Room.
- Repositorios y AppContainer.
- Un ViewModel por pantalla con UiState y factoría.
- Corrutinas y Flow.
- Lectura y escritura de ficheros fuera del hilo principal.
- Textos de la interfaz en strings.xml.
- Compatibilidad con modo claro y oscuro.
- Mantener la arquitectura trabajada en clase, evitando dependencias y complejidad innecesarias.

## 6. Criterios de aceptación

| Paso | Qué haces | Qué debe pasar |
|---|---|---|
| 1 | Abres la aplicación por primera vez | Se cargan los equipos desde el CSV y las estadísticas aparecen a cero. |
| 2 | Cierras y vuelves a abrir la aplicación | Los equipos no se duplican. |
| 3 | Cambias el nombre del equipo | Se actualiza el nombre mostrado en Inicio. |
| 4 | Introduces goles negativos, campos vacíos o una fecha futura | El botón Guardar permanece deshabilitado. |
| 5 | Introduces un resultado válido y pulsas Guardar | Aparece un diálogo de confirmación. |
| 6 | Cancelas el diálogo | El partido no se almacena. |
| 7 | Confirmas un partido ganado por 2-1 | Se guarda en Room y se actualizan las estadísticas. |
| 8 | Registras otro partido con empate y otro con derrota | Las estadísticas muestran una victoria, un empate y una derrota. |
| 9 | Accedes al historial | Los tres partidos aparecen ordenados del más reciente al más antiguo. |
| 10 | Seleccionas el filtro Victorias | Solo aparece el partido ganado. |
| 11 | Seleccionas los filtros Empates y Derrotas | Solo aparecen los partidos correspondientes a cada filtro. |
| 12 | Modificas el resultado de un partido | Se actualizan el historial y las estadísticas. |
| 13 | Eliminas un partido y confirmas la acción | El partido desaparece y se actualizan las estadísticas. |
| 14 | Exportas el historial | Se genera un fichero CSV con todos los partidos registrados. |
| 15 | Cierras completamente la aplicación y vuelves a abrirla | Los partidos y las preferencias se conservan. |
| 16 | Giras el dispositivo mientras rellenas el formulario | Los datos introducidos se mantienen. |
| 17 | Cambias entre modo claro y oscuro | La interfaz se visualiza correctamente en ambos modos. |