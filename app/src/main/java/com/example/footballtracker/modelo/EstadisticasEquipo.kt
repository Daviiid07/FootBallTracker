package com.example.footballtracker.modelo

data class EstadisticasEquipo(
    val partidosJugados: Int = 0,
    val victorias: Int = 0,
    val empates: Int = 0,
    val derrotas: Int = 0,
    val golesFavor: Int = 0,
    val golesContra: Int = 0,
    val diferenciaGoles: Int = 0,
    val porcentajeVictorias: Double = 0.0
)
