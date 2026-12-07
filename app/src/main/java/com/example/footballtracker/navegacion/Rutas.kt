package com.example.footballtracker.navegacion

object Rutas {
    const val INICIO = "inicio"
    const val REGISTRO = "registro?partidoId={partidoId}"
    const val HISTORIAL = "historial"
    const val ARGUMENTO_PARTIDO_ID = "partidoId"

    fun registro(partidoId: Int? = null): String {
        return if (partidoId == null) {
            "registro"
        } else {
            "registro?partidoId=$partidoId"
        }
    }
}
