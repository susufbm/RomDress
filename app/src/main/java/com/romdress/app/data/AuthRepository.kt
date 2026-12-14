package com.romdress.app.data

import com.romdress.app.domain.Usuario
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de autenticación del bloque C. Tiene dos implementaciones intercambiables:
 * AuthRepositoryLocal (DataStore) y, más adelante, AuthRepositoryFirebase.
 * Las pantallas solo conocen esta interfaz: cambiar de una a otra es tocar una línea en el módulo de Hilt.
 */
interface AuthRepository {
    /** null = no hay sesión. Vuelve a emitir cada vez que se inicia o se cierra sesión. */
    val usuarioActual: Flow<Usuario?>

    suspend fun login(email: String, password: String): Result<Usuario>
    suspend fun registro(email: String, password: String): Result<Usuario>
    suspend fun logout()
    suspend fun recuperarPassword(email: String): Result<Unit>
}

/**
 * Errores comunes a las dos implementaciones: la UI muestra el mismo mensaje
 * tanto si el fallo viene de DataStore como de Firebase.
 */
sealed class AuthError(mensaje: String, causa: Throwable? = null) : Exception(mensaje, causa) {
    class CorreoYaRegistrado : AuthError("Ya existe una cuenta con ese correo")
    class CredencialesIncorrectas : AuthError("Correo o contraseña incorrectos")
    class SinConexion : AuthError("Sin conexión. Inténtalo de nuevo")
    class PasswordDebil : AuthError("La contraseña no cumple los requisitos de seguridad")
    class DemasiadosIntentos : AuthError("Demasiados intentos. Espera unos minutos y vuelve a probar")
    class Desconocido(causa: Throwable? = null) : AuthError("Ha ocurrido un error inesperado", causa)
}