package com.romdress.app.data.local

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Consultas agregadas (GROUP BY) para la pantalla de estadísticas (bloque D).
 * Solo lee: cruza prendas, conjunto_prenda y registros_uso sin tocar el DAO de nadie.
 */
@Dao
interface EstadisticasDao {

    // Cuántas prendas hay de cada categoría, de más a menos.
    @Query("SELECT categoria AS clave, COUNT(*) AS total FROM prendas GROUP BY categoria ORDER BY total DESC")
    fun prendasPorCategoria(): Flow<List<Recuento>>

    // Cuántas prendas hay de cada color ("#RRGGBB"), de más a menos.
    @Query("SELECT color AS clave, COUNT(*) AS total FROM prendas GROUP BY color ORDER BY total DESC")
    fun prendasPorColor(): Flow<List<Recuento>>

    // Días registrados en el calendario por mes ("2026-12"), desde el día [desde] (epochDay).
    // fecha * 86400 pasa de días a segundos para que strftime lo entienda como fecha.
    @Query(
        """
        SELECT strftime('%Y-%m', fecha * 86400, 'unixepoch') AS clave, COUNT(*) AS total
        FROM registros_uso
        WHERE fecha >= :desde
        GROUP BY clave
        ORDER BY clave
        """
    )
    fun usosPorMes(desde: Long): Flow<List<Recuento>>

    // Último día (epochDay) en que se llevó cada prenda dentro de algún conjunto. Las nunca usadas no salen.
    @Query(
        """
        SELECT cp.prenda_id AS prendaId, MAX(r.fecha) AS ultimoUso
        FROM registros_uso r
        JOIN conjunto_prenda cp ON cp.conjunto_id = r.conjunto_id
        GROUP BY cp.prenda_id
        """
    )
    fun ultimoUsoPorPrenda(): Flow<List<UltimoUso>>
}

/** Fila genérica de un GROUP BY: el valor agrupado (categoría, color o mes) y cuántas filas tiene. */
data class Recuento(val clave: String, val total: Int)

/** Fila de ultimoUsoPorPrenda: prenda → último día llevada (epochDay). */
data class UltimoUso(val prendaId: Long, val ultimoUso: Long)
