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

data class RegistroUiState(
    val email: String = "",
    val password: String = "",
    val repetir: String = "",
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    val errorRepetir: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false,
)

@HiltViewModel
class RegistroViewModel @Inject constructor(
    private val auth: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun onEmail(v: String) = _uiState.update { it.copy(email = v, errorEmail = null, errorGeneral = null) }
    fun onPassword(v: String) = _uiState.update { it.copy(password = v, errorPassword = null, errorGeneral = null) }
    fun onRepetir(v: String) = _uiState.update { it.copy(repetir = v, errorRepetir = null, errorGeneral = null) }

    fun registrar(onExito: () -> Unit) {
        val s = _uiState.value
        if (s.cargando) return

        val errorEmail = ValidacionCuenta.errorEmail(s.email)
        val errorPassword = ValidacionCuenta.errorPasswordNueva(s.password)
        val errorRepetir = if (s.repetir != s.password) "Las contraseñas no coinciden" else null
        if (errorEmail != null || errorPassword != null || errorRepetir != null) {
            _uiState.update {
                it.copy(errorEmail = errorEmail, errorPassword = errorPassword, errorRepetir = errorRepetir)
            }
            return
        }

        _uiState.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            auth.registro(s.email, s.password)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false) }
                    onExito()
                }
                .onFailure { e ->
                    _uiState.update {
                        // «Correo ya registrado» se muestra bajo el campo del correo; el resto, abajo.
                        if (e is AuthError.CorreoYaRegistrado) it.copy(cargando = false, errorEmail = e.message)
                        else it.copy(cargando = false, errorGeneral = (e as? AuthError)?.message ?: "Ha ocurrido un error inesperado")
                    }
                }
        }
    }
}