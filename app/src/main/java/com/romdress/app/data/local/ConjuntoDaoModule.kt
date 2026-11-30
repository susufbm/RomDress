package com.romdress.app.data.local

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Módulo Hilt del bloque B: saca ConjuntoDao de la base de datos que provee DatabaseModule.
 * Va aparte para no tocar el módulo compartido.
 */
@Module
@InstallIn(SingletonComponent::class)
object ConjuntoDaoModule {

    @Provides
    fun provideConjuntoDao(db: RomDressDatabase): ConjuntoDao = db.conjuntoDao()
}
