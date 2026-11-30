package com.romdress.app.data

import com.romdress.app.data.local.ConjuntoDao
import com.romdress.app.data.local.asEntity
import com.romdress.app.data.local.asExternalModel
import com.romdress.app.domain.Conjunto
import com.romdress.app.domain.Zona
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Frontera entre datos y UI del bloque B: devuelve siempre Conjunto (dominio),
 * nunca las entidades de Room. Las pantallas de conjuntos y el probador solo hablan con esto.
 */
@Singleton
class ConjuntoRepository @Inject constructor(
    private val dao: ConjuntoDao,
) {
    /** Todos los conjuntos con sus prendas por zona; favoritos primero, luego los últimos tocados. */
    val conjuntos: Flow<List<Conjunto>> =
        dao.getAllConZonas().map { lista -> lista.map { it.asExternalModel() } }

    fun getById(id: Long): Flow<Conjunto?> =
        dao.getConZonas(id).map { it?.asExternalModel() }

    /**
     * Conjuntos en los que aparece una prenda (sin sus prendas cargadas).
     * Útil para avisar antes de borrar una prenda o para estadísticas.
     */
    fun conjuntosConPrenda(prendaId: Long): Flow<List<Conjunto>> =
        dao.getPrendaConConjuntos(prendaId).map { resultado ->
            resultado?.conjuntos.orEmpty().map { it.asExternalModel() }
        }

    /** Crea un conjunto vacío y devuelve su id. */
    suspend fun crear(nombre: String): Long {
        val ahora = System.currentTimeMillis()
        val nuevo = Conjunto(nombre = nombre.trim(), fechaAlta = ahora, fechaModificacion = ahora)
        return dao.insert(nuevo.asEntity())
    }

    suspend fun renombrar(id: Long, nombre: String) =
        dao.renombrar(id, nombre.trim(), System.currentTimeMillis())

    suspend fun setFavorito(id: Long, favorito: Boolean) =
        dao.setFavorito(id, favorito, System.currentTimeMillis())

    /** Pone (o cambia) la prenda de una zona. */
    suspend fun ponerPrenda(conjuntoId: Long, zona: Zona, prendaId: Long) =
        dao.ponerPrenda(conjuntoId, zona.name, prendaId, System.currentTimeMillis())

    suspend fun quitarPrenda(conjuntoId: Long, zona: Zona) =
        dao.quitarPrenda(conjuntoId, zona.name, System.currentTimeMillis())

    suspend fun borrar(id: Long) = dao.deleteById(id)
}
