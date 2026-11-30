package com.romdress.app.ui.screens.calendario

import com.romdress.app.domain.Conjunto
import com.romdress.app.domain.RegistroUso
import java.time.LocalDate
import java.time.YearMonth

/** Estado de la pantalla del calendario: el mes que se ve, sus registros y los conjuntos para elegir. La UI solo lee esto. */
data class CalendarioUiState(
    val mes: YearMonth = YearMonth.now(),                    // Mes que se está viendo.
    val registros: Map<LocalDate, RegistroUso> = emptyMap(), // Registro de cada día; buscar con registros[dia].
    val conjuntos: List<Conjunto> = emptyList(),             // Conjuntos que se pueden apuntar (bloque B).
    val cargando: Boolean = true,                            // true hasta que llegan los datos de Room.
)
