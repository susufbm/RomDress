package com.romdress.app.data

import com.romdress.app.data.local.PrendaDao
import com.romdress.app.data.local.asEntity
import com.romdress.app.data.local.asExternalModel
import com.romdress.app.domain.Prenda
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * La frontera entre datos y UI: devuelve siempre Prenda (dominio), nunca PrendaEntity.
 * Es el único que sabe que los datos vienen de Room (y en fase 2, también de Firestore).
 * B y D lo consumen; no lo modifican. Campo nuevo = Issue a A.
 */
@Singleton
class PrendaRepository @Inject constructor(
    private val dao: PrendaDao,
) {
    val prendas: Flow<List<Prenda>> =
        dao.getAll().map { lista -> lista.map { it.asExternalModel() } }

    fun getById(id: Long): Flow<Prenda?> =
        dao.getById(id).map { it?.asExternalModel() }

    /** Días en que se ha llevado la prenda (dentro de algún conjunto del calendario). */
    fun vecesUsada(id: Long): Flow<Int> = dao.vecesUsada(id)

    /** Usos de todas las prendas, como mapa id → veces (las que no aparecen tienen 0). */
    val usosPorPrenda: Flow<Map<Long, Int>> =
        dao.vecesUsadaPorPrenda().map { filas -> filas.associate { it.prendaId to it.veces } }

    /** Inserta si id == 0, actualiza si no. Devuelve el id definitivo. */
    suspend fun guardar(prenda: Prenda): Long {
        val ahora = System.currentTimeMillis()
        return if (prenda.id == 0L) {
            dao.insert(prenda.copy(fechaAlta = ahora, fechaModificacion = ahora).asEntity())
        } else {
            dao.update(prenda.copy(fechaModificacion = ahora).asEntity())
            prenda.id
        }
    }

    suspend fun borrar(prenda: Prenda) = dao.delete(prenda.asEntity())
}
