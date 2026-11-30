package com.romdress.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.romdress.app.ui.screens.armario.ArmarioScreen
import com.romdress.app.ui.screens.calendario.CalendarioScreen
import com.romdress.app.ui.screens.conjuntos.ConjuntoDetalleScreen
import com.romdress.app.ui.screens.conjuntos.ConjuntosScreen
import com.romdress.app.ui.screens.prenda.PrendaDetalleScreen
import com.romdress.app.ui.screens.prenda.PrendaFormScreen
import com.romdress.app.ui.screens.probador.ProbadorScreen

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

        // ---- Bloque B · Conjuntos y probador ----
        composable<Conjuntos> {
            ConjuntosScreen(
                onConjuntoClick = { id -> navController.navigate(ConjuntoDetalle(id)) },
                onProbador = { navController.navigate(Probador()) },
            )
        }
        composable<ConjuntoDetalle> { backStackEntry ->
            val ruta = backStackEntry.toRoute<ConjuntoDetalle>()
            ConjuntoDetalleScreen(
                onProbar = { navController.navigate(Probador(ruta.id)) },
                onVolver = { navController.popBackStack() },
            )
        }
        composable<Probador> {
            ProbadorScreen(
                onVerConjunto = { id -> navController.navigate(ConjuntoDetalle(id)) },
                onIrAConjuntos = { navController.navigate(Conjuntos) },
                onVolver = { navController.popBackStack() },
            )
        }

        // ---- Bloque D · Seguimiento y multimedia ----
        composable<Calendario> {
            CalendarioScreen()
        }
    }
}
