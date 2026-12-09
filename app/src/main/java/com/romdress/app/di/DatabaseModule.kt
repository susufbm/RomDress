package com.romdress.app.di

import android.content.Context
import androidx.room.Room
import com.romdress.app.data.local.MIGRATION_1_2
import com.romdress.app.data.local.MIGRATION_2_3
import com.romdress.app.data.local.MIGRATION_3_4
import com.romdress.app.data.local.PrendaDao
import com.romdress.app.data.local.RomDressDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt no sabe construir RomDressDatabase (necesita un Context y Room.databaseBuilder),
 * así que se lo explicamos aquí. Los DAO de cada bloque se proveen en su propio módulo
 * (ConjuntoDaoModule, RegistroUsoDaoModule).
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RomDressDatabase =
        Room.databaseBuilder(context, RomDressDatabase::class.java, "romdress.db")
            // v1 (A) → v2 (B: conjuntos) → v3 (D: registros de uso) → v4 (A: catálogo). Los esquemas están en app/schemas/.
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .build()

    @Provides
    fun providePrendaDao(db: RomDressDatabase): PrendaDao = db.prendaDao()
}
