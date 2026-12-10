# AGENTS.md

## Proyecto

- Aplicación Android Football Tracker desarrollada con Kotlin y Jetpack Compose (Material 3).
- Módulo único `:app` y paquete `com.example.footballtracker`.
- El fichero `ESPECIFICACION.md` contiene los requisitos funcionales y técnicos del proyecto y debe utilizarse como referencia principal.
- El fichero `MANUAL.md` documenta el proceso de desarrollo realizado por el alumno. No inventar información, resultados ni evidencias.

## Restricción: funcionalidad manual

Los requisitos RF-07 y RF-08 de `ESPECIFICACION.md` (antiguas funcionalidades 6 y 7), correspondientes a la visualización, ordenación y filtrado del historial de partidos, serán desarrollados manualmente por el alumno sin ayuda de inteligencia artificial.

- No implementar el ViewModel del historial.
- No implementar su UiState.
- No implementar la interfaz definitiva del historial.
- No implementar la lógica de ordenación ni de filtrado del historial.
- No integrar las acciones de edición y eliminación en la pantalla definitiva del historial; esa integración corresponde al alumno. El acceso a datos, la edición mediante el formulario y el diálogo reutilizable ya están preparados.
- Preparar únicamente los métodos de acceso a datos, los repositorios y una pantalla provisional que permita la navegación.

## Comandos de compilación y pruebas (Windows PowerShell)

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
.\gradlew.bat test
.\gradlew.bat test --tests "com.example.footballtracker.ExampleUnitTest"
.\gradlew.bat connectedAndroidTest
```

- Gradle Wrapper 9.5.0.
- AGP 9.3.3.
- Kotlin 2.2.10.
- compileSdk y targetSdk 37.
- minSdk 24.
- Java 11.

## Dependencias y configuración

- Gestionar las versiones de las dependencias y plugins desde `gradle/libs.versions.toml`.
- Referenciar las dependencias mediante `libs` en `app/build.gradle.kts`.
- Mantener los repositorios centralizados en `settings.gradle.kts`.
- No añadir repositorios en los ficheros de configuración de los módulos.
- Configurar las dependencias necesarias para Room, DataStore, Navigation y ViewModel.
- Configurar KSP para Room con una versión compatible con el proyecto.
- Evitar dependencias innecesarias.

## Arquitectura

- Entidades `Equipo` y `Partido` relacionadas mediante una clave foránea.
- Lecturas de Room mediante `Flow` y escrituras mediante funciones `suspend`.
- Repositorios y `AppContainer`.
- Un ViewModel por pantalla con UiState y factoría.
- Navegación mediante NavHost.
- Preferences DataStore para el nombre del equipo, el último rival seleccionado y el tema de la aplicación.
- Importación inicial de equipos desde `res/raw/equipos.csv`, evitando duplicados.
- Exportación del historial a `partidos.csv`.
- Lectura y escritura de ficheros fuera del hilo principal.
- Calcular resultados y estadísticas sin almacenar datos redundantes.
- Textos de la interfaz en `strings.xml`.
- Compatibilidad con el modo claro y oscuro.
- Respetar la arquitectura trabajada en clase, sin añadir capas innecesarias.

## Normas de desarrollo

- Responder siempre en castellano.
- Utilizar nombres descriptivos en castellano para las clases, métodos y variables propios del proyecto, respetando las convenciones de Kotlin y Android.
- Mantener el código sencillo, legible y adecuado al nivel de segundo de DAM.
- Seguir el plan de implementación aprobado por el alumno.
- Implementar únicamente el paso solicitado, sin adelantarse a los siguientes.
- Preguntar al alumno cuando existan dudas sobre los requisitos.
- No añadir funcionalidades que no estén recogidas en la especificación.
- No modificar ficheros que no estén relacionados con la tarea solicitada.
- Comprobar la compilación después de los cambios e informar de los errores encontrados.
- Explicar brevemente los cambios realizados y los ficheros afectados.
- No realizar commits ni subir cambios a GitHub sin autorización del alumno.
- No incluir contraseñas, tokens, datos personales ni rutas absolutas del equipo en los ficheros del proyecto.
