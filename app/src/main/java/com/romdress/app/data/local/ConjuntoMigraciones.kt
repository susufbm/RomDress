package com.romdress.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v1 → v2 (bloque B): crea `conjuntos` y la tabla cruzada `conjunto_prenda`.
 * Las prendas de la v1 no se tocan. El SQL es el mismo que genera Room para
 * ConjuntoEntity y ConjuntoPrendaEntity (se puede comparar con app/schemas/…/2.json).
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `conjuntos` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `uuid` TEXT NOT NULL,
                `nombre` TEXT NOT NULL,
                `favorito` INTEGER NOT NULL,
                `fecha_alta` INTEGER NOT NULL,
                `fecha_modif` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_conjuntos_uuid` ON `conjuntos` (`uuid`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `conjunto_prenda` (
                `conjunto_id` INTEGER NOT NULL,
                `prenda_id` INTEGER NOT NULL,
                `zona` TEXT NOT NULL,
                PRIMARY KEY(`conjunto_id`, `zona`),
                FOREIGN KEY(`conjunto_id`) REFERENCES `conjuntos`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`prenda_id`) REFERENCES `prendas`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_conjunto_prenda_conjunto_id` ON `conjunto_prenda` (`conjunto_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_conjunto_prenda_prenda_id` ON `conjunto_prenda` (`prenda_id`)")
    }
}
