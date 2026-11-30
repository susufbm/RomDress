//Lo que ve el ViewModel y la pantalla
package com.romdress.app.domain

import java.time.LocalDate

data class RegistroUso(
    val id: Long = 0,
    val fecha: LocalDate,
    val conjuntoId: Long,
)
