// Traduce lo que pide la pantalla a lo que entiende el DAO (2 numeros)
package com.romdress.app.data

import com.romdress.app.data.local.RegistroUsoDao
import com.romdress.app.data.local.RegistroUsoEntity
import com.romdress.app.data.local.asEntity
import com.romdress.app.data.local.asExternalModel
import com.romdress.app.domain.RegistroUso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class  RegistroUsoRepository @Inject constructor(
    private val dao: RegistroUsoDao,
){
    // Registros de un mes entero, del día 1 al último, ya convertidos a dominio.
    fun registrosDelMes(mes: YearMonth): Flow<List<RegistroUso>> =
        dao.registrosEntre(mes.atDay(1).toEpochDay(), mes.atEndOfMonth().toEpochDay())
            .map { lista -> lista.map { it.asExternalModel() } }

    // Registro de un día, o null si ese día no hay ninguno.
    fun registroDelDia(dia: LocalDate): Flow<RegistroUso?> =
        dao.registroDelDia(dia.toEpochDay()).map { it?.asExternalModel() }

    // Cuántas veces se ha usado un conjunto.
    fun vecesUsado(conjuntoId: Long): Flow<Int> = dao.vecesUsado(conjuntoId)

    // Apunta qué conjunto se puso el usuario un día.
    suspend fun registrar(dia: LocalDate, conjuntoId: Long) =
        dao.guardar(RegistroUsoEntity(fecha = dia.toEpochDay(), conjuntoId = conjuntoId))

    // Borra un registro del calendario.
    suspend fun borrar(registro: RegistroUso) = dao.borrar(registro.asEntity())

}
