package com.romdress.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Tabla `registros_uso` (versión 3 de la BD): qué conjunto se puso el usuario cada día (uno por día). */
@Entity(
    tableName = "registros_uso",
    foreignKeys = [
        ForeignKey(
            entity = ConjuntoEntity::class,   // Tabla a la que apunta: conjuntos (bloque B).
            parentColumns = ["id"],           // Columna de conjuntos.
            childColumns = ["conjunto_id"],   // Columna de esta tabla que apunta a ella.
            onDelete = ForeignKey.CASCADE,    // Si se borra el conjunto, se borran sus registros.
        ),
    ],
    indices = [
        Index(value = ["conjunto_id"]),          // Acelera buscar registros por conjunto.
        Index(value = ["fecha"], unique = true), // Solo un registro por día.
    ],
)
data class RegistroUsoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fecha: Long, // Día guardado como número (LocalDate.toEpochDay()).
    @ColumnInfo(name = "conjunto_id") val conjuntoId: Long, // Conjunto que se puso ese día (columna conjunto_id).
)
