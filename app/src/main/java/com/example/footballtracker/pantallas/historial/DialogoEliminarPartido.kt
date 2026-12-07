package com.example.footballtracker.pantallas.historial

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.footballtracker.R

@Composable
fun DialogoEliminarPartido(
    nombreRival: String,
    alConfirmar: () -> Unit,
    alDescartar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = alDescartar,
        title = {
            Text(text = stringResource(R.string.eliminar_partido_titulo))
        },
        text = {
            Text(text = stringResource(R.string.eliminar_partido_mensaje, nombreRival))
        },
        confirmButton = {
            TextButton(onClick = alConfirmar) {
                Text(text = stringResource(R.string.accion_eliminar))
            }
        },
        dismissButton = {
            TextButton(onClick = alDescartar) {
                Text(text = stringResource(R.string.accion_cancelar))
            }
        }
    )
}
