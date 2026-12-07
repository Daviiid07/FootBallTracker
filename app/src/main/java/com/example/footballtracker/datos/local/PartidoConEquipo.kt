package com.example.footballtracker.datos.local

import androidx.room.ColumnInfo
import androidx.room.Embedded

data class PartidoConEquipo(
    @Embedded val partido: Partido,
    @ColumnInfo(name = "nombreEquipoRival") val nombreEquipoRival: String
)
