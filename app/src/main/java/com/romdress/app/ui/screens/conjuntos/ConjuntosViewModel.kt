package com.romdress.app.ui.screens.conjuntos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romdress.app.data.ConjuntoRepository
import com.romdress.app.domain.Conjunto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Estado inmutable de la lista de conjuntos. */
data class ConjuntosUiState(
    val conjuntos: List<Conjunto> = emptyList(),
    val cargando: Boolean = true,
)

@HiltViewModel
class ConjuntosViewModel @Inject constructor(
    private val repo: ConjuntoRepository,
) : ViewModel() {

    val uiState: StateFlow<ConjuntosUiState> = repo.conjuntos
        .map { ConjuntosUiState(conjuntos = it, cargando = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ConjuntosUiState())

    /** Crea el conjunto y avisa con su id para navegar a su detalle y rellenar las zonas. */
    fun crear(nombre: String, onCreado: (Long) -> Unit) {
        if (nombre.isBlank()) return
        viewModelScope.launch { onCreado(repo.crear(nombre)) }
    }

    fun alternarFavorito(conjunto: Conjunto) {
        viewModelScope.launch { repo.setFavorito(conjunto.id, !conjunto.favorito) }
    }
}
