package com.romdress.app.ui.screens.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romdress.app.data.AuthRepository
import com.romdress.app.data.preferences.AjustesRepository
import com.romdress.app.domain.Moneda
import com.romdress.app.domain.Tema
import com.romdress.app.ui.screens.probador.TipoSilueta
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AjustesUiState(
    val email: String? = null,
    val tema: Tema = Tema.SISTEMA,
    val moneda: Moneda = Moneda.EUR,
    val silueta: TipoSilueta = TipoSilueta.CLASICA,
    /** EXPERIMENTO: foto de cuerpo entero para el probador con IA. */
    val fotoUsuario: String? = null,
)

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val ajustes: AjustesRepository,
    private val auth: AuthRepository,
) : ViewModel() {

    /** Junta usuario, tema, moneda y silueta en un solo estado; cambia en cuanto cambia cualquiera. */
    val uiState: StateFlow<AjustesUiState> =
        combine(auth.usuarioActual, ajustes.tema, ajustes.moneda, ajustes.silueta, ajustes.fotoUsuario) { usuario, tema, moneda, silueta, foto ->
            AjustesUiState(
                email = usuario?.email,
                tema = tema,
                moneda = moneda,
                // Nombre guardado → TipoSilueta; si no hay o no se reconoce, la clásica.
                silueta = TipoSilueta.entries.firstOrNull { it.name == silueta } ?: TipoSilueta.CLASICA,
                fotoUsuario = foto,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AjustesUiState())

    fun onTema(tema: Tema) {
        viewModelScope.launch { ajustes.setTema(tema) }
    }

    fun onMoneda(moneda: Moneda) {
        viewModelScope.launch { ajustes.setMoneda(moneda) }
    }

    fun onFotoUsuario(ruta: String) {
        viewModelScope.launch { ajustes.setFotoUsuario(ruta) }
    }

    fun onSilueta(silueta: TipoSilueta) {
        viewModelScope.launch { ajustes.setSilueta(silueta.name) }
    }

    fun cerrarSesion(onCerrada: () -> Unit) {
        viewModelScope.launch {
            auth.logout()
            onCerrada()
        }
    }
}