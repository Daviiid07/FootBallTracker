package com.example.footballtracker.modelo

import com.example.footballtracker.datos.local.Partido

enum class ResultadoPartido {
    VICTORIA,
    EMPATE,
    DERROTA
}

fun Partido.resultado(): ResultadoPartido = when {
    golesFavor > golesContra -> ResultadoPartido.VICTORIA
    golesFavor < golesContra -> ResultadoPartido.DERROTA
    else -> ResultadoPartido.EMPATE
}
