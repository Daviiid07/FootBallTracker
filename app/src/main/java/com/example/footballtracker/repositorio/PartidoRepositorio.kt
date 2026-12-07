package com.example.footballtracker.repositorio

import com.example.footballtracker.datos.local.Partido
import com.example.footballtracker.datos.local.PartidoConEquipo
import com.example.footballtracker.datos.local.PartidoDao
import com.example.footballtracker.modelo.EstadisticasEquipo
import com.example.footballtracker.modelo.ResultadoPartido
import com.example.footballtracker.modelo.resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PartidoRepositorio(private val partidoDao: PartidoDao) {

    fun observarPartidosConEquipo(): Flow<List<PartidoConEquipo>> {
        return partidoDao.observarPartidosConEquipo()
    }

    suspend fun obtenerPartidosConEquipo(): List<PartidoConEquipo> {
        return partidoDao.obtenerPartidosConEquipo()
    }

    suspend fun obtenerPartido(id: Int): Partido? {
        return partidoDao.obtenerPartido(id)
    }

    suspend fun insertarPartido(partido: Partido): Long {
        return partidoDao.insertarPartido(partido)
    }

    suspend fun actualizarPartido(partido: Partido) {
        partidoDao.actualizarPartido(partido)
    }

    suspend fun eliminarPartido(id: Int) {
        partidoDao.eliminarPartido(id)
    }

    fun observarEstadisticas(): Flow<EstadisticasEquipo> {
        return partidoDao.observarPartidosConEquipo().map { partidos ->
            calcularEstadisticas(partidos.map { it.partido })
        }
    }

    private fun calcularEstadisticas(partidos: List<Partido>): EstadisticasEquipo {
        var victorias = 0
        var empates = 0
        var derrotas = 0
        var golesFavor = 0
        var golesContra = 0

        partidos.forEach { partido ->
            golesFavor += partido.golesFavor
            golesContra += partido.golesContra

            when (partido.resultado()) {
                ResultadoPartido.VICTORIA -> victorias++
                ResultadoPartido.EMPATE -> empates++
                ResultadoPartido.DERROTA -> derrotas++
            }
        }

        val partidosJugados = partidos.size
        val porcentajeVictorias = if (partidosJugados == 0) {
            0.0
        } else {
            victorias * 100.0 / partidosJugados
        }

        return EstadisticasEquipo(
            partidosJugados = partidosJugados,
            victorias = victorias,
            empates = empates,
            derrotas = derrotas,
            golesFavor = golesFavor,
            golesContra = golesContra,
            diferenciaGoles = golesFavor - golesContra,
            porcentajeVictorias = porcentajeVictorias
        )
    }
}
