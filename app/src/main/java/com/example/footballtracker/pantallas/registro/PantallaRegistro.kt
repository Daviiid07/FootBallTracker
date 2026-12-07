package com.example.footballtracker.pantallas.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.footballtracker.AplicacionFootballTracker
import com.example.footballtracker.R
import com.example.footballtracker.modelo.ResultadoPartido
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistro(
    partidoId: Int? = null,
    alVolver: () -> Unit
) {
    val contexto = LocalContext.current.applicationContext as AplicacionFootballTracker
    val fabrica = remember(contexto, partidoId) {
        RegistroViewModelFactory(contexto.appContainer, partidoId)
    }
    val registroViewModel: RegistroViewModel = viewModel(factory = fabrica)
    val uiState by registroViewModel.uiState.collectAsStateWithLifecycle()

    val tituloPantalla = if (uiState.esEdicion) {
        stringResource(R.string.titulo_editar_partido)
    } else {
        stringResource(R.string.titulo_registro)
    }
    val textoGuardar = if (uiState.esEdicion) {
        stringResource(R.string.accion_guardar_cambios)
    } else {
        stringResource(R.string.accion_guardar_partido)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var menuRivalAbierto by remember { mutableStateOf(false) }
    var mostrarSelectorFecha by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        registroViewModel.eventos.collect { evento ->
            when (evento) {
                EventoRegistro.PARTIDO_GUARDADO -> alVolver()
            }
        }
    }

    val textoErrorGuardado = stringResource(R.string.registro_error_guardado)
    val textoErrorCarga = stringResource(R.string.registro_error_carga)
    LaunchedEffect(uiState.mensaje) {
        val mensaje = uiState.mensaje
        if (mensaje != null) {
            val textoError = when (mensaje) {
                MensajeRegistro.ERROR_GUARDADO -> textoErrorGuardado
                MensajeRegistro.ERROR_CARGA -> textoErrorCarga
            }
            snackbarHostState.showSnackbar(textoError)
            registroViewModel.mensajeMostrado()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(text = tituloPantalla)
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
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState.cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.datos_partido),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Box {
                        OutlinedButton(
                            onClick = { menuRivalAbierto = true },
                            enabled = uiState.equipos.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when {
                                        uiState.equipoRival != null -> uiState.equipoRival?.nombre.orEmpty()
                                        uiState.equipos.isEmpty() -> stringResource(R.string.cargando_equipos)
                                        else -> stringResource(R.string.seleccionar_rival)
                                    },
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Start
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = menuRivalAbierto,
                            onDismissRequest = { menuRivalAbierto = false }
                        ) {
                            uiState.equipos.forEach { equipo ->
                                DropdownMenuItem(
                                    text = { Text(text = equipo.nombre) },
                                    onClick = {
                                        menuRivalAbierto = false
                                        registroViewModel.seleccionarRival(equipo.id)
                                    }
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { mostrarSelectorFecha = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.fecha?.let { fecha ->
                                formatearFecha(fecha)
                            } ?: stringResource(R.string.seleccionar_fecha),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Start
                        )
                    }

                    if (uiState.fecha != null && !uiState.fechaValida) {
                        Text(
                            text = stringResource(R.string.error_fecha_futura),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Text(
                        text = stringResource(R.string.condicion_partido),
                        style = MaterialTheme.typography.labelLarge
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilterChip(
                            selected = uiState.esLocal,
                            onClick = { registroViewModel.seleccionarCondicion(true) },
                            label = { Text(stringResource(R.string.local)) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = !uiState.esLocal,
                            onClick = { registroViewModel.seleccionarCondicion(false) },
                            label = { Text(stringResource(R.string.visitante)) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CampoGoles(
                            valor = uiState.golesFavor,
                            etiqueta = stringResource(R.string.goles_favor),
                            onValorChange = registroViewModel::actualizarGolesFavor,
                            modifier = Modifier.weight(1f)
                        )
                        CampoGoles(
                            valor = uiState.golesContra,
                            etiqueta = stringResource(R.string.goles_contra),
                            onValorChange = registroViewModel::actualizarGolesContra,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            val resultado = uiState.resultado
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = when (resultado) {
                        ResultadoPartido.VICTORIA -> MaterialTheme.colorScheme.primaryContainer
                        ResultadoPartido.EMPATE -> MaterialTheme.colorScheme.secondaryContainer
                        ResultadoPartido.DERROTA -> MaterialTheme.colorScheme.errorContainer
                        null -> MaterialTheme.colorScheme.surfaceVariant
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.resultado),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = textoResultado(resultado),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Button(
                onClick = registroViewModel::mostrarConfirmacion,
                enabled = uiState.puedeGuardar && !uiState.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = textoGuardar)
            }
        }
    }

    if (mostrarSelectorFecha) {
        val estadoFecha = rememberDatePickerState(
            initialSelectedDateMillis = uiState.fecha,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return !esFechaFutura(utcTimeMillis)
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year <= Calendar.getInstance().get(Calendar.YEAR)
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { mostrarSelectorFecha = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        estadoFecha.selectedDateMillis?.let(registroViewModel::seleccionarFecha)
                        mostrarSelectorFecha = false
                    }
                ) {
                    Text(text = stringResource(R.string.accion_aceptar))
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSelectorFecha = false }) {
                    Text(text = stringResource(R.string.accion_cancelar))
                }
            }
        ) {
            DatePicker(state = estadoFecha)
        }
    }

    if (uiState.dialogoConfirmacionVisible) {
        AlertDialog(
            onDismissRequest = registroViewModel::ocultarConfirmacion,
            title = {
                Text(
                    text = stringResource(
                        if (uiState.esEdicion) {
                            R.string.confirmar_cambios_titulo
                        } else {
                            R.string.confirmar_guardado_titulo
                        }
                    )
                )
            },
            text = {
                Text(
                    text = stringResource(
                        if (uiState.esEdicion) {
                            R.string.confirmar_cambios_mensaje
                        } else {
                            R.string.confirmar_guardado_mensaje
                        },
                        uiState.equipoRival?.nombre.orEmpty(),
                        uiState.golesFavorNumero ?: 0,
                        uiState.golesContraNumero ?: 0
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = registroViewModel::confirmarGuardado,
                    enabled = !uiState.guardando
                ) {
                    Text(text = stringResource(R.string.accion_confirmar))
                }
            },
            dismissButton = {
                TextButton(onClick = registroViewModel::ocultarConfirmacion) {
                    Text(text = stringResource(R.string.accion_cancelar))
                }
            }
        )
    }
}

@Composable
private fun CampoGoles(
    valor: String,
    etiqueta: String,
    onValorChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val esError = valor.isNotEmpty() && valor.toIntOrNull()?.let { goles -> goles >= 0 } == false

    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = {
            Text(text = etiqueta)
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        isError = esError,
        supportingText = if (esError) {
            {
                Text(text = stringResource(R.string.error_goles))
            }
        } else {
            null
        },
        singleLine = true,
        modifier = modifier
    )
}

@Composable
private fun textoResultado(resultado: ResultadoPartido?): String {
    return when (resultado) {
        ResultadoPartido.VICTORIA -> stringResource(R.string.resultado_victoria)
        ResultadoPartido.EMPATE -> stringResource(R.string.resultado_empate)
        ResultadoPartido.DERROTA -> stringResource(R.string.resultado_derrota)
        null -> stringResource(R.string.resultado_pendiente)
    }
}

private fun formatearFecha(fecha: Long): String {
    val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formato.format(Date(fecha))
}
