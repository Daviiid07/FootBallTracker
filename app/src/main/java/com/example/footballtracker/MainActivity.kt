package com.example.footballtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.footballtracker.modelo.TemaAplicacion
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
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FootballTrackerTheme {
        Greeting("Android")
    }
}