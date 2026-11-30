package com.romdress.app.ui.screens.conjuntos

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.romdress.app.data.ConjuntoRepository
import com.romdress.app.data.PrendaRepository
import com.romdress.app.data.RegistroUsoRepository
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
import java.time.LocalDate
import javax.inject.Inject

data class ConjuntoDetalleUiState(
    /** null con cargando == false: el conjunto no existe (p. ej. se acaba de borrar). */
    val conjunto: Conjunto? = null,
    /** Prendas del armario agrupadas por la zona que sugiere su categoría, para el selector. */
    val prendasPorZona: Map<Zona, List<Prenda>> = emptyMap(),
    /** Días que se ha apuntado este conjunto en el calendario (bloque D). */
    val vecesUsado: Int = 0,
    /** Hoy ya está apuntado este conjunto. */
    val puestoHoy: Boolean = false,
    /** Hoy está apuntado otro conjunto: apuntar este lo sustituye (un registro por día). */
    val otroConjuntoHoy: Boolean = false,
    val cargando: Boolean = true,
)

/**
 * Detalle y edición de un conjunto. Lee el id de la ruta desde SavedStateHandle y combina
 * el conjunto con el armario (PrendaRepository, solo lectura) para ofrecer prendas por zona,
 * y con el calendario (RegistroUsoRepository del bloque D) para las veces usado y «me lo he puesto hoy».
 */
@HiltViewModel
class ConjuntoDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val conjuntoRepo: ConjuntoRepository,
    prendaRepo: PrendaRepository,
    private val registroUsoRepo: RegistroUsoRepository,
) : ViewModel() {

    private val id = savedStateHandle.toRoute<ConjuntoDetalle>().id
    private val hoy: LocalDate = LocalDate.now()

    val uiState: StateFlow<ConjuntoDetalleUiState> =
        combine(
            conjuntoRepo.getById(id),
            prendaRepo.prendas,
            registroUsoRepo.vecesUsado(id),
            registroUsoRepo.registroDelDia(hoy),
        ) { conjunto, prendas, veces, registroHoy ->
            ConjuntoDetalleUiState(
                conjunto = conjunto,
                prendasPorZona = prendas.groupBy { it.categoria.zona },
                vecesUsado = veces,
                puestoHoy = registroHoy?.conjuntoId == id,
                otroConjuntoHoy = registroHoy != null && registroHoy.conjuntoId != id,
                cargando = false,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ConjuntoDetalleUiState())

    /** Apunta este conjunto en el calendario de hoy (si había otro, lo sustituye). */
    fun ponermeloHoy() {
        viewModelScope.launch { registroUsoRepo.registrar(hoy, id) }
    }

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
