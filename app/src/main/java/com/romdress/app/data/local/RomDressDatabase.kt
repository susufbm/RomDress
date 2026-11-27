package com.romdress.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * ÚNICO fichero que tocan varios bloques. Cada uno añade su entidad y sube la versión
 * por Issue, en este orden: v1 A (Prenda, CatalogoItem) · v2 B (Conjunto, ConjuntoPrenda) · v3 D (RegistroUso).
 */
@Database(
    entities = [PrendaEntity::class, ConjuntoEntity::class, ConjuntoPrendaEntity::class, RegistroUsoEntity::class],
    version = 3,
    exportSchema = true,
)
abstract class RomDressDatabase : RoomDatabase() {
    abstract fun prendaDao(): PrendaDao
    abstract fun conjuntoDao(): ConjuntoDao
    abstract fun registroUsoDao(): RegistroUsoDao
}
