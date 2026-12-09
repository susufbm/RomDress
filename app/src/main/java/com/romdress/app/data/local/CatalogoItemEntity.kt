package com.romdress.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabla `catalogo_items`: solo de consulta, sin relación con el resto. Clave = código de barras. */
@Entity(tableName = "catalogo_items")
data class CatalogoItemEntity(
    @PrimaryKey @ColumnInfo(name = "codigo_barras") val codigoBarras: String,
    val nombre: String,
    val tienda: String,
    val referencia: String,
    val categoria: String,
    val precio: Double,
    val color: String,
    val temporada: String,
    val estilo: String,
)
