package com.romdress.app.di

import android.content.Context
import androidx.room.Room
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
 * así que se lo explicamos aquí. Los DAO salen de la base de datos.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RomDressDatabase =
        Room.databaseBuilder(context, RomDressDatabase::class.java, "romdress.db")
            // Solo en desarrollo: si cambia la versión sin Migration, borra y recrea.
            // Se quita antes de la Demo 1 (10 nov) y se escriben las migraciones reales.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun providePrendaDao(db: RomDressDatabase): PrendaDao = db.prendaDao()
}
