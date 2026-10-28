package com.romdress.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.romdress.app.ui.screens.armario.ArmarioScreen
import com.romdress.app.ui.screens.prenda.PrendaDetalleScreen
import com.romdress.app.ui.screens.prenda.PrendaFormScreen

/**
 * NavHost de la app. La barra inferior con los cinco destinos la añade C en BottomBar.kt;
 * de momento el destino inicial es el armario.
 */
@Composable
fun NavigationWrapper() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Armario) {
        composable<Armario> {
            ArmarioScreen(
                onPrendaClick = { id -> navController.navigate(PrendaDetalle(id)) },
                onNuevaPrenda = { navController.navigate(PrendaForm()) },
            )
        }
        composable<PrendaDetalle> { backStackEntry ->
            val ruta = backStackEntry.toRoute<PrendaDetalle>()
            PrendaDetalleScreen(
                onEditar = { navController.navigate(PrendaForm(ruta.id)) },
                onVolver = { navController.popBackStack() },
            )
        }
        composable<PrendaForm> {
            PrendaFormScreen(onGuardado = { navController.popBackStack() })
        }
    }
}
