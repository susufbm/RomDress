package com.romdress.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * ÚNICO fichero que tocan varios bloques. Cada uno añade su entidad y sube la versión
 * por Issue, en este orden: v1 A (Prenda) · v2 B (Conjunto, ConjuntoPrenda) · v3 D (RegistroUso) · v4 A (CatalogoItem).
 */
@Database(
    entities = [
        PrendaEntity::class,
        ConjuntoEntity::class,
        ConjuntoPrendaEntity::class,
        RegistroUsoEntity::class,
        CatalogoItemEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
abstract class RomDressDatabase : RoomDatabase() {
    abstract fun prendaDao(): PrendaDao
    abstract fun conjuntoDao(): ConjuntoDao
    abstract fun registroUsoDao(): RegistroUsoDao
    abstract fun catalogoDao(): CatalogoDao
    abstract fun estadisticasDao(): EstadisticasDao // Bloque D: solo consultas, no cambia el esquema.
}
