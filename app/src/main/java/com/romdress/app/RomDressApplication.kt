package com.romdress.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de Hilt. Con esta anotación Hilt genera el componente raíz
 * (SingletonComponent) del que cuelgan la base de datos, los DAO y los repositorios.
 * Hay que registrarla en el manifest con android:name=".RomDressApplication".
 */
@HiltAndroidApp
class RomDressApplication : Application()
