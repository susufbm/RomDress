package com.romdress.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Tabla cruzada `conjunto_prenda`: la relación muchos a muchos entre conjuntos y prendas,
 * con un atributo propio, la `zona` que ocupa la prenda dentro del conjunto.
 *
 * - Clave primaria (conjunto_id, zona): un conjunto tiene como mucho una prenda por zona.
 *   Cambiar la prenda de una zona es sobrescribir la fila (upsert).
 * - Una misma prenda puede estar en muchos conjuntos.
 * - onDelete = CASCADE en las dos claves ajenas: si se borra el conjunto o la prenda,
 *   la fila desaparece sola y no quedan enlaces huérfanos.
 */
@Entity(
    tableName = "conjunto_prenda",
    primaryKeys = ["conjunto_id", "zona"],
    foreignKeys = [
        ForeignKey(
            entity = ConjuntoEntity::class,
            parentColumns = ["id"],
            childColumns = ["conjunto_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PrendaEntity::class,
            parentColumns = ["id"],
            childColumns = ["prenda_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["conjunto_id"]),
        Index(value = ["prenda_id"]),
    ],
)
data class ConjuntoPrendaEntity(
    @ColumnInfo(name = "conjunto_id") val conjuntoId: Long,
    @ColumnInfo(name = "prenda_id") val prendaId: Long,
    /** Nombre del enum Zona (CABEZA, TORSO, PIERNAS, PIES). */
    val zona: String,
)
