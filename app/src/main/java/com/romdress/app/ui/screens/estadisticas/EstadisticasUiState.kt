package com.romdress.app.ui.screens.estadisticas

import com.romdress.app.domain.Categoria
import com.romdress.app.domain.Prenda
import java.time.LocalDate
import java.time.YearMonth

/** Estado de la pantalla de estadísticas: todo lo que se pinta, ya calculado. La UI solo lee esto. */
data class EstadisticasUiState(
    val totalPrendas: Int = 0,                                   // Prendas en el armario.
    val porCategoria: List<Pair<Categoria, Int>> = emptyList(), // Prendas de cada categoría.
    val porColor: List<Pair<String, Int>> = emptyList(),        // Prendas de cada color ("#RRGGBB").
    val usosPorMes: List<Pair<YearMonth, Int>> = emptyList(),   // Días apuntados en el calendario, últimos meses.
    val mejorCoste: List<PrendaConCoste> = emptyList(),         // Top 5 por coste por uso (las que mejor se amortizan).
    val sinUsar: List<PrendaSinUso> = emptyList(),              // Nunca usadas o sin usar en 90 días.
    val simboloMoneda: String = "€",                            // Moneda elegida en Ajustes.
    val cargando: Boolean = true,                               // true hasta que llegan los datos de Room.
)

/** Prenda con sus usos y su coste por uso (precio ÷ usos). */
data class PrendaConCoste(val prenda: Prenda, val usos: Int, val coste: Double)

/** Prenda sin usar: el último día que se llevó, o null si nunca. */
data class PrendaSinUso(val prenda: Prenda, val ultimoUso: LocalDate?)
