package com.romdress.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v2 → v3 (bloque D): crea la tabla `registros_uso` del calendario.
 * Las prendas y los conjuntos de la v2 no se tocan. El SQL es el que genera Room para RegistroUsoEntity.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Crea la tabla con su clave foránea a conjuntos.
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `registros_uso` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `fecha` INTEGER NOT NULL,
                `conjunto_id` INTEGER NOT NULL,
                FOREIGN KEY(`conjunto_id`) REFERENCES `conjuntos`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        // Crea los dos índices: por conjunto y uno único por fecha.
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_registros_uso_conjunto_id` ON `registros_uso` (`conjunto_id`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_registros_uso_fecha` ON `registros_uso` (`fecha`)")
    }
}
