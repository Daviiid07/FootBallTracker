package com.example.footballtracker.pantallas.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.footballtracker.AppContainer
import com.example.footballtracker.datos.local.PartidoConEquipo
import com.example.footballtracker.datos.preferencias.PreferenciasRepositorio
import com.example.footballtracker.modelo.ResultadoPartido
import com.example.footballtracker.modelo.resultado
import com.example.footballtracker.pantallas.inicio.InicioUiState
import com.example.footballtracker.pantallas.inicio.InicioViewModel
import com.example.footballtracker.repositorio.ArchivoRepositorio
import com.example.footballtracker.repositorio.PartidoRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HistorialViewModel(
    private val partidoRepositorio: PartidoRepositorio
) : ViewModel() {
    private val _uiState = MutableStateFlow(HistorialUiState())
    val uiState: StateFlow<HistorialUiState> = _uiState.asStateFlow()

    private var ultimaListaPartidos: List<PartidoConEquipo> = emptyList()

    init {
        viewModelScope.launch {
            partidoRepositorio.observarPartidosConEquipo() .collect { listaPartidos ->
                ultimaListaPartidos = listaPartidos

                _uiState.update { estado ->
                    estado.copy(
                        partidos = filtrarListaPartidos(
                            ultimaListaPartidos,
                            estado.filtroSeleccionado
                        )
                    )
                }
            }
        }
    }

    private fun filtrarListaPartidos(
        listaPartidos: List<PartidoConEquipo>,
        filtro: ResultadoPartido?
    ): List<PartidoConEquipo> {
        if (filtro != null){
            return listaPartidos.filter { partidoConEquipo ->
                partidoConEquipo.partido.resultado() == filtro
            }
        }

        return listaPartidos
    }

    fun cambiarFiltro(nuevoFiltro: ResultadoPartido?) {
        _uiState.update { estado ->
            estado.copy(
                filtroSeleccionado = nuevoFiltro,
                partidos = filtrarListaPartidos(ultimaListaPartidos, nuevoFiltro)
            )
        }
    }
}

class HistorialViewModelFactory(appContainer: AppContainer) : ViewModelProvider.Factory {
    private val partidoRepositorio = appContainer.partidoRepositorio


    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistorialViewModel::class.java)) {
            return HistorialViewModel(
                partidoRepositorio = partidoRepositorio
            ) as T
        }

        throw IllegalArgumentException("ViewModel no soportado: ${modelClass.name}")
    }
}
