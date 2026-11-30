package com.romdress.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroUsoDao{

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(registro: RegistroUsoEntity)

    @Delete
    suspend fun borrar(registro: RegistroUsoEntity)

    @Query("SELECT * FROM registros_uso WHERE fecha BETWEEN :desde AND :hasta ORDER BY fecha")
    fun registrosEntre(desde: Long, hasta: Long): Flow<List<RegistroUsoEntity>>

    @Query("SELECT * FROM registros_uso WHERE fecha = :dia")
    fun registroDelDia(dia: Long): Flow<RegistroUsoEntity?>

    @Query("SELECT COUNT(*) FROM registros_uso WHERE conjunto_id = :conjuntoId")
    fun vecesUsado(conjuntoId: Long): Flow<Int>

}


