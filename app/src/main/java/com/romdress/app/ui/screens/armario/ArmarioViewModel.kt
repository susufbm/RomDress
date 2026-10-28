package com.romdress.app.ui.screens.armario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romdress.app.data.PrendaRepository
import com.romdress.app.domain.Categoria
import com.romdress.app.domain.Prenda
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

    val uiState: StateFlow<ArmarioUiState> =
        combine(repo.prendas, filtro, texto) { prendas, f, t ->
            ArmarioUiState(
                prendas = prendas.filter { p ->
                    (f == null || p.categoria == f) && p.nombre.contains(t, ignoreCase = true)
                },
                filtroCategoria = f,
                textoBusqueda = t,
                cargando = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ArmarioUiState(),
        )

    fun onFiltro(categoria: Categoria?) { filtro.value = categoria }
    fun onBusqueda(nuevoTexto: String) { texto.value = nuevoTexto }
    fun borrar(prenda: Prenda) { viewModelScope.launch { repo.borrar(prenda) } }
}
