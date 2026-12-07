package com.example.footballtracker.pantallas.inicio

import com.example.footballtracker.modelo.EstadisticasEquipo
import com.example.footballtracker.modelo.TemaAplicacion

data class InicioUiState(
    val nombreEquipo: String = "",
    val estadisticas: EstadisticasEquipo = EstadisticasEquipo(),
    val tema: TemaAplicacion = TemaAplicacion.SISTEMA,
    val dialogoNombreVisible: Boolean = false,
    val nombreEquipoEnEdicion: String = "",
    val dialogoTemaVisible: Boolean = false,
    val exportando: Boolean = false,
    val mensaje: MensajeInicio? = null
)

enum class MensajeInicio {
    EXPORTACION_CORRECTA,
    ERROR_EXPORTACION
}
