package com.example.footballtracker.pantallas.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.footballtracker.AppContainer
import com.example.footballtracker.datos.local.Partido
import com.example.footballtracker.datos.preferencias.PreferenciasRepositorio
import com.example.footballtracker.repositorio.EquipoRepositorio
import com.example.footballtracker.repositorio.PartidoRepositorio
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistroViewModel(
    private val equipoRepositorio: EquipoRepositorio,
    private val partidoRepositorio: PartidoRepositorio,
    private val preferenciasRepositorio: PreferenciasRepositorio
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    private val canalEventos = Channel<EventoRegistro>(Channel.BUFFERED)
    val eventos = canalEventos.receiveAsFlow()

    init {
        viewModelScope.launch {
            equipoRepositorio.observarEquipos().collect { equipos ->
                _uiState.update { estado ->
                    estado.copy(equipos = equipos)
                }
            }
        }

        viewModelScope.launch {
            val ultimoRivalId = preferenciasRepositorio.ultimoRivalId.first()
            if (ultimoRivalId != null) {
                _uiState.update { estado ->
                    if (estado.equipoRivalId == null) {
                        estado.copy(equipoRivalId = ultimoRivalId)
                    } else {
                        estado
                    }
                }
            }
        }
    }

    fun seleccionarRival(id: Int) {
        _uiState.update { estado ->
            estado.copy(equipoRivalId = id)
        }

        viewModelScope.launch {
            preferenciasRepositorio.guardarUltimoRivalId(id)
        }
    }

    fun seleccionarFecha(fecha: Long) {
        _uiState.update { estado ->
            estado.copy(fecha = fecha)
        }
    }

    fun seleccionarCondicion(esLocal: Boolean) {
        _uiState.update { estado ->
            estado.copy(esLocal = esLocal)
        }
    }

    fun actualizarGolesFavor(valor: String) {
        _uiState.update { estado ->
            estado.copy(golesFavor = valor)
        }
    }

    fun actualizarGolesContra(valor: String) {
        _uiState.update { estado ->
            estado.copy(golesContra = valor)
        }
    }

    fun mostrarConfirmacion() {
        if (_uiState.value.puedeGuardar) {
            _uiState.update { estado ->
                estado.copy(dialogoConfirmacionVisible = true)
            }
        }
    }

    fun ocultarConfirmacion() {
        _uiState.update { estado ->
            estado.copy(dialogoConfirmacionVisible = false)
        }
    }

    fun confirmarGuardado() {
        val estado = _uiState.value
        if (!estado.puedeGuardar || estado.guardando) {
            return
        }

        val partido = Partido(
            equipoRivalId = estado.equipoRivalId ?: return,
            fecha = estado.fecha ?: return,
            esLocal = estado.esLocal,
            golesFavor = estado.golesFavorNumero ?: return,
            golesContra = estado.golesContraNumero ?: return
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    guardando = true,
                    dialogoConfirmacionVisible = false
                )
            }

            try {
                partidoRepositorio.insertarPartido(partido)
                preferenciasRepositorio.guardarUltimoRivalId(partido.equipoRivalId)
                canalEventos.send(EventoRegistro.PARTIDO_GUARDADO)
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        guardando = false,
                        mensaje = MensajeRegistro.ERROR_GUARDADO
                    )
                }
            }
        }
    }

    fun mensajeMostrado() {
        _uiState.update { estado ->
            estado.copy(mensaje = null)
        }
    }
}

enum class EventoRegistro {
    PARTIDO_GUARDADO
}

class RegistroViewModelFactory(appContainer: AppContainer) : ViewModelProvider.Factory {

    private val equipoRepositorio = appContainer.equipoRepositorio
    private val partidoRepositorio = appContainer.partidoRepositorio
    private val preferenciasRepositorio = appContainer.preferenciasRepositorio

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RegistroViewModel::class.java)) {
            return RegistroViewModel(
                equipoRepositorio = equipoRepositorio,
                partidoRepositorio = partidoRepositorio,
                preferenciasRepositorio = preferenciasRepositorio
            ) as T
        }

        throw IllegalArgumentException("ViewModel no soportado: ${modelClass.name}")
    }
}
