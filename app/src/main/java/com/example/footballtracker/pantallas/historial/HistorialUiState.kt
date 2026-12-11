package com.example.footballtracker.pantallas.historial

import com.example.footballtracker.datos.local.PartidoConEquipo
import com.example.footballtracker.modelo.ResultadoPartido

data class HistorialUiState(
    val partidos: List<PartidoConEquipo> = emptyList(),
    val filtroSeleccionado: ResultadoPartido? = null
)
