package com.romdress.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.romdress.app.domain.Usuario
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

/** Fichero de DataStore solo para las cuentas locales (los ajustes irán en otro). */
private val Context.cuentaDataStore: DataStore<Preferences> by preferencesDataStore(name = "cuenta_local")

/** Cómo se guarda cada cuenta dentro de DataStore. Nunca sale de esta clase. */
@Serializable
private data class CuentaLocal(
    val uid: String,
    val email: String,
    /** Sal aleatoria en Base64. */
    val sal: String,
    /** Hash PBKDF2 de la contraseña en Base64. La contraseña nunca se guarda en claro. */
    val hash: String,
)

/**
 * Implementación local de AuthRepository: las cuentas viven en el propio móvil, en DataStore.
 * Permite tener login y registro funcionando sin Firebase. Para pasar a Firebase
 * solo hay que cambiar una línea en AuthRepositoryModule.
 */
@Singleton
class AuthRepositoryLocal @Inject constructor(
    @ApplicationContext context: Context,
) : AuthRepository {

    private val dataStore = context.cuentaDataStore

    override val usuarioActual: Flow<Usuario?> = dataStore.data.map { prefs ->
        val uid = prefs[SESION_UID] ?: return@map null
        leerCuentas(prefs).firstOrNull { it.uid == uid }?.let { Usuario(it.uid, it.email) }
    }

    override suspend fun registro(email: String, password: String): Result<Usuario> = conErrores {
        val correo = normalizar(email)
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val cuenta = CuentaLocal(
            uid = UUID.randomUUID().toString(),
            email = correo,
            sal = sal.aBase64(),
            hash = calcularHash(password, sal).aBase64(),
        )
        dataStore.edit { prefs ->
            val cuentas = leerCuentas(prefs)
            // Si se lanza aquí dentro, DataStore no guarda nada.
            if (cuentas.any { it.email == correo }) throw AuthError.CorreoYaRegistrado()
            prefs[CUENTAS] = json.encodeToString(serializador, cuentas + cuenta)
            prefs[SESION_UID] = cuenta.uid // tras registrarse, la sesión queda iniciada
        }
        Usuario(cuenta.uid, cuenta.email)
    }

    override suspend fun login(email: String, password: String): Result<Usuario> = conErrores {
        val correo = normalizar(email)
        val cuenta = leerCuentas(dataStore.data.first()).firstOrNull { it.email == correo }
            ?: throw AuthError.CredencialesIncorrectas()
        val hash = calcularHash(password, cuenta.sal.deBase64())
        // Mismo error si no existe el correo o si falla la contraseña: no revelamos qué cuentas existen.
        if (!MessageDigest.isEqual(hash, cuenta.hash.deBase64())) throw AuthError.CredencialesIncorrectas()
        dataStore.edit { it[SESION_UID] = cuenta.uid }
        Usuario(cuenta.uid, cuenta.email)
    }

    override suspend fun logout() {
        dataStore.edit { it.remove(SESION_UID) }
    }

    /** En local no hay correo que enviar. Firebase sí lo enviará; la UI es la misma. */
    override suspend fun recuperarPassword(email: String): Result<Unit> = conErrores { }

    // ---- Auxiliares ----

    private fun leerCuentas(prefs: Preferences): List<CuentaLocal> =
        prefs[CUENTAS]
            ?.let { runCatching { json.decodeFromString(serializador, it) }.getOrNull() }
            .orEmpty()

    private fun normalizar(email: String) = email.trim().lowercase()

    /** PBKDF2 es lento a propósito: se calcula fuera del hilo principal. */
    private suspend fun calcularHash(password: String, sal: ByteArray): ByteArray =
        withContext(Dispatchers.Default) {
            val spec = PBEKeySpec(password.toCharArray(), sal, ITERACIONES, 256)
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        }

    /** AuthError pasa tal cual; cualquier otro fallo (disco, JSON…) se convierte en Desconocido. */
    private inline fun <T> conErrores(bloque: () -> T): Result<T> = try {
        Result.success(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: AuthError) {
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(AuthError.Desconocido(e))
    }

    private fun ByteArray.aBase64(): String = Base64.getEncoder().encodeToString(this)
    private fun String.deBase64(): ByteArray = Base64.getDecoder().decode(this)

    private companion object {
        val CUENTAS = stringPreferencesKey("cuentas")
        val SESION_UID = stringPreferencesKey("sesion_uid")
        const val ITERACIONES = 120_000
        val json = Json { ignoreUnknownKeys = true }
        val serializador = ListSerializer(CuentaLocal.serializer())
    }
}