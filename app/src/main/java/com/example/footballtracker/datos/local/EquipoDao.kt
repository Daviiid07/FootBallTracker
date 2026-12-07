package com.example.footballtracker.datos.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipoDao {

    @Query("SELECT * FROM equipos")
    fun observarEquipos(): Flow<List<Equipo>>

    @Query("SELECT COUNT(*) FROM equipos")
    suspend fun contarEquipos(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarEquipos(equipos: List<Equipo>)
}
