//Estado de la pantalla del calendario: el mes que se ve y sus registros. La UI solo lee esto.
package com.romdress.app.ui.screens.calendario

import com.romdress.app.domain.RegistroUso
import java.time.LocalDate
import java.time.YearMonth

data class CalendarioUiState(
    val mes: YearMonth = YearMonth.now(),
    val registros: Map<LocalDate, RegistroUso> = emptyMap(),
    val cargando: Boolean = true,                            // true hasta que llegan los datos de Room.
)