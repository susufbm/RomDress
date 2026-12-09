package com.romdress.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Destinos de la barra inferior (móvil) y del NavigationRail (tablet).
 * Es el único sitio donde se declaran: añadir un destino es añadir una línea.
 * Pendiente: ESTADISTICAS (D). Ajustes pasará a la TopAppBar cuando entren.
 */
enum class DestinoPrincipal(
    val ruta: Any,
    val etiqueta: String,
    val icono: ImageVector,
) {
    ARMARIO(Armario, "Armario", Icons.Default.Home),
    CONJUNTOS(Conjuntos, "Conjuntos", Icons.AutoMirrored.Filled.List),
    PROBADOR(Probador(), "Probador", Icons.Default.Face),
    CALENDARIO(Calendario, "Calendario", Icons.Default.DateRange),
    AJUSTES(Ajustes, "Ajustes", Icons.Default.Settings),
}
