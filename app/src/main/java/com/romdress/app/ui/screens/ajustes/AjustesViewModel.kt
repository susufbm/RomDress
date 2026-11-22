package com.romdress.app.ui.screens.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romdress.app.data.AuthRepository
import com.romdress.app.data.preferences.AjustesRepository
import com.romdress.app.domain.Moneda
import com.romdress.app.domain.Tema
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
)

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val ajustes: AjustesRepository,
    private val auth: AuthRepository,
) : ViewModel() {

    /** Junta usuario, tema y moneda en un solo estado; cambia en cuanto cambia cualquiera de los tres. */
    val uiState: StateFlow<AjustesUiState> =
        combine(auth.usuarioActual, ajustes.tema, ajustes.moneda) { usuario, tema, moneda ->
            AjustesUiState(email = usuario?.email, tema = tema, moneda = moneda)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AjustesUiState())

    fun onTema(tema: Tema) {
        viewModelScope.launch { ajustes.setTema(tema) }
    }

    fun onMoneda(moneda: Moneda) {
        viewModelScope.launch { ajustes.setMoneda(moneda) }
    }

    fun cerrarSesion(onCerrada: () -> Unit) {
        viewModelScope.launch {
            auth.logout()
            onCerrada()
        }
    }
}