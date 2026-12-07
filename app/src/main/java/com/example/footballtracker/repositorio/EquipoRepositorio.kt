package com.example.footballtracker.repositorio

import android.content.Context
import com.example.footballtracker.R
import com.example.footballtracker.datos.local.Equipo
import com.example.footballtracker.datos.local.EquipoDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class EquipoRepositorio(
    private val equipoDao: EquipoDao,
    private val context: Context
) {

    fun observarEquipos(): Flow<List<Equipo>> = equipoDao.observarEquipos()

    suspend fun importarEquiposSiEsNecesario() = withContext(Dispatchers.IO) {
        if (equipoDao.contarEquipos() > 0) {
            return@withContext
        }

        val equipos = leerEquiposDesdeCsv()
        if (equipos.isNotEmpty()) {
            equipoDao.insertarEquipos(equipos)
        }
    }

    private fun leerEquiposDesdeCsv(): List<Equipo> {
        return context.resources.openRawResource(R.raw.equipos)
            .bufferedReader()
            .useLines { lineas ->
                lineas.mapNotNull { linea ->
                    val partes = linea.removePrefix("\uFEFF").trim().split(";", limit = 2)
                    if (partes.size != 2) {
                        return@mapNotNull null
                    }

                    val id = partes[0].trim().toIntOrNull() ?: return@mapNotNull null
                    val nombre = partes[1].trim()
                    if (nombre.isEmpty()) null else Equipo(id, nombre)
                }.toList()
            }
    }
}
