package com.example.footballtracker.repositorio

import android.content.Context
import android.net.Uri
import com.example.footballtracker.modelo.resultado
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ArchivoRepositorio(
    private val context: Context,
    private val partidoRepositorio: PartidoRepositorio
) {

    suspend fun exportarPartidos(destino: Uri) = withContext(Dispatchers.IO) {
        val partidos = partidoRepositorio.obtenerPartidosConEquipo()
        val formatoFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        val salida = context.contentResolver.openOutputStream(destino)
            ?: throw IOException("No se pudo abrir el fichero de destino")

        salida.bufferedWriter().use { escritor ->
            escritor.write("id;equipoRival;fecha;esLocal;golesFavor;golesContra;resultado")
            escritor.newLine()

            partidos.forEach { partidoConEquipo ->
                val partido = partidoConEquipo.partido
                val campos = listOf(
                    partido.id.toString(),
                    escaparCampo(partidoConEquipo.nombreEquipoRival),
                    formatoFecha.format(Date(partido.fecha)),
                    if (partido.esLocal) "Local" else "Visitante",
                    partido.golesFavor.toString(),
                    partido.golesContra.toString(),
                    partido.resultado().name
                )
                escritor.write(campos.joinToString(";"))
                escritor.newLine()
            }
        }
    }

    private fun escaparCampo(valor: String): String {
        val necesitaComillas = valor.any { caracter ->
            caracter == ';' || caracter == '"' || caracter == '\n' || caracter == '\r'
        }

        return if (necesitaComillas) {
            "\"${valor.replace("\"", "\"\"")}\""
        } else {
            valor
        }
    }
}
