package com.romdress.app.data.local

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Módulo Hilt del catálogo (bloque A): saca CatalogoDao de la base de datos de DatabaseModule. */
@Module
@InstallIn(SingletonComponent::class)
object CatalogoDaoModule {

    @Provides
    fun provideCatalogoDao(db: RomDressDatabase): CatalogoDao = db.catalogoDao()
}
