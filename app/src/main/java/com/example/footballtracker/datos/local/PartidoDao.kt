package com.example.footballtracker.datos.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PartidoDao {

    @Query(
        """
        SELECT p.*, e.nombre AS nombreEquipoRival
        FROM partidos p
        INNER JOIN equipos e ON e.id = p.equipoRivalId
        ORDER BY p.fecha DESC, p.id
        """
    )
    fun observarPartidosConEquipo(): Flow<List<PartidoConEquipo>>

    @Query(
        """
        SELECT p.*, e.nombre AS nombreEquipoRival
        FROM partidos p
        INNER JOIN equipos e ON e.id = p.equipoRivalId
        """
    )
    suspend fun obtenerPartidosConEquipo(): List<PartidoConEquipo>

    @Query("SELECT * FROM partidos WHERE id = :id")
    suspend fun obtenerPartido(id: Int): Partido?

    @Insert
    suspend fun insertarPartido(partido: Partido): Long

    @Update
    suspend fun actualizarPartido(partido: Partido)

    @Query("DELETE FROM partidos WHERE id = :id")
    suspend fun eliminarPartido(id: Int)
}
