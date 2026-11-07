package com.romdress.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabla `conjuntos` (bloque B, versión 2 de la BD). Solo guarda los datos del conjunto;
 * qué prenda va en cada zona está en la tabla cruzada `conjunto_prenda`.
 */
@Entity(
    tableName = "conjuntos",
    indices = [Index(value = ["uuid"], unique = true)],
)
data class ConjuntoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String,
    val nombre: String,
    val favorito: Boolean,
    @ColumnInfo(name = "fecha_alta") val fechaAlta: Long,
    @ColumnInfo(name = "fecha_modif") val fechaModificacion: Long,
)
