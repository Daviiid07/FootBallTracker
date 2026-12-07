package com.example.footballtracker

import android.content.Context
import androidx.room.Room
import com.example.footballtracker.datos.local.BaseDatosFootballTracker
import com.example.footballtracker.datos.preferencias.PreferenciasRepositorio
import com.example.footballtracker.repositorio.ArchivoRepositorio
import com.example.footballtracker.repositorio.EquipoRepositorio
import com.example.footballtracker.repositorio.PartidoRepositorio
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {

    private val contexto = context.applicationContext

    private val baseDatos = Room.databaseBuilder(
        contexto,
        BaseDatosFootballTracker::class.java,
        "footballtracker.db"
    ).build()

    private val alcanceAplicacion = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val equipoRepositorio = EquipoRepositorio(baseDatos.equipoDao(), contexto)

    val partidoRepositorio = PartidoRepositorio(baseDatos.partidoDao())

    val preferenciasRepositorio = PreferenciasRepositorio(contexto)

    val archivoRepositorio = ArchivoRepositorio(contexto, partidoRepositorio)

    fun inicializarDatos() {
        alcanceAplicacion.launch {
            equipoRepositorio.importarEquiposSiEsNecesario()
        }
    }
}
