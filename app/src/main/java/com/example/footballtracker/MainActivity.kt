package com.example.footballtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.footballtracker.modelo.TemaAplicacion
import com.example.footballtracker.navegacion.NavegacionApp
import com.example.footballtracker.ui.theme.FootballTrackerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as AplicacionFootballTracker).appContainer

        setContent {
            val tema by appContainer.preferenciasRepositorio.tema.collectAsStateWithLifecycle(
                initialValue = TemaAplicacion.SISTEMA
            )

            val modoOscuro = when (tema) {
                TemaAplicacion.CLARO -> false
                TemaAplicacion.OSCURO -> true
                TemaAplicacion.SISTEMA -> isSystemInDarkTheme()
            }

            FootballTrackerTheme(darkTheme = modoOscuro) {
                NavegacionApp()
            }
        }
    }
}
