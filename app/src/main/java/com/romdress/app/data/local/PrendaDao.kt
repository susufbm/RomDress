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

    @Insert
    suspend fun insert(prenda: PrendaEntity): Long

    @Update
    suspend fun update(prenda: PrendaEntity)

    @Delete
    suspend fun delete(prenda: PrendaEntity)
}
