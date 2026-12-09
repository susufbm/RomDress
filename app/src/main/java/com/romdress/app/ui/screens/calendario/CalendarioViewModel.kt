package com.romdress.app.ui.screens.calendario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romdress.app.data.ConjuntoRepository
import com.romdress.app.data.RegistroUsoRepository
import com.romdress.app.domain.RegistroUso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

/** Lógica del calendario: guarda el mes que se ve, junta sus registros con los conjuntos y lo entrega a la pantalla en un UiState. */
@HiltViewModel
class CalendarioViewModel @Inject constructor(
    private val repo: RegistroUsoRepository,      // Registros del calendario (bloque D).
    private val conjuntoRepo: ConjuntoRepository, // Conjuntos para elegir (bloque B, solo lectura).
) : ViewModel() {

    // Mes que se está viendo; empieza en el mes actual.
    private val mes = MutableStateFlow(YearMonth.now())

    // Cada vez que cambia el mes, junta sus registros con la lista de conjuntos y monta el UiState.
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CalendarioUiState> =
        mes.flatMapLatest { m ->
            combine(repo.registrosDelMes(m), conjuntoRepo.conjuntos) { lista, conjuntos ->
                CalendarioUiState(
                    mes = m,
                    registros = lista.associateBy { it.fecha }, // Lista → Map por fecha.
                    conjuntos = conjuntos,
                    cargando = false,
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CalendarioUiState(),
        )

    // Pasa al mes anterior; el uiState se recalcula solo.
    fun mesAnterior() {
        mes.value = mes.value.minusMonths(1)
    }

    // Pasa al mes siguiente.
    fun mesSiguiente() {
        mes.value = mes.value.plusMonths(1)
    }

    // Apunta qué conjunto se puso el usuario un día (si ya había uno, lo sustituye).
    fun registrar(dia: LocalDate, conjuntoId: Long) {
        viewModelScope.launch { repo.registrar(dia, conjuntoId) }
    }

    // Quita el registro de un día.
    fun borrar(registro: RegistroUso) {
        viewModelScope.launch { repo.borrar(registro) }
    }
}
