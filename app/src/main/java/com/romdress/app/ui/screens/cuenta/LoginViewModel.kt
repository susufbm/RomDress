package com.romdress.app.ui.screens.cuenta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romdress.app.data.AuthError
import com.romdress.app.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Estado inmutable de la pantalla de login. La UI solo lee esto. */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    /** Error que no es de un campo concreto (credenciales incorrectas, sin red…). */
    val errorGeneral: String? = null,
    /** Aviso informativo, p. ej. tras pedir recuperar la contraseña. */
    val mensaje: String? = null,
    val cargando: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmail(v: String) = _uiState.update { it.copy(email = v, errorEmail = null, errorGeneral = null) }
    fun onPassword(v: String) = _uiState.update { it.copy(password = v, errorPassword = null, errorGeneral = null) }

    fun login(onExito: () -> Unit) {
        val s = _uiState.value
        if (s.cargando) return // evita el doble toque

        val errorEmail = ValidacionCuenta.errorEmail(s.email)
        val errorPassword = if (s.password.isEmpty()) "Escribe tu contraseña" else null
        if (errorEmail != null || errorPassword != null) {
            _uiState.update { it.copy(errorEmail = errorEmail, errorPassword = errorPassword) }
            return
        }

        _uiState.update { it.copy(cargando = true, errorGeneral = null, mensaje = null) }
        viewModelScope.launch {
            auth.login(s.email, s.password)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false) }
                    onExito()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(cargando = false, errorGeneral = mensajeDe(e)) }
                }
        }
    }

    fun recuperarPassword() {
        val s = _uiState.value
        val errorEmail = ValidacionCuenta.errorEmail(s.email)
        if (errorEmail != null) {
            _uiState.update { it.copy(errorEmail = errorEmail) }
            return
        }
        viewModelScope.launch {
            auth.recuperarPassword(s.email)
                .onSuccess {
                    // Mismo mensaje exista o no la cuenta: no revelamos qué correos están registrados.
                    _uiState.update {
                        it.copy(errorGeneral = null, mensaje = "Si existe una cuenta con ese correo, te llegará un enlace para cambiar la contraseña")
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(errorGeneral = mensajeDe(e)) } }
        }
    }

    private fun mensajeDe(e: Throwable): String =
        (e as? AuthError)?.message ?: "Ha ocurrido un error inesperado"
}