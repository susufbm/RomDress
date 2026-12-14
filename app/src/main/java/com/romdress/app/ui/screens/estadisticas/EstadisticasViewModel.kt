package com.romdress.app.ui.screens.estadisticas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romdress.app.data.EstadisticasRepository
import com.romdress.app.data.PrendaRepository
import com.romdress.app.data.preferences.AjustesRepository
import com.romdress.app.domain.costePorUso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

/**
 * Lógica de las estadísticas: junta las consultas agregadas con las prendas y sus usos y calcula
 * el top 5 por coste por uso y las prendas sin usar. Todo se recalcula solo cuando cambia Room.
 */
@HiltViewModel
class EstadisticasViewModel @Inject constructor(
    prendaRepo: PrendaRepository,                // Prendas y usos por prenda (bloque A, solo lectura).
    estadisticasRepo: EstadisticasRepository,    // Consultas agregadas (bloque D).
    ajustesRepo: AjustesRepository,              // Moneda elegida (bloque C, solo lectura).
) : ViewModel() {

    // Cálculos por prenda: top 5 por coste por uso y prendas sin usar.
    private val porPrenda = combine(
        prendaRepo.prendas,
        prendaRepo.usosPorPrenda,
        estadisticasRepo.ultimoUsoPorPrenda,
    ) { prendas, usos, ultimos ->
        val limite = LocalDate.now().minusDays(DIAS_SIN_USO)

        // Solo prendas con precio y algún uso; el coste por uso es el mismo que enseña el armario.
        val mejorCoste = prendas.mapNotNull { p ->
            val veces = usos[p.id] ?: 0
            if (veces == 0) null else p.costePorUso(veces)?.let { PrendaConCoste(p, veces, it) }
        }.sortedBy { it.coste }.take(TOP)

        // Nunca usadas (primero) o cuyo último uso es anterior al límite (de la más antigua a la más reciente).
        val sinUsar = prendas
            .filter { p -> ultimos[p.id]?.isBefore(limite) ?: true }
            .map { PrendaSinUso(it, ultimos[it.id]) }
            .sortedWith(compareBy<PrendaSinUso> { it.ultimoUso != null }.thenBy { it.ultimoUso })

        Triple(prendas.size, mejorCoste, sinUsar)
    }

    // Junta los cálculos por prenda con los GROUP BY y la moneda en un único UiState.
    val uiState: StateFlow<EstadisticasUiState> =
        combine(
            porPrenda,
            estadisticasRepo.prendasPorCategoria,
            estadisticasRepo.prendasPorColor,
            estadisticasRepo.usosPorMes(MESES),
            ajustesRepo.moneda,
        ) { (total, mejorCoste, sinUsar), porCategoria, porColor, usosPorMes, moneda ->
            EstadisticasUiState(
                totalPrendas = total,
                porCategoria = porCategoria,
                porColor = porColor,
                usosPorMes = usosPorMes,
                mejorCoste = mejorCoste,
                sinUsar = sinUsar,
                simboloMoneda = moneda.simbolo,
                cargando = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EstadisticasUiState(),
        )

    private companion object {
        const val MESES = 6             // Meses del gráfico de uso, incluido el actual.
        const val TOP = 5               // Prendas en el ranking de coste por uso.
        const val DIAS_SIN_USO = 90L    // A partir de cuántos días sin llevarla cuenta como «sin usar».
    }
}
