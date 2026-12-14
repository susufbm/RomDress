package com.romdress.app.data

import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.romdress.app.domain.Usuario
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Implementación de AuthRepository con Firebase Authentication (correo y contraseña).
 * Las cuentas viven en Firebase, así que la misma cuenta sirve en varios móviles.
 * Los errores de Firebase se traducen a AuthError: la UI muestra lo mismo que con la versión local.
 */
@Singleton
class AuthRepositoryFirebase @Inject constructor() : AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    /**
     * Firebase avisa con un listener cada vez que se inicia o se cierra sesión.
     * callbackFlow lo convierte en un Flow; awaitClose quita el listener cuando nadie escucha.
     */
    override val usuarioActual: Flow<Usuario?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.aUsuario())
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun registro(email: String, password: String): Result<Usuario> = conErrores {
        // Firebase deja la sesión iniciada al crear la cuenta, igual que la versión local.
        val resultado = auth.createUserWithEmailAndPassword(email.trim(), password).esperar()
        resultado.user?.aUsuario() ?: throw AuthError.Desconocido()
    }

    override suspend fun login(email: String, password: String): Result<Usuario> = conErrores {
        val resultado = auth.signInWithEmailAndPassword(email.trim(), password).esperar()
        resultado.user?.aUsuario() ?: throw AuthError.Desconocido()
    }

    override suspend fun logout() {
        auth.signOut()
    }

    /** Firebase envía el correo de recuperación. Si el correo no existe, no lo revela (protección activada en la consola). */
    override suspend fun recuperarPassword(email: String): Result<Unit> = conErrores {
        auth.sendPasswordResetEmail(email.trim()).esperar()
        Unit
    }

    // ---- Auxiliares ----

    private fun FirebaseUser.aUsuario() = Usuario(uid = uid, email = email.orEmpty())

    /** Convierte una Task de Firebase en una función suspend (espera el resultado sin bloquear el hilo). */
    private suspend fun <T> Task<T>.esperar(): T = suspendCancellableCoroutine { cont ->
        addOnCompleteListener { tarea ->
            val error = tarea.exception
            when {
                error != null -> cont.resumeWithException(error)
                tarea.isCanceled -> cont.cancel()
                else -> cont.resume(tarea.result)
            }
        }
    }

    private inline fun <T> conErrores(bloque: () -> T): Result<T> = try {
        Result.success(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(traducir(e))
    }

    /** Excepciones de Firebase → AuthError. El orden importa: WeakPassword es un tipo de InvalidCredentials. */
    private fun traducir(e: Exception): AuthError = when (e) {
        is AuthError -> e
        is FirebaseAuthUserCollisionException -> AuthError.CorreoYaRegistrado()
        is FirebaseAuthWeakPasswordException -> AuthError.PasswordDebil()
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException -> AuthError.CredencialesIncorrectas()
        is FirebaseTooManyRequestsException -> AuthError.DemasiadosIntentos()
        is FirebaseNetworkException -> AuthError.SinConexion()
        else -> AuthError.Desconocido(e)
    }
}