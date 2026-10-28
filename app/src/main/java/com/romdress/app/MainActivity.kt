package com.romdress.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.romdress.app.ui.navigation.NavigationWrapper
import com.romdress.app.ui.theme.RomDressTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Única Activity de la app. @AndroidEntryPoint permite que las pantallas que cuelgan
 * de ella obtengan sus ViewModels con hiltViewModel().
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RomDressTheme {
                NavigationWrapper()
            }
        }
    }
}
