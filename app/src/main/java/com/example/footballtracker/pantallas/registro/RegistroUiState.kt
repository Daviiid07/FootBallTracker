package com.example.footballtracker.pantallas.registro

import com.example.footballtracker.datos.local.Equipo
import com.example.footballtracker.modelo.ResultadoPartido
import com.example.footballtracker.modelo.resultadoPartido
import java.util.Calendar
import java.util.TimeZone

data class RegistroUiState(
    val partidoId: Int? = null,
    val equipos: List<Equipo> = emptyList(),
    val equipoRivalId: Int? = null,
    val fecha: Long? = null,
    val esLocal: Boolean = true,
    val golesFavor: String = "",
    val golesContra: String = "",
    val cargando: Boolean = false,
    val dialogoConfirmacionVisible: Boolean = false,
    val guardando: Boolean = false,
    val mensaje: MensajeRegistro? = null
) {

    val esEdicion: Boolean
        get() = partidoId != null

    val equipoRival: Equipo?
        get() = equipos.firstOrNull { equipo -> equipo.id == equipoRivalId }

    val golesFavorNumero: Int?
        get() = golesFavor.toIntOrNull()?.takeIf { goles -> goles >= 0 }

    val golesContraNumero: Int?
        get() = golesContra.toIntOrNull()?.takeIf { goles -> goles >= 0 }

    val fechaValida: Boolean
        get() = fecha != null && !esFechaFutura(fecha)

    val resultado: ResultadoPartido?
        get() {
            val favor = golesFavorNumero ?: return null
            val contra = golesContraNumero ?: return null
            return resultadoPartido(favor, contra)
        }

    val puedeGuardar: Boolean
        get() = !cargando &&
            equipoRivalId != null &&
            fechaValida &&
            golesFavorNumero != null &&
            golesContraNumero != null
}

enum class MensajeRegistro {
    ERROR_GUARDADO,
    ERROR_CARGA
}

internal fun esFechaFutura(fecha: Long): Boolean {
    val seleccionada = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = fecha
    }
    val hoy = Calendar.getInstance()

    return if (seleccionada.get(Calendar.YEAR) != hoy.get(Calendar.YEAR)) {
        seleccionada.get(Calendar.YEAR) > hoy.get(Calendar.YEAR)
    } else {
        seleccionada.get(Calendar.DAY_OF_YEAR) > hoy.get(Calendar.DAY_OF_YEAR)
    }
}
