package com.example.footballtracker.datos.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Equipo::class, Partido::class],
    version = 1,
    exportSchema = false
)
abstract class BaseDatosFootballTracker : RoomDatabase() {

    abstract fun equipoDao(): EquipoDao

    abstract fun partidoDao(): PartidoDao
}
