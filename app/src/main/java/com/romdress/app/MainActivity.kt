package com.romdress.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romdress.app.data.preferences.AjustesRepository
import com.romdress.app.domain.Tema
import com.romdress.app.ui.navigation.NavigationWrapper
import com.romdress.app.ui.theme.RomDressTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Única Activity de la app. @AndroidEntryPoint permite que las pantallas que cuelgan
 * de ella obtengan sus ViewModels con hiltViewModel().
 * Aquí se aplican el tema elegido en ajustes y el tamaño de ventana (bloque C).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var ajustesRepository: AjustesRepository

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val tema by ajustesRepository.tema.collectAsStateWithLifecycle(initialValue = Tema.SISTEMA)
            val oscuro = when (tema) {
                Tema.CLARO -> false
                Tema.OSCURO -> true
                Tema.SISTEMA -> isSystemInDarkTheme()
            }

            // Los iconos de la barra de estado siguen al tema de la app, no al del sistema.
            LaunchedEffect(oscuro) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { oscuro },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { oscuro },
                )
            }

            // Se recalcula sola al girar el móvil o al cambiar el tamaño de la ventana.
            val tamanoVentana = calculateWindowSizeClass(this)

            RomDressTheme(darkTheme = oscuro) {
                NavigationWrapper(anchoVentana = tamanoVentana.widthSizeClass)
            }
        }
    }
}