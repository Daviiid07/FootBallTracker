package com.example.footballtracker.datos.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equipos")
data class Equipo(
    @PrimaryKey val id: Int,
    val nombre: String
)
