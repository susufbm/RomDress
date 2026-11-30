package com.romdress.app.ui.screens.probador

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.romdress.app.data.ConjuntoRepository
import com.romdress.app.domain.Conjunto
import com.romdress.app.ui.navigation.Probador
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProbadorUiState(
    val conjuntos: List<Conjunto> = emptyList(),
    /** Conjunto que se ve sobre el monigote; null solo si no hay ningún conjunto. */
    val seleccionado: Conjunto? = null,
    val silueta: TipoSilueta = TipoSilueta.CLASICA,
    /** true mientras se genera la imagen para compartir. */
    val compartiendo: Boolean = false,
    val cargando: Boolean = true,
)

/**
 * Probador. El conjunto y la silueta elegidos se guardan en SavedStateHandle (sobreviven
 * al giro y a que el sistema mate el proceso). Arranca con el conjunto que llega en la ruta
 * o, si no llega ninguno, con el primero de la lista.
 *
 * La silueta es provisional aquí: cuando el bloque C añada «Silueta» a Ajustes, se leerá
 * de AjustesRepository y este selector desaparecerá.
 */
@HiltViewModel
class ProbadorViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    repo: ConjuntoRepository,
    private val compartirMonigote: CompartirMonigote,
) : ViewModel() {

    private val seleccionadoId = savedStateHandle.getStateFlow<Long?>(
        CLAVE_SELECCIONADO,
        savedStateHandle.toRoute<Probador>().conjuntoId,
    )
    private val silueta = savedStateHandle.getStateFlow(CLAVE_SILUETA, TipoSilueta.CLASICA.name)
    private val compartiendo = MutableStateFlow(false)

    val uiState: StateFlow<ProbadorUiState> =
        combine(repo.conjuntos, seleccionadoId, silueta, compartiendo) { conjuntos, id, s, c ->
            ProbadorUiState(
                conjuntos = conjuntos,
                seleccionado = conjuntos.firstOrNull { it.id == id } ?: conjuntos.firstOrNull(),
                silueta = TipoSilueta.entries.firstOrNull { it.name == s } ?: TipoSilueta.CLASICA,
                compartiendo = c,
                cargando = false,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProbadorUiState())

    fun elegir(conjunto: Conjunto) {
        savedStateHandle[CLAVE_SELECCIONADO] = conjunto.id
    }

    fun elegirSilueta(tipo: TipoSilueta) {
        savedStateHandle[CLAVE_SILUETA] = tipo.name
    }

    /** Genera la imagen del conjunto actual y la devuelve para que la pantalla lance el Intent. */
    fun compartir(onLista: (Uri, String) -> Unit) {
        val estado = uiState.value
        val conjunto = estado.seleccionado ?: return
        if (estado.compartiendo) return
        viewModelScope.launch {
            compartiendo.value = true
            try {
                onLista(compartirMonigote.crearImagen(conjunto, estado.silueta), conjunto.nombre)
            } finally {
                compartiendo.value = false
            }
        }
    }

    private companion object {
        const val CLAVE_SELECCIONADO = "conjuntoSeleccionado"
        const val CLAVE_SILUETA = "silueta"
    }
}
