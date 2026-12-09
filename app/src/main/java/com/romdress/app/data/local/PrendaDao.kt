package com.romdress.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Las listas se exponen como Flow: la UI se actualiza sola cuando cambia la tabla.
 * Las escrituras son suspend y se lanzan desde viewModelScope.
 */
@Dao
interface PrendaDao {

    @Query("SELECT * FROM prendas ORDER BY fecha_alta DESC")
    fun getAll(): Flow<List<PrendaEntity>>

    @Query("SELECT * FROM prendas WHERE id = :id")
    fun getById(id: Long): Flow<PrendaEntity?>

    @Query("SELECT * FROM prendas WHERE codigo_barras = :codigo LIMIT 1")
    suspend fun getByCodigoBarras(codigo: String): PrendaEntity?

    /**
     * Veces que se ha llevado una prenda: cada día del calendario (registros_uso) en que el conjunto
     * puesto contenía la prenda (conjunto_prenda). Es la base del coste por uso.
     */
    @Query(
        """
        SELECT COUNT(r.id) FROM registros_uso r
        JOIN conjunto_prenda cp ON cp.conjunto_id = r.conjunto_id
        WHERE cp.prenda_id = :prendaId
        """
    )
    fun vecesUsada(prendaId: Long): Flow<Int>

    /** Lo mismo para todas las prendas a la vez (para ordenar el armario). Solo salen las que tienen algún uso. */
    @Query(
        """
        SELECT cp.prenda_id AS prendaId, COUNT(r.id) AS veces FROM registros_uso r
        JOIN conjunto_prenda cp ON cp.conjunto_id = r.conjunto_id
        GROUP BY cp.prenda_id
        """
    )
    fun vecesUsadaPorPrenda(): Flow<List<UsoPrenda>>

    @Insert
    suspend fun insert(prenda: PrendaEntity): Long

    @Update
    suspend fun update(prenda: PrendaEntity)

    @Delete
    suspend fun delete(prenda: PrendaEntity)
}

/** Fila de la consulta de usos agregados: prenda → número de días llevada. */
data class UsoPrenda(val prendaId: Long, val veces: Int)
