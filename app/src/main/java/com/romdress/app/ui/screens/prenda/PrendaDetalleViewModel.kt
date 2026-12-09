package com.romdress.app.ui.screens.prenda

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.romdress.app.data.PrendaRepository
import com.romdress.app.domain.Prenda
import com.romdress.app.ui.navigation.PrendaDetalle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel del detalle. Lee el id de la ruta directamente desde SavedStateHandle:
 * así la pantalla no tiene que pasárselo a mano.
 */
@HiltViewModel
class PrendaDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: PrendaRepository,
) : ViewModel() {

    private val ruta = savedStateHandle.toRoute<PrendaDetalle>()

    val prenda: StateFlow<Prenda?> = repo.getById(ruta.id)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Días en que se ha llevado (según el calendario). Se actualiza solo al marcar «me lo he puesto hoy». */
    val vecesUsada: StateFlow<Int> = repo.vecesUsada(ruta.id)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun borrar(onBorrada: () -> Unit) {
        val actual = prenda.value ?: return
        viewModelScope.launch {
            repo.borrar(actual)
            onBorrada()
        }
    }
}
