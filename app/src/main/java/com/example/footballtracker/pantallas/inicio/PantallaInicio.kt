package com.example.footballtracker.pantallas.inicio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.footballtracker.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    alRegistrarPartido: () -> Unit,
    alVerHistorial: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(R.string.titulo_inicio))
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = stringResource(R.string.inicio_provisional))

            Button(onClick = alRegistrarPartido) {
                Text(text = stringResource(R.string.accion_registrar_partido))
            }

            OutlinedButton(onClick = alVerHistorial) {
                Text(text = stringResource(R.string.accion_ver_historial))
            }
        }
    }
}
