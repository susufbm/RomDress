package com.romdress.app.data.local

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Módulo Hilt del bloque D: saca EstadisticasDao de la base de datos (igual que RegistroUsoDaoModule). */
@Module
@InstallIn(SingletonComponent::class)
object EstadisticasDaoModule {

    // Le dice a Hilt cómo conseguir un EstadisticasDao: pidiéndoselo a la base de datos.
    @Provides
    fun provideEstadisticasDao(db: RomDressDatabase): EstadisticasDao = db.estadisticasDao()
}
