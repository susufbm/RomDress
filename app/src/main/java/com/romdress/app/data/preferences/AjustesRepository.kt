package com.romdress.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.romdress.app.domain.Moneda
import com.romdress.app.domain.Tema
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Fichero de DataStore de los ajustes. Son del dispositivo: se conservan al cerrar sesión. */
private val Context.ajustesDataStore: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

/**
 * Ajustes de la app guardados en DataStore. Se exponen como Flow:
 * al cambiar el tema, toda la app se repinta sola.
 */
@Singleton
class AjustesRepository @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore = context.ajustesDataStore

    /** Si falla la lectura del fichero, se usan los valores por defecto en vez de cerrar la app. */
    private val prefs: Flow<Preferences> = dataStore.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    val tema: Flow<Tema> = prefs.map { it[TEMA].aEnum(Tema.SISTEMA) }
    val moneda: Flow<Moneda> = prefs.map { it[MONEDA].aEnum(Moneda.EUR) }

    /**
     * Silueta del monigote del probador. Se guarda solo el nombre (p. ej. "CLASICA"):
     * TipoSilueta es de la UI del probador y la capa de datos no debe depender de la UI.
     * null = el usuario aún no ha elegido; el probador usa su valor por defecto.
     */
    val silueta: Flow<String?> = prefs.map { it[SILUETA] }

    /** Ruta de la foto de cuerpo entero del usuario para el probador con IA (experimento). */
    val fotoUsuario: Flow<String?> = prefs.map { it[FOTO_USUARIO] }

    suspend fun setTema(tema: Tema) {
        dataStore.edit { it[TEMA] = tema.name }
    }

    suspend fun setMoneda(moneda: Moneda) {
        dataStore.edit { it[MONEDA] = moneda.name }
    }

    suspend fun setSilueta(nombre: String) {
        dataStore.edit { it[SILUETA] = nombre }
    }

    suspend fun setFotoUsuario(ruta: String?) {
        dataStore.edit { if (ruta == null) it.remove(FOTO_USUARIO) else it[FOTO_USUARIO] = ruta }
    }

    private companion object {
        val TEMA = stringPreferencesKey("tema")
        val MONEDA = stringPreferencesKey("moneda")
        val SILUETA = stringPreferencesKey("silueta")
        val FOTO_USUARIO = stringPreferencesKey("foto_usuario")
    }
}

/** Texto guardado → enum. Un valor desconocido (p. ej. renombrado) da el valor por defecto, no un cierre. */
private inline fun <reified T : Enum<T>> String?.aEnum(porDefecto: T): T =
    enumValues<T>().firstOrNull { it.name == this } ?: porDefecto