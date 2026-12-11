package com.example.footballtracker.pantallas.historial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.footballtracker.AplicacionFootballTracker
import com.example.footballtracker.R
import com.example.footballtracker.datos.local.Partido
import com.example.footballtracker.datos.local.PartidoConEquipo
import com.example.footballtracker.modelo.ResultadoPartido
import com.example.footballtracker.modelo.resultado
import com.example.footballtracker.pantallas.inicio.InicioViewModel
import com.example.footballtracker.pantallas.inicio.InicioViewModelFactory
import com.example.footballtracker.ui.theme.FootballTrackerTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaHistorial(
    alVolver: () -> Unit,
    alCambiarFiltro: (ResultadoPartido?) -> Unit = {},
    alEditar: (Int) -> Unit = {},
    alEliminar: (Int) -> Unit = {}
) {
    val contexto = LocalContext.current.applicationContext as AplicacionFootballTracker
    val fabrica = remember(contexto) {
        HistorialViewModelFactory(contexto.appContainer)
    }
    val historialViewModel: HistorialViewModel = viewModel(factory = fabrica)
    val uiState by historialViewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(R.string.titulo_historial))
                },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.accion_volver)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            FiltrosHistorial(
                filtroSeleccionado = uiState.filtroSeleccionado,
                alCambiarFiltro = alCambiarFiltro
            )

            if (uiState.partidos.isEmpty()) {
                MensajeHistorialVacio()
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.partidos, key = { it.partido.id }) { partidoConEquipo ->
                        TarjetaPartido(
                            partidoConEquipo = partidoConEquipo,
                            alEditar = { alEditar(partidoConEquipo.partido.id) },
                            alEliminar = { alEliminar(partidoConEquipo.partido.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FiltrosHistorial(
    filtroSeleccionado: ResultadoPartido?,
    alCambiarFiltro: (ResultadoPartido?) -> Unit
) {
    // null significa "Todos"
    val opciones = listOf(
        null,
        ResultadoPartido.VICTORIA,
        ResultadoPartido.EMPATE,
        ResultadoPartido.DERROTA
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(opciones) { opcion ->
            FilterChip(
                selected = filtroSeleccionado == opcion,
                onClick = { alCambiarFiltro(opcion) },
                label = { Text(text = textoFiltro(opcion)) }
            )
        }
    }
}

@Composable
private fun TarjetaPartido(
    partidoConEquipo: PartidoConEquipo,
    alEditar: () -> Unit,
    alEliminar: () -> Unit
) {
    val partido = partidoConEquipo.partido
    val resultado = partido.resultado()
    val condicion = if (partido.esLocal) {
        stringResource(R.string.local)
    } else {
        stringResource(R.string.visitante)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colorResultado(resultado))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = partidoConEquipo.nombreEquipoRival,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${formatearFecha(partido.fecha)} · $condicion",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${partido.golesFavor} - ${partido.golesContra}",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = textoFiltro(resultado),
                    style = MaterialTheme.typography.labelMedium
                )
            }

            IconButton(onClick = alEditar) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.accion_editar)
                )
            }
            IconButton(onClick = alEliminar) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.accion_eliminar)
                )
            }
        }
    }
}

@Composable
private fun MensajeHistorialVacio() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.historial_vacio),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun colorResultado(resultado: ResultadoPartido) = when (resultado) {
    ResultadoPartido.VICTORIA -> MaterialTheme.colorScheme.primaryContainer
    ResultadoPartido.EMPATE -> MaterialTheme.colorScheme.secondaryContainer
    ResultadoPartido.DERROTA -> MaterialTheme.colorScheme.errorContainer
}

@Composable
private fun textoFiltro(resultado: ResultadoPartido?): String {
    return when (resultado) {
        null -> stringResource(R.string.filtro_todos)
        ResultadoPartido.VICTORIA -> stringResource(R.string.resultado_victoria)
        ResultadoPartido.EMPATE -> stringResource(R.string.resultado_empate)
        ResultadoPartido.DERROTA -> stringResource(R.string.resultado_derrota)
    }
}

private fun formatearFecha(fecha: Long): String {
    val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formato.format(Date(fecha))
}

@Preview(showBackground = true)
@Composable
private fun VistaPreviaHistorial() {
    val ahora = System.currentTimeMillis()
    val dia = 24L * 60 * 60 * 1000

    FootballTrackerTheme(darkTheme = false) {
        PantallaHistorial(
            alVolver = {},
        )
    }
}