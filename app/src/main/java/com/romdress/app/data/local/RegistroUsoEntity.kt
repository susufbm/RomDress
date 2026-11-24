// Que conjunto se puso el usuario cada dia

package com.romdress.app.data.local
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "registros_uso",
    indices = [
        Index(value = ["conjunto_id"]), //acelera buscar registros por conjunto
        Index(value = ["fecha"], unique = true), // solo un registro por dia
    ],
)

data class RegistroUsoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fecha: Long,//dia guardado como numero
    @ColumnInfo(name = "conjunto_id") val conjuntoId: Long, // Conjunto que se puso ese día (columna conjunto_id).

)

