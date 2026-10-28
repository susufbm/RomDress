package com.romdress.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabla `prendas`. Columnas en snake_case y sin tildes.
 * Los enums se guardan como texto (su `name`) y se convierten en PrendaMappers.
 */
@Entity(
    tableName = "prendas",
    indices = [
        Index(value = ["uuid"], unique = true),
        Index(value = ["codigo_barras"]),
    ],
)
data class PrendaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String,
    val nombre: String,
    val categoria: String,
    val color: String,
    val tienda: String?,
    val referencia: String?,
    @ColumnInfo(name = "codigo_barras") val codigoBarras: String?,
    val precio: Double?,
    val temporada: String,
    val estilo: String,
    @ColumnInfo(name = "ruta_foto") val rutaFoto: String?,
    @ColumnInfo(name = "fecha_alta") val fechaAlta: Long,
    @ColumnInfo(name = "fecha_modif") val fechaModificacion: Long,
)
