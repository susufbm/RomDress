package com.romdress.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CatalogoDao {

    @Query("SELECT * FROM catalogo_items WHERE codigo_barras = :codigo LIMIT 1")
    suspend fun getByCodigoBarras(codigo: String): CatalogoItemEntity?

    @Query("SELECT COUNT(*) FROM catalogo_items")
    suspend fun count(): Int

    /** IGNORE: si el JSON se recarga con códigos ya existentes, no falla ni duplica. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<CatalogoItemEntity>)
}
