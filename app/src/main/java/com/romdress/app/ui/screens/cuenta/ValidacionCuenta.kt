package com.romdress.app.ui.screens.cuenta

/**
 * Reglas de validación compartidas por login y registro.
 * Sin dependencias de Android, así se pueden probar con un test unitario normal.
 */
object ValidacionCuenta {

    private val formatoEmail = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun errorEmail(email: String): String? = when {
        email.isBlank() -> "Escribe tu correo"
        !formatoEmail.matches(email.trim()) -> "El correo no es válido"
        else -> null
    }

    /** Solo para el registro: en el login no se exige longitud, solo que no esté vacía. */
    fun errorPasswordNueva(password: String): String? =
        if (password.length < 6) "Mínimo 6 caracteres" else null
}