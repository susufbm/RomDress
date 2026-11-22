package com.romdress.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Destinos de la barra inferior (móvil) y del NavigationRail (tablet).
 * Es el único sitio donde se declaran: añadir un destino es añadir una línea.
 * Pendientes: CONJUNTOS (B, cuando se fusione el PR #3) y CALENDARIO, ESTADISTICAS (D).
 */
enum class DestinoPrincipal(
    val ruta: Any,
    val etiqueta: String,
    val icono: ImageVector,
) {
    ARMARIO(Armario, "Armario", Icons.Default.Home),
    AJUSTES(Ajustes, "Ajustes", Icons.Default.Settings),
}