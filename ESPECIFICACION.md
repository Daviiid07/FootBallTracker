# Especificación: Football Tracker

Autor: David Garrido Quiles · Versión: 1.2 · Fecha: 10/12/2026

| Versión | Fecha | Cambios |
|---|---|---|
| 1.0 | Anterior al 10/12/2026 | Especificación inicial. |
| 1.1 | 10/12/2026 | Adaptación a la guía de la unidad. Se identifican los requisitos, pantallas, diálogos y pruebas, y se detallan el alcance, la persistencia, las validaciones y la arquitectura. |
| 1.2 | 10/12/2026 | Se completa la lista de comprobación de la guía y se precisa el formato real de los CSV. |

## 1. Descripción

Football Tracker es una aplicación Android para aficionados que quieren llevar un registro de los partidos de su equipo. Permite consultar los resultados anteriores y ver cómo evoluciona el balance de victorias, empates, derrotas y goles. Está pensada para usarse sin conexión a Internet.

## 2. Alcance

- **Imprescindible:** RF-01 a RF-13.
- **Opcional:** sin funcionalidades opcionales previstas.
- **Fuera del alcance:** gestión de varios equipos propios, cuentas de usuario, sincronización y consulta de resultados en línea.

## 3. Requisitos funcionales

| ID | Requisito | Prioridad |
|---|---|---|
| RF-01 | Configurar el nombre del equipo propio desde el menú de Inicio y recordarlo al reabrir la app. | Imprescindible |
| RF-02 | Cargar en Room el catálogo inicial de rivales desde el CSV cuando la tabla de equipos esté vacía. | Imprescindible |
| RF-03 | Registrar un partido en Room con rival, fecha, condición de local o visitante y goles a favor y en contra. | Imprescindible |
| RF-04 | Validar los datos del formulario antes de permitir el guardado. | Imprescindible |
| RF-05 | Solicitar confirmación antes de guardar un partido (D-01). | Imprescindible |
| RF-06 | Mostrar en Inicio los partidos disputados, victorias, empates, derrotas, goles a favor y en contra, diferencia de goles y porcentaje de victorias. | Imprescindible |
| RF-07 | **[A MANO]** Mostrar el historial de partidos del más reciente al más antiguo. | Imprescindible |
| RF-08 | **[A MANO]** Filtrar el historial por Todos, Victorias, Empates o Derrotas. | Imprescindible |
| RF-09 | Modificar un partido existente desde el historial usando el formulario de registro. | Imprescindible |
| RF-10 | Eliminar un partido desde el historial previa confirmación (D-02). | Imprescindible |
| RF-11 | Elegir desde el menú el tema claro, oscuro o del sistema y recordarlo al reabrir la app. | Imprescindible |
| RF-12 | Exportar el historial completo a un CSV mediante el selector de archivos de Android. | Imprescindible |
| RF-13 | Recordar el último rival seleccionado para el siguiente registro. | Imprescindible |

RF-07 y RF-08 forman la funcionalidad de desarrollo manual. El alumno implementará el ViewModel, el UiState y la interfaz definitiva del historial sin ayuda de IA. La IA podrá preparar los repositorios, el acceso a datos y la pantalla provisional de navegación. La conexión de las acciones de editar y eliminar desde el historial forma parte de la integración de esa pantalla.

## 4. Modelo de datos

### Equipo · tabla `equipos`

| Campo | Tipo | Restricciones |
|---|---|---|
| id | Int | Clave primaria obligatoria procedente del CSV. |
| nombre | String | Obligatorio, con al menos un carácter distinto de espacio. |

### Partido · tabla `partidos`

| Campo | Tipo | Restricciones |
|---|---|---|
| id | Int | Clave primaria autogenerada. |
| equipoRivalId | Int | Clave foránea obligatoria a un equipo existente. |
| fecha | Long | Fecha obligatoria en milisegundos. Admite hoy y fechas anteriores. |
| esLocal | Boolean | Obligatorio. `true` indica local y `false` indica visitante. |
| golesFavor | Int | Obligatorio. Entero de 0 a `Int.MAX_VALUE`. |
| golesContra | Int | Obligatorio. Entero de 0 a `Int.MAX_VALUE`. |

Un equipo rival puede aparecer en varios partidos. Cada partido tiene un único rival.

### Datos calculados

Una victoria tiene más goles a favor que en contra. Un empate tiene el mismo número y una derrota tiene menos. Las estadísticas se calculan a partir de los partidos guardados. La diferencia es la suma de goles a favor menos la suma de goles en contra. El porcentaje de victorias es `victorias × 100 / partidos disputados` y vale 0 cuando el equipo todavía no ha jugado. Estos datos se calculan al consultarlos.

## 5. Persistencia

| Dato | Dónde | Por qué |
|---|---|---|
| Equipos rivales y partidos | Room | Son registros relacionados que se consultan y actualizan. |
| Nombre del equipo, último rival y tema | Preferences DataStore | Son valores individuales que deben recuperarse al abrir la app. |
| Catálogo inicial | `app/src/main/res/raw/equipos.csv` | Se distribuye incluido en la app. |
| Historial exportado | CSV en el destino elegido en el selector de archivos | Permite conservar una copia fuera de la app. |
| Formulario sin guardar, filtro y diálogos | Estado de la pantalla o UiState | Son datos temporales de la interacción. |

Se lee `equipos.csv`, sin cabecera y con una fila por rival en formato `id;nombre`, cuando la tabla de equipos está vacía. Se ignoran las líneas sin un identificador entero y un nombre válido. El CSV exportado se propone como `partidos.csv` y contiene una fila por partido del historial completo. Usa el separador `;` y la cabecera `id;equipoRival;fecha;esLocal;golesFavor;golesContra;resultado`. La fecha se escribe en formato `dd/MM/yyyy`, la condición como `Local` o `Visitante` y el resultado como `VICTORIA`, `EMPATE` o `DERROTA`. La lectura y la escritura de los ficheros se ejecutan fuera del hilo principal.

## 6. Pantallas y navegación

### P-01 Inicio

Muestra el nombre del equipo y sus estadísticas. Permite ir al formulario (P-02) o al historial (P-03). El menú superior permite cambiar el nombre, elegir el tema y exportar el CSV.

### P-02 Registro y edición

Incluye el desplegable del rival, el selector de fecha, la elección de local o visitante, los campos de goles, el resultado calculado y el botón Guardar. Desde Inicio abre el formulario de alta. Al editar desde P-03, abre el formulario con los datos del partido. Guardar abre D-01. La flecha superior vuelve a la pantalla de origen.

### P-03 Historial

Muestra rival, fecha, condición de local o visitante, marcador y resultado de cada partido. Distingue visualmente victorias, empates y derrotas. El filtro permite ver Todos, Victorias, Empates o Derrotas. Editar abre P-02 y eliminar abre D-02. La flecha superior vuelve a P-01.

### Diálogos

| ID | Acción | Opciones |
|---|---|---|
| D-01 | Confirmar el guardado del partido. | Cancelar / confirmar. |
| D-02 | Confirmar que se quiere eliminar el partido seleccionado. | Cancelar / eliminar. |

### Mensajes

| ID | Cuándo se muestra | Contenido |
|---|---|---|
| M-01 | El historial está vacío o el filtro no devuelve partidos. | Avisa de que no hay partidos que mostrar. |

## 7. Validaciones

| Campo | Regla | Si no se cumple |
|---|---|---|
| Nombre del equipo | Introducir un nombre con al menos un carácter distinto de espacio. | Se impide guardar el nuevo nombre. |
| Rival | Seleccionar un equipo del catálogo. | Guardar queda deshabilitado. |
| Fecha | Seleccionar hoy o una fecha anterior. | Guardar queda deshabilitado si falta la fecha o es futura. |
| Condición | Elegir Local o Visitante. | El control solo ofrece esas dos opciones. |
| Goles a favor y en contra | Rellenar ambos campos con enteros entre 0 e `Int.MAX_VALUE`. | Guardar queda deshabilitado. |

## 8. Arquitectura

- **Datos:** entidades `Equipo` y `Partido`, DAO de equipos y partidos, base de datos Room, repositorios de equipos, partidos y preferencias, y `ArchivoRepositorio`.
- **Contenedor:** `AppContainer` y `AplicacionFootballTracker`.
- **ViewModel:** `InicioViewModel` con `InicioUiState` y `RegistroViewModel` con `RegistroUiState`, con sus factorías. El ViewModel y el UiState del historial corresponden al desarrollo manual.
- **Interfaz:** pantallas de Inicio, Registro e Historial con Compose y navegación mediante `NavHost`.

## 9. Requisitos no funcionales

- Funcionar sin conexión durante el registro, la consulta y la exportación local.
- Usar Kotlin, Jetpack Compose, Material 3, Room con KSP y Preferences DataStore.
- Usar `Flow` para las consultas observables de Room, funciones `suspend` para las escrituras y corrutinas para las operaciones de fichero.
- Centralizar los textos de la interfaz en `strings.xml` y dar una descripción accesible a los botones que solo muestran un icono.
- Mantener legibles los controles y textos en modo claro y oscuro.
- Conservar los datos introducidos en el formulario al girar el dispositivo.

## 10. Pruebas de aceptación

| ID | RF | Qué haces | Qué debe pasar |
|---|---|---|---|
| PA-01 | RF-02, RF-06 | Abres la app con datos limpios. | El selector muestra los rivales importados y las estadísticas están a cero. |
| PA-02 | RF-02 | Cierras y vuelves a abrir la app. | Los rivales aparecen una sola vez. |
| PA-03 | RF-01 | Cambias el nombre del equipo y reabres la app. | Inicio muestra y conserva el nuevo nombre. |
| PA-04 | RF-01 | Intentas cambiar el nombre por un texto formado solo por espacios. | Se conserva el nombre anterior. |
| PA-05 | RF-04 | Pruebas por separado un campo obligatorio vacío, un gol negativo, decimal o superior a `Int.MAX_VALUE` y una fecha futura. | Guardar queda deshabilitado en cada caso. |
| PA-06 | RF-05 | Rellenas el formulario con datos válidos, pulsas Guardar y cancelas D-01. | Se muestra el diálogo y el partido no se guarda. |
| PA-07 | RF-03, RF-04, RF-05, RF-06 | Confirmas una victoria 2-1, un empate 0-0 y una derrota 0-1. | Se guardan tres partidos. Inicio muestra una victoria, un empate, una derrota, dos goles a favor, dos en contra, diferencia 0 y aproximadamente un 33,33 % de victorias. |
| PA-08 | RF-07 | Registras partidos en tres fechas distintas y abres el historial. | Aparecen ordenados de la fecha más reciente a la más antigua. |
| PA-09 | RF-08 | Con una victoria, un empate y una derrota, seleccionas cada filtro y vuelves a Todos. | Cada filtro muestra un único partido del resultado elegido. Todos muestra los tres. |
| PA-10 | RF-07, RF-08 | Abres un historial vacío o eliges un filtro sin coincidencias. | Aparece M-01. |
| PA-11 | RF-09, RF-06 | En el historial editas una victoria 2-1, la cambias a 1-1 y confirmas. | Se actualiza el mismo partido y las estadísticas pasan a contar ese resultado como empate. |
| PA-12 | RF-10, RF-06 | Intentas eliminar un partido, cancelas y después repites y confirmas. | Al cancelar permanece. Al confirmar desaparece y se actualizan las estadísticas. |
| PA-13 | RF-12 | Exportas con varios partidos registrados y abres el fichero elegido. | El CSV contiene todos los partidos con la cabecera y los datos definidos en el apartado 5, incluido el resultado. |
| PA-14 | RF-11 | Seleccionas Claro, Oscuro y Sistema. Cierras y reabres con Oscuro seleccionado. | La interfaz aplica cada opción y conserva Oscuro al reabrir. |
| PA-15 | RF-03, RF-13 | Guardas un partido, cierras la app y vuelves a abrir el formulario. | El partido sigue guardado y el último rival aparece seleccionado para un nuevo registro. |
| PA-16 | RF-03 | Giras el dispositivo con el formulario a medio rellenar. | Los datos introducidos se mantienen. |

## Lista de comprobación final de la especificación

- [x] Tiene los 10 apartados y la tabla de versiones.
- [x] Cada requisito tiene identificador, prioridad y se puede comprobar.
- [x] La funcionalidad hecha a mano está marcada como [A MANO] (RF-07 y RF-08).
- [x] Los RF imprescindibles cubren Room (insertar, leer y borrar), DataStore, ficheros, dos pantallas o más, menú, diálogo de confirmación y validación.
- [x] Cada campo tiene tipo y restricciones; los valores fijos tienen una lista cerrada.
- [x] No se guardan los resultados ni las estadísticas que se pueden calcular.
- [x] Cada dato persistente indica dónde se guarda y por qué; cada fichero, su formato y ubicación.
- [x] Cada diálogo de confirmación tiene una opción para cancelar.
- [x] Hay al menos una prueba por cada RF imprescindible y pruebas de casos límite.
- [x] Se mantiene la arquitectura y las tecnologías trabajadas en clase.
