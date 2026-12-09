package com.romdress.app.ui.screens.armario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romdress.app.data.PrendaRepository
import com.romdress.app.domain.Categoria
import com.romdress.app.domain.Prenda
import com.romdress.app.domain.costePorUso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Combina el Flow de Room con el filtro y el texto de búsqueda en un único UiState.
 * Al cambiar cualquiera de los tres, Compose recompone la pantalla sola.
 */
@HiltViewModel
class ArmarioViewModel @Inject constructor(
    private val repo: PrendaRepository,
) : ViewModel() {

    private val filtro = MutableStateFlow<Categoria?>(null)
    private val texto = MutableStateFlow("")
    private val orden = MutableStateFlow(OrdenArmario.RECIENTES)

    val uiState: StateFlow<ArmarioUiState> =
        combine(repo.prendas, repo.usosPorPrenda, filtro, texto, orden) { prendas, usos, f, t, o ->
            val filtradas = prendas.filter { p ->
                (f == null || p.categoria == f) && p.nombre.contains(t, ignoreCase = true)
            }
            ArmarioUiState(
                prendas = ordenar(filtradas, usos, o),
                usos = usos,
                filtroCategoria = f,
                textoBusqueda = t,
                orden = o,
                cargando = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ArmarioUiState(),
        )

    private fun ordenar(prendas: List<Prenda>, usos: Map<Long, Int>, orden: OrdenArmario): List<Prenda> =
        when (orden) {
            OrdenArmario.RECIENTES -> prendas.sortedByDescending { it.fechaAlta }
            OrdenArmario.NOMBRE -> prendas.sortedBy { it.nombre.lowercase() }
            OrdenArmario.MAS_USADAS -> prendas.sortedByDescending { usos[it.id] ?: 0 }
            // Sin precio al final; entre las que lo tienen, el coste por uso más bajo primero.
            OrdenArmario.COSTE_POR_USO -> prendas.sortedWith(
                compareBy<Prenda> { it.precio == null }.thenBy { it.costePorUso(usos[it.id] ?: 0) ?: Double.MAX_VALUE },
            )
        }

    fun onFiltro(categoria: Categoria?) { filtro.value = categoria }
    fun onOrden(nuevo: OrdenArmario) { orden.value = nuevo }
    fun onBusqueda(nuevoTexto: String) { texto.value = nuevoTexto }
    fun borrar(prenda: Prenda) { viewModelScope.launch { repo.borrar(prenda) } }
}
