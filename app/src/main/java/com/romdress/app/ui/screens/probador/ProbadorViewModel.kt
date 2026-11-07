package com.romdress.app.ui.screens.probador

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.romdress.app.data.ConjuntoRepository
import com.romdress.app.domain.Conjunto
import com.romdress.app.ui.navigation.Probador
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ProbadorUiState(
    val conjuntos: List<Conjunto> = emptyList(),
    /** Conjunto que se ve sobre el monigote; null solo si no hay ningún conjunto. */
    val seleccionado: Conjunto? = null,
    val cargando: Boolean = true,
)

/**
 * Probador v1. El conjunto elegido se guarda en SavedStateHandle (sobrevive al giro);
 * arranca con el que llega en la ruta o, si no llega ninguno, con el primero de la lista.
 */
@HiltViewModel
class ProbadorViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    repo: ConjuntoRepository,
) : ViewModel() {

    private val seleccionadoId = savedStateHandle.getStateFlow<Long?>(
        CLAVE_SELECCIONADO,
        savedStateHandle.toRoute<Probador>().conjuntoId,
    )

    val uiState: StateFlow<ProbadorUiState> =
        combine(repo.conjuntos, seleccionadoId) { conjuntos, id ->
            ProbadorUiState(
                conjuntos = conjuntos,
                seleccionado = conjuntos.firstOrNull { it.id == id } ?: conjuntos.firstOrNull(),
                cargando = false,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProbadorUiState())

    fun elegir(conjunto: Conjunto) {
        savedStateHandle[CLAVE_SELECCIONADO] = conjunto.id
    }

    private companion object {
        const val CLAVE_SELECCIONADO = "conjuntoSeleccionado"
    }
}
