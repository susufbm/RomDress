package com.romdress.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.romdress.app.ui.screens.armario.ArmarioScreen
import com.romdress.app.ui.screens.cuenta.LoginScreen
import com.romdress.app.ui.screens.cuenta.RegistroScreen
import com.romdress.app.ui.screens.cuenta.SplashScreen
import com.romdress.app.ui.screens.prenda.PrendaDetalleScreen
import com.romdress.app.ui.screens.prenda.PrendaFormScreen
import com.romdress.app.ui.screens.ajustes.AjustesScreen

/**
 * NavHost de la app. Arranca en Splash, que decide entre Login y Armario.
 * La barra inferior con los cinco destinos la añade C en BottomBar.kt.
 */
@Composable
fun NavigationWrapper() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Splash) {

        // ---- Bloque C · Cuenta ----
        composable<Splash> {
            SplashScreen(
                // popUpTo<Splash> inclusive: el splash sale de la pila, «atrás» no vuelve a él.
                onConSesion = {
                    navController.navigate(Armario) { popUpTo<Splash> { inclusive = true } }
                },
                onSinSesion = {
                    navController.navigate(Login) { popUpTo<Splash> { inclusive = true } }
                },
            )
        }
        composable<Login> {
            LoginScreen(
                onLoginCorrecto = {
                    navController.navigate(Armario) { popUpTo<Login> { inclusive = true } }
                },
                onIrARegistro = { navController.navigate(Registro) },
            )
        }
        composable<Registro> {
            RegistroScreen(
                // Tras registrarse la sesión ya está iniciada: se quitan Login y Registro de la pila.
                onRegistroCorrecto = {
                    navController.navigate(Armario) { popUpTo<Login> { inclusive = true } }
                },
                onVolver = { navController.popBackStack() },
            )
        }
        composable<Ajustes> {
            AjustesScreen(
                onVolver = { navController.popBackStack() },
                onSesionCerrada = {
                    // Se vacía toda la pila: tras cerrar sesión, «atrás» no puede volver al armario.
                    navController.navigate(Login) { popUpTo(navController.graph.id) { inclusive = true } }
                },
            )
        }

        // ---- Bloque A · Armario y prendas ----
        composable<Armario> {
            ArmarioScreen(
                onPrendaClick = { id -> navController.navigate(PrendaDetalle(id)) },
                onNuevaPrenda = { navController.navigate(PrendaForm()) },
                onAjustes = { navController.navigate(Ajustes) },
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