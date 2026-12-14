package com.romdress.app.data

import com.romdress.app.data.local.EstadisticasDao
import com.romdress.app.domain.Categoria
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Datos agregados para la pantalla de estadísticas. Convierte las filas del DAO (texto y números)
 * en tipos de la app: Categoria, YearMonth y LocalDate.
 */
@Singleton
class EstadisticasRepository @Inject constructor(
    private val dao: EstadisticasDao,
) {
    // Prendas por categoría; si en la tabla hubiera una categoría que ya no existe en el enum, se ignora.
    val prendasPorCategoria: Flow<List<Pair<Categoria, Int>>> =
        dao.prendasPorCategoria().map { filas ->
            filas.mapNotNull { fila ->
                Categoria.entries.firstOrNull { it.name == fila.clave }?.let { it to fila.total }
            }
        }

    // Prendas por color ("#RRGGBB").
    val prendasPorColor: Flow<List<Pair<String, Int>>> =
        dao.prendasPorColor().map { filas -> filas.map { it.clave to it.total } }

    // Último día llevada de cada prenda: id → fecha. Las nunca usadas no están en el mapa.
    val ultimoUsoPorPrenda: Flow<Map<Long, LocalDate>> =
        dao.ultimoUsoPorPrenda().map { filas -> filas.associate { it.prendaId to LocalDate.ofEpochDay(it.ultimoUso) } }

    /** Días registrados en cada uno de los últimos [meses] meses, incluido el actual; los meses sin registros salen con 0. */
    fun usosPorMes(meses: Int): Flow<List<Pair<YearMonth, Int>>> {
        val primero = YearMonth.now().minusMonths((meses - 1).toLong())
        return dao.usosPorMes(primero.atDay(1).toEpochDay()).map { filas ->
            val porMes = filas.associate { YearMonth.parse(it.clave) to it.total } // "2026-12" → YearMonth.
            (0 until meses).map { i -> primero.plusMonths(i.toLong()).let { mes -> mes to (porMes[mes] ?: 0) } }
        }
    }
}
