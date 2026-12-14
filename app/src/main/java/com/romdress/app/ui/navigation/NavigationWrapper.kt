package com.romdress.app.ui.navigation

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.romdress.app.notificaciones.Notificaciones
import com.romdress.app.ui.screens.ajustes.AjustesScreen
import com.romdress.app.ui.screens.armario.ArmarioScreen
import com.romdress.app.ui.screens.calendario.CalendarioScreen
import com.romdress.app.ui.screens.estadisticas.EstadisticasScreen
import com.romdress.app.ui.screens.conjuntos.ConjuntoDetalleScreen
import com.romdress.app.ui.screens.conjuntos.ConjuntosScreen
import com.romdress.app.ui.screens.cuenta.LoginScreen
import com.romdress.app.ui.screens.cuenta.RegistroScreen
import com.romdress.app.ui.screens.cuenta.SplashScreen
import com.romdress.app.ui.screens.prenda.EscanerScreen
import com.romdress.app.ui.screens.prenda.PrendaDetalleScreen
import com.romdress.app.ui.screens.prenda.PrendaFormScreen
import com.romdress.app.ui.screens.probador.ProbadorIaScreen
import com.romdress.app.ui.screens.probador.ProbadorScreen

/**
 * NavHost de la app. Arranca en Splash, que decide entre Login y Armario.
 * MarcoNavegacion (BarraNavegacion.kt) pone la barra inferior o el NavigationRail según el ancho.
 */
@Composable
fun NavigationWrapper(anchoVentana: WindowWidthSizeClass) {
    val navController = rememberNavController()

    MarcoNavegacion(navController = navController, anchoVentana = anchoVentana) {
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
                )
            }
            composable<PrendaDetalle> { backStackEntry ->
                val ruta = backStackEntry.toRoute<PrendaDetalle>()
                PrendaDetalleScreen(
                    onEditar = { navController.navigate(PrendaForm(ruta.id)) },
                    onVolver = { navController.popBackStack() },
                )
            }
            composable<PrendaForm> { entrada ->
                // El resultado del escáner llega al SavedStateHandle de ESTA entrada de la pila
                // (distinto del que Hilt inyecta en el ViewModel): se lee aquí y se pasa a la pantalla.
                val codigoEscaneado by entrada.savedStateHandle
                    .getStateFlow<String?>("codigoEscaneado", null)
                    .collectAsStateWithLifecycle()
                PrendaFormScreen(
                    codigoEscaneado = codigoEscaneado,
                    onCodigoConsumido = { entrada.savedStateHandle["codigoEscaneado"] = null },
                    onGuardado = { navController.popBackStack() },
                    onEscanear = { navController.navigate(Escaner) },
                )
            }
            composable<Escaner> {
                EscanerScreen(
                    onCodigoLeido = { codigo ->
                        // El resultado va al SavedStateHandle de PrendaForm (la entrada anterior de la pila).
                        navController.previousBackStackEntry?.savedStateHandle?.set("codigoEscaneado", codigo)
                        navController.popBackStack()
                    },
                    onVolver = { navController.popBackStack() },
                )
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
                    onVermeConIa = { id -> navController.navigate(ProbadorIa(id)) },
                )
            }
            composable<ProbadorIa> {
                ProbadorIaScreen(
                    onIrAAjustes = { navController.navigate(Ajustes) },
                    onVolver = { navController.popBackStack() },
                )
            }

            // ---- Bloque D · Seguimiento y multimedia ----
            // deepLinks: las notificaciones abren estas pantallas con romdress://calendario y romdress://estadisticas.
            composable<Calendario>(
                deepLinks = listOf(navDeepLink<Calendario>(basePath = Notificaciones.ENLACE_CALENDARIO)),
            ) {
                CalendarioScreen()
            }
            composable<Estadisticas>(
                deepLinks = listOf(navDeepLink<Estadisticas>(basePath = Notificaciones.ENLACE_ESTADISTICAS)),
            ) {
                EstadisticasScreen()
            }
        }
    }
}
