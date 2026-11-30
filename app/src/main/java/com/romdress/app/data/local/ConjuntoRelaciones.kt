package com.romdress.app.data.local

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

/*
 * Clases de resultado de las consultas @Relation del bloque B. No son tablas:
 * Room las rellena haciendo una consulta por cada @Relation (por eso los métodos
 * del DAO que las devuelven llevan @Transaction).
 */

/** Una fila de conjunto_prenda junto con la prenda a la que apunta. */
data class ConjuntoPrendaConPrenda(
    @Embedded val enlace: ConjuntoPrendaEntity,
    @Relation(parentColumn = "prenda_id", entityColumn = "id")
    val prenda: PrendaEntity?,
)

/**
 * Un conjunto con sus prendas **y la zona de cada una**.
 *
 * Una @Relation con @Junction devolvería solo la lista de prendas y perdería el atributo
 * `zona` de la tabla cruzada. Por eso aquí la relación apunta a la propia tabla cruzada
 * (entity = ConjuntoPrendaEntity) y cada fila trae anidada su prenda.
 */
data class ConjuntoConZonas(
    @Embedded val conjunto: ConjuntoEntity,
    @Relation(
        entity = ConjuntoPrendaEntity::class,
        parentColumn = "id",
        entityColumn = "conjunto_id",
    )
    val zonas: List<ConjuntoPrendaConPrenda>,
)

/**
 * El otro sentido del muchos a muchos: una prenda con los conjuntos en los que aparece.
 * Aquí la zona no hace falta, así que basta con @Relation + @Junction sobre la tabla cruzada.
 */
data class PrendaConConjuntos(
    @Embedded val prenda: PrendaEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = ConjuntoPrendaEntity::class,
            parentColumn = "prenda_id",
            entityColumn = "conjunto_id",
        ),
    )
    val conjuntos: List<ConjuntoEntity>,
)
