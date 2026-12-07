package com.example.footballtracker.pantallas.inicio

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.footballtracker.AppContainer
import com.example.footballtracker.datos.preferencias.PreferenciasRepositorio
import com.example.footballtracker.modelo.TemaAplicacion
import com.example.footballtracker.repositorio.ArchivoRepositorio
import com.example.footballtracker.repositorio.PartidoRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InicioViewModel(
    private val preferenciasRepositorio: PreferenciasRepositorio,
    private val partidoRepositorio: PartidoRepositorio,
    private val archivoRepositorio: ArchivoRepositorio
) : ViewModel() {

    private val _uiState = MutableStateFlow(InicioUiState())
    val uiState: StateFlow<InicioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                preferenciasRepositorio.nombreEquipo,
                preferenciasRepositorio.tema,
                partidoRepositorio.observarEstadisticas()
            ) { nombre, tema, estadisticas ->
                Triple(nombre, tema, estadisticas)
            }.collect { (nombre, tema, estadisticas) ->
                _uiState.update { estado ->
                    estado.copy(
                        nombreEquipo = nombre,
                        tema = tema,
                        estadisticas = estadisticas
                    )
                }
            }
        }
    }

    fun mostrarDialogoNombre() {
        _uiState.update { estado ->
            estado.copy(
                dialogoNombreVisible = true,
                nombreEquipoEnEdicion = estado.nombreEquipo
            )
        }
    }

    fun ocultarDialogoNombre() {
        _uiState.update { estado ->
            estado.copy(dialogoNombreVisible = false)
        }
    }

    fun actualizarNombreEquipoEnEdicion(nombre: String) {
        _uiState.update { estado ->
            estado.copy(nombreEquipoEnEdicion = nombre)
        }
    }

    fun guardarNombreEquipo() {
        val nombre = _uiState.value.nombreEquipoEnEdicion.trim()
        if (nombre.isEmpty()) {
            return
        }

        _uiState.update { estado ->
            estado.copy(
                nombreEquipo = nombre,
                dialogoNombreVisible = false
            )
        }

        viewModelScope.launch {
            preferenciasRepositorio.guardarNombreEquipo(nombre)
        }
    }

    fun mostrarDialogoTema() {
        _uiState.update { estado ->
            estado.copy(dialogoTemaVisible = true)
        }
    }

    fun ocultarDialogoTema() {
        _uiState.update { estado ->
            estado.copy(dialogoTemaVisible = false)
        }
    }

    fun guardarTema(tema: TemaAplicacion) {
        _uiState.update { estado ->
            estado.copy(
                tema = tema,
                dialogoTemaVisible = false
            )
        }

        viewModelScope.launch {
            preferenciasRepositorio.guardarTema(tema)
        }
    }

    fun exportarHistorial(destino: Uri) {
        if (_uiState.value.exportando) {
            return
        }

        viewModelScope.launch {
            _uiState.update { estado ->
                estado.copy(exportando = true)
            }

            try {
                archivoRepositorio.exportarPartidos(destino)
                _uiState.update { estado ->
                    estado.copy(
                        exportando = false,
                        mensaje = MensajeInicio.EXPORTACION_CORRECTA
                    )
                }
            } catch (error: Exception) {
                _uiState.update { estado ->
                    estado.copy(
                        exportando = false,
                        mensaje = MensajeInicio.ERROR_EXPORTACION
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

class InicioViewModelFactory(appContainer: AppContainer) : ViewModelProvider.Factory {

    private val preferenciasRepositorio = appContainer.preferenciasRepositorio
    private val partidoRepositorio = appContainer.partidoRepositorio
    private val archivoRepositorio = appContainer.archivoRepositorio

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InicioViewModel::class.java)) {
            return InicioViewModel(
                preferenciasRepositorio = preferenciasRepositorio,
                partidoRepositorio = partidoRepositorio,
                archivoRepositorio = archivoRepositorio
            ) as T
        }

        throw IllegalArgumentException("ViewModel no soportado: ${modelClass.name}")
    }
}
