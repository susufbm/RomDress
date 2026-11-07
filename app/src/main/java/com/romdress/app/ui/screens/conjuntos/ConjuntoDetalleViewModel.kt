package com.romdress.app.ui.screens.conjuntos

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.romdress.app.data.ConjuntoRepository
import com.romdress.app.data.PrendaRepository
import com.romdress.app.domain.Conjunto
import com.romdress.app.domain.Prenda
import com.romdress.app.domain.Zona
import com.romdress.app.ui.navigation.ConjuntoDetalle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConjuntoDetalleUiState(
    /** null con cargando == false: el conjunto no existe (p. ej. se acaba de borrar). */
    val conjunto: Conjunto? = null,
    /** Prendas del armario agrupadas por la zona que sugiere su categoría, para el selector. */
    val prendasPorZona: Map<Zona, List<Prenda>> = emptyMap(),
    val cargando: Boolean = true,
)

/**
 * Detalle y edición de un conjunto. Lee el id de la ruta desde SavedStateHandle y combina
 * el conjunto con el armario (PrendaRepository, solo lectura) para ofrecer prendas por zona.
 */
@HiltViewModel
class ConjuntoDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val conjuntoRepo: ConjuntoRepository,
    prendaRepo: PrendaRepository,
) : ViewModel() {

    private val id = savedStateHandle.toRoute<ConjuntoDetalle>().id

    val uiState: StateFlow<ConjuntoDetalleUiState> =
        combine(conjuntoRepo.getById(id), prendaRepo.prendas) { conjunto, prendas ->
            ConjuntoDetalleUiState(
                conjunto = conjunto,
                prendasPorZona = prendas.groupBy { it.categoria.zona },
                cargando = false,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ConjuntoDetalleUiState())

    fun ponerPrenda(zona: Zona, prenda: Prenda) {
        viewModelScope.launch { conjuntoRepo.ponerPrenda(id, zona, prenda.id) }
    }

    fun quitarPrenda(zona: Zona) {
        viewModelScope.launch { conjuntoRepo.quitarPrenda(id, zona) }
    }

    fun alternarFavorito() {
        val actual = uiState.value.conjunto ?: return
        viewModelScope.launch { conjuntoRepo.setFavorito(id, !actual.favorito) }
    }

    fun renombrar(nombre: String) {
        if (nombre.isBlank()) return
        viewModelScope.launch { conjuntoRepo.renombrar(id, nombre) }
    }

    fun borrar(onBorrado: () -> Unit) {
        viewModelScope.launch {
            conjuntoRepo.borrar(id)
            onBorrado()
        }
    }
}
