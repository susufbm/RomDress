package com.romdress.app.data.local

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Módulo Hilt del bloque D: saca RegistroUsoDao de la base de datos que provee DatabaseModule.
 * Va aparte para no tocar el módulo compartido (igual que ConjuntoDaoModule).
 */
@Module
@InstallIn(SingletonComponent::class)
object RegistroUsoDaoModule {

    // Le dice a Hilt cómo conseguir un RegistroUsoDao: pidiéndoselo a la base de datos.
    @Provides
    fun provideRegistroUsoDao(db: RomDressDatabase): RegistroUsoDao = db.registroUsoDao()
}
