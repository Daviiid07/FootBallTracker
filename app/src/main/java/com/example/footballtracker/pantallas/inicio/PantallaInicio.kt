package com.example.footballtracker.pantallas.inicio

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.footballtracker.AplicacionFootballTracker
import com.example.footballtracker.R
import com.example.footballtracker.modelo.TemaAplicacion
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    alRegistrarPartido: () -> Unit,
    alVerHistorial: () -> Unit
) {
    val contexto = LocalContext.current.applicationContext as AplicacionFootballTracker
    val fabrica = remember(contexto) {
        InicioViewModelFactory(contexto.appContainer)
    }
    val inicioViewModel: InicioViewModel = viewModel(factory = fabrica)
    val uiState by inicioViewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var menuAbierto by remember { mutableStateOf(false) }

    val lanzadorExportacion = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { destino ->
        if (destino != null) {
            inicioViewModel.exportarHistorial(destino)
        }
    }

    val textoMensaje = when (uiState.mensaje) {
        MensajeInicio.EXPORTACION_CORRECTA -> stringResource(R.string.exportacion_correcta)
        MensajeInicio.ERROR_EXPORTACION -> stringResource(R.string.exportacion_error)
        null -> ""
    }

    LaunchedEffect(uiState.mensaje) {
        if (uiState.mensaje != null) {
            snackbarHostState.showSnackbar(textoMensaje)
            inicioViewModel.mensajeMostrado()
        }
    }

    val nombreMostrado = if (uiState.nombreEquipo.isBlank()) {
        stringResource(R.string.nombre_equipo_por_defecto)
    } else {
        uiState.nombreEquipo
    }

    val estadisticas = uiState.estadisticas
    val porcentajeVictorias = String.format(
        Locale.getDefault(),
        "%.1f %%",
        estadisticas.porcentajeVictorias
    )

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(R.string.titulo_inicio))
                },
                actions = {
                    if (uiState.exportando) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }

                    Box {
                        IconButton(onClick = { menuAbierto = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = stringResource(R.string.accion_mas_opciones)
                            )
                        }

                        DropdownMenu(
                            expanded = menuAbierto,
                            onDismissRequest = { menuAbierto = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_cambiar_nombre)) },
                                onClick = {
                                    menuAbierto = false
                                    inicioViewModel.mostrarDialogoNombre()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_cambiar_tema)) },
                                onClick = {
                                    menuAbierto = false
                                    inicioViewModel.mostrarDialogoTema()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_exportar_historial)) },
                                enabled = !uiState.exportando,
                                onClick = {
                                    menuAbierto = false
                                    lanzadorExportacion.launch("partidos.csv")
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarjetaEquipo(nombre = nombreMostrado)

            Text(
                text = stringResource(R.string.estadisticas_titulo),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            FilaEstadisticas(
                primerTitulo = stringResource(R.string.estadistica_partidos),
                primerValor = estadisticas.partidosJugados.toString(),
                segundoTitulo = stringResource(R.string.estadistica_victorias),
                segundoValor = estadisticas.victorias.toString()
            )
            FilaEstadisticas(
                primerTitulo = stringResource(R.string.estadistica_empates),
                primerValor = estadisticas.empates.toString(),
                segundoTitulo = stringResource(R.string.estadistica_derrotas),
                segundoValor = estadisticas.derrotas.toString()
            )
            FilaEstadisticas(
                primerTitulo = stringResource(R.string.estadistica_goles_favor),
                primerValor = estadisticas.golesFavor.toString(),
                segundoTitulo = stringResource(R.string.estadistica_goles_contra),
                segundoValor = estadisticas.golesContra.toString()
            )
            FilaEstadisticas(
                primerTitulo = stringResource(R.string.estadistica_diferencia_goles),
                primerValor = formatearDiferencia(estadisticas.diferenciaGoles),
                segundoTitulo = stringResource(R.string.estadistica_porcentaje_victorias),
                segundoValor = porcentajeVictorias
            )

            Button(
                onClick = alRegistrarPartido,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.accion_registrar_partido))
            }

            OutlinedButton(
                onClick = alVerHistorial,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.accion_ver_historial))
            }
        }
    }

    if (uiState.dialogoNombreVisible) {
        AlertDialog(
            onDismissRequest = inicioViewModel::ocultarDialogoNombre,
            title = {
                Text(text = stringResource(R.string.cambiar_nombre_equipo))
            },
            text = {
                OutlinedTextField(
                    value = uiState.nombreEquipoEnEdicion,
                    onValueChange = inicioViewModel::actualizarNombreEquipoEnEdicion,
                    label = {
                        Text(text = stringResource(R.string.cambiar_nombre_equipo))
                    },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = inicioViewModel::guardarNombreEquipo,
                    enabled = uiState.nombreEquipoEnEdicion.isNotBlank()
                ) {
                    Text(text = stringResource(R.string.accion_guardar))
                }
            },
            dismissButton = {
                TextButton(onClick = inicioViewModel::ocultarDialogoNombre) {
                    Text(text = stringResource(R.string.accion_cancelar))
                }
            }
        )
    }

    if (uiState.dialogoTemaVisible) {
        AlertDialog(
            onDismissRequest = inicioViewModel::ocultarDialogoTema,
            title = {
                Text(text = stringResource(R.string.titulo_dialogo_tema))
            },
            text = {
                Column {
                    TemaAplicacion.entries.forEach { tema ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    inicioViewModel.guardarTema(tema)
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.tema == tema,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = stringResource(textoTema(tema)))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = inicioViewModel::ocultarDialogoTema) {
                    Text(text = stringResource(R.string.accion_cerrar))
                }
            }
        )
    }
}

@Composable
private fun TarjetaEquipo(nombre: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.icono_futbol),
                fontSize = 40.sp
            )
            Column {
                Text(
                    text = stringResource(R.string.tu_equipo),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FilaEstadisticas(
    primerTitulo: String,
    primerValor: String,
    segundoTitulo: String,
    segundoValor: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TarjetaEstadistica(
            etiqueta = primerTitulo,
            valor = primerValor,
            modifier = Modifier.weight(1f)
        )
        TarjetaEstadistica(
            etiqueta = segundoTitulo,
            valor = segundoValor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TarjetaEstadistica(
    etiqueta: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun textoTema(tema: TemaAplicacion): Int {
    return when (tema) {
        TemaAplicacion.CLARO -> R.string.tema_claro
        TemaAplicacion.OSCURO -> R.string.tema_oscuro
        TemaAplicacion.SISTEMA -> R.string.tema_sistema
    }
}

private fun formatearDiferencia(diferencia: Int): String {
    return if (diferencia > 0) {
        "+$diferencia"
    } else {
        diferencia.toString()
    }
}
