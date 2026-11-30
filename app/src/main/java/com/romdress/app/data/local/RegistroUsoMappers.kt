// Traduce lo que entiende el DAO a lo que pide la pantalla
package com.romdress.app.data.local

import com.romdress.app.domain.RegistroUso
import java.time.LocalDate

// Convierte el numero de la fecha en un LocalDate
fun RegistroUsoEntity.asExternalModel(): RegistroUso = RegistroUso(
    id = id,
    fecha = LocalDate.ofEpochDay(fecha),
    conjuntoId = conjuntoId,
)

// Convierte el LocalDate en numero para poder guardarlo
fun RegistroUso.asEntity(): RegistroUsoEntity = RegistroUsoEntity(
    id = id,
    fecha = fecha.toEpochDay(),
    conjuntoId = conjuntoId,
)
