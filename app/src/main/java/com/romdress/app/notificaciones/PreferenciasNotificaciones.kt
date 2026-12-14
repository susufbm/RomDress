package com.romdress.app.notificaciones

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Fichero de DataStore propio del bloque D, separado del de Ajustes de C.
private val Context.notificacionesDataStore: DataStore<Preferences> by preferencesDataStore(name = "notificaciones")

/** Guarda si el usuario ha activado los recordatorios (sobrevive a cerrar la app). */
@Singleton
class PreferenciasNotificaciones @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore = context.notificacionesDataStore

    // true si los recordatorios están activados; si el fichero falla al leerse, se toman como desactivados.
    val activadas: Flow<Boolean> = dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[ACTIVADAS] ?: false }

    suspend fun setActivadas(valor: Boolean) {
        dataStore.edit { it[ACTIVADAS] = valor }
    }

    private companion object {
        val ACTIVADAS = booleanPreferencesKey("activadas")
    }
}
