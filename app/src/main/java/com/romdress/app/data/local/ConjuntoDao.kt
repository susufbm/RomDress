package com.romdress.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * DAO de conjuntos y de la tabla cruzada conjunto_prenda.
 * Es una clase abstracta (no interfaz) para poder tener métodos @Transaction con cuerpo.
 */
@Dao
abstract class ConjuntoDao {

    // ---- Lecturas (Flow: la UI se actualiza sola) ----

    @Transaction
    @Query("SELECT * FROM conjuntos ORDER BY favorito DESC, fecha_modif DESC")
    abstract fun getAllConZonas(): Flow<List<ConjuntoConZonas>>

    @Transaction
    @Query("SELECT * FROM conjuntos WHERE id = :id")
    abstract fun getConZonas(id: Long): Flow<ConjuntoConZonas?>

    @Transaction
    @Query("SELECT * FROM prendas WHERE id = :prendaId")
    abstract fun getPrendaConConjuntos(prendaId: Long): Flow<PrendaConConjuntos?>

    // ---- Conjuntos ----

    @Insert
    abstract suspend fun insert(conjunto: ConjuntoEntity): Long

    @Query("UPDATE conjuntos SET nombre = :nombre, fecha_modif = :ahora WHERE id = :id")
    abstract suspend fun renombrar(id: Long, nombre: String, ahora: Long)

    @Query("UPDATE conjuntos SET favorito = :favorito, fecha_modif = :ahora WHERE id = :id")
    abstract suspend fun setFavorito(id: Long, favorito: Boolean, ahora: Long)

    @Query("UPDATE conjuntos SET fecha_modif = :ahora WHERE id = :id")
    abstract suspend fun tocar(id: Long, ahora: Long)

    /** Las filas de conjunto_prenda se borran solas por el CASCADE. */
    @Query("DELETE FROM conjuntos WHERE id = :id")
    abstract suspend fun deleteById(id: Long)

    // ---- Tabla cruzada ----

    /** Como la clave es (conjunto_id, zona), si la zona ya tenía prenda se sustituye. */
    @Upsert
    abstract suspend fun upsertEnlace(enlace: ConjuntoPrendaEntity)

    @Query("DELETE FROM conjunto_prenda WHERE conjunto_id = :conjuntoId AND zona = :zona")
    abstract suspend fun deleteEnlace(conjuntoId: Long, zona: String)

    @Transaction
    open suspend fun ponerPrenda(conjuntoId: Long, zona: String, prendaId: Long, ahora: Long) {
        upsertEnlace(ConjuntoPrendaEntity(conjuntoId = conjuntoId, prendaId = prendaId, zona = zona))
        tocar(conjuntoId, ahora)
    }

    @Transaction
    open suspend fun quitarPrenda(conjuntoId: Long, zona: String, ahora: Long) {
        deleteEnlace(conjuntoId, zona)
        tocar(conjuntoId, ahora)
    }
}
