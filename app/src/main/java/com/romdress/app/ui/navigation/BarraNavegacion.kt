package com.romdress.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

/**
 * Marco común de la app según el ancho de la ventana (WindowSizeClass):
 * - compacto (móvil en vertical): barra inferior;
 * - medio o expandido (tablet, móvil en horizontal): NavigationRail a la izquierda.
 * Solo aparece en los destinos principales; en splash, login, registro y detalles no hay barra.
 *
 * La estructura (Row + Scaffold) es siempre la misma y solo cambia lo que hay dentro:
 * así el NavHost no se vuelve a crear al aparecer o desaparecer la barra.
 */
@Composable
fun MarcoNavegacion(
    navController: NavHostController,
    anchoVentana: WindowWidthSizeClass,
    contenido: @Composable () -> Unit,
) {
    // Se recompone cada vez que cambia la pantalla actual.
    val entrada by navController.currentBackStackEntryAsState()
    val destinoActual = entrada?.destination
    val seleccionado = DestinoPrincipal.entries.firstOrNull { destino ->
        destinoActual?.hierarchy?.any { it.hasRoute(destino.ruta::class) } == true
    }
    val mostrarNavegacion = seleccionado != null
    val usarRail = anchoVentana != WindowWidthSizeClass.Compact

    val irA: (DestinoPrincipal) -> Unit = { destino ->
        navController.navigate(destino.ruta) {
            // Tras iniciar sesión el armario es la base de la pila: «atrás» desde cualquier pestaña vuelve a él.
            popUpTo<Armario> { saveState = true }
            launchSingleTop = true // tocar la pestaña actual no la apila otra vez
            restoreState = true    // al volver a una pestaña, se recupera como estaba
        }
    }

    Row(Modifier.fillMaxSize()) {
        if (mostrarNavegacion && usarRail) {
            NavigationRail {
                DestinoPrincipal.entries.forEach { destino ->
                    NavigationRailItem(
                        selected = destino == seleccionado,
                        onClick = { irA(destino) },
                        icon = { Icon(destino.icono, contentDescription = null) },
                        label = { Text(destino.etiqueta) },
                    )
                }
            }
        }
        Scaffold(
            modifier = Modifier.weight(1f),
            // Las pantallas ya gestionan sus propios márgenes de sistema (barra de estado, etc.).
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (mostrarNavegacion && !usarRail) {
                    NavigationBar {
                        DestinoPrincipal.entries.forEach { destino ->
                            NavigationBarItem(
                                selected = destino == seleccionado,
                                onClick = { irA(destino) },
                                icon = { Icon(destino.icono, contentDescription = null) },
                                label = { Text(destino.etiqueta) },
                            )
                        }
                    }
                }
            },
        ) { padding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    // El hueco de la barra ya está reservado: las pantallas de dentro no lo vuelven a añadir.
                    .consumeWindowInsets(padding),
            ) {
                contenido()
            }
        }
    }
}