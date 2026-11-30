package com.romdress.app.ui.screens.cuenta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romdress.app.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Decide adónde va la app al arrancar. Solo conoce la interfaz AuthRepository:
 * funciona igual con la versión local que con Firebase.
 */
@HiltViewModel
class SplashViewModel @Inject constructor(
    authRepository: AuthRepository,
) : ViewModel() {

    /** null mientras se lee la sesión; después, true (hay sesión) o false (no la hay). */
    val haySesion: StateFlow<Boolean?> = authRepository.usuarioActual
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}