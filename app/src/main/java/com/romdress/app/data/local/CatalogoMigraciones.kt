package com.romdress.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v3 → v4 (bloque A): crea la tabla `catalogo_items` para el escáner.
 * No toca prendas, conjuntos ni registros. El SQL es el que genera Room para CatalogoItemEntity.
 */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `catalogo_items` (
                `codigo_barras` TEXT NOT NULL,
                `nombre` TEXT NOT NULL,
                `tienda` TEXT NOT NULL,
                `referencia` TEXT NOT NULL,
                `categoria` TEXT NOT NULL,
                `precio` REAL NOT NULL,
                `color` TEXT NOT NULL,
                `temporada` TEXT NOT NULL,
                `estilo` TEXT NOT NULL,
                PRIMARY KEY(`codigo_barras`)
            )
            """.trimIndent(),
        )
    }
}
