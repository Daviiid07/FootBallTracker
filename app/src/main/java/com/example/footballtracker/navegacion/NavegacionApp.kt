package com.example.footballtracker.navegacion

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.footballtracker.pantallas.historial.PantallaHistorial
import com.example.footballtracker.pantallas.inicio.PantallaInicio
import com.example.footballtracker.pantallas.registro.PantallaRegistro

@Composable
fun NavegacionApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Rutas.INICIO
    ) {
        composable(Rutas.INICIO) {
            PantallaInicio(
                alRegistrarPartido = {
                    navController.navigate(Rutas.registro())
                },
                alVerHistorial = {
                    navController.navigate(Rutas.HISTORIAL)
                }
            )
        }

        composable(
            route = Rutas.REGISTRO,
            arguments = listOf(
                navArgument(Rutas.ARGUMENTO_PARTIDO_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) {
            PantallaRegistro(
                alVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(Rutas.HISTORIAL) {
            PantallaHistorial(
                alVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}
