package com.romdress.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.romdress.app.ui.screens.armario.ArmarioScreen
import com.romdress.app.ui.screens.cuenta.SplashScreen
import com.romdress.app.ui.screens.prenda.PrendaDetalleScreen
import com.romdress.app.ui.screens.prenda.PrendaFormScreen
import com.romdress.app.ui.screens.cuenta.LoginScreen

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
            // Provisional: se sustituye por RegistroScreen en el paso 5.
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Registro (próximamente)")
            }
        }

        // ---- Bloque A · Armario y prendas ----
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