package com.romdress.app.ui.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romdress.app.notificaciones.PreferenciasNotificaciones
import com.romdress.app.notificaciones.ProgramadorNotificaciones
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Lógica del ajuste de recordatorios: guarda la preferencia y programa o cancela los trabajos de WorkManager. */
@HiltViewModel
class RecordatoriosViewModel @Inject constructor(
    private val preferencias: PreferenciasNotificaciones,
    private val programador: ProgramadorNotificaciones,
) : ViewModel() {

    // Estado del interruptor, leído de DataStore.
    val activados: StateFlow<Boolean> =
        preferencias.activadas.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    // Se llama con el permiso ya concedido.
    fun activar() {
        viewModelScope.launch {
            preferencias.setActivadas(true)
            programador.programar()
        }
    }

    fun desactivar() {
        viewModelScope.launch {
            preferencias.setActivadas(false)
            programador.cancelar()
        }
    }

    // Lanza las notificaciones ahora para comprobarlas (y para la demo).
    fun probar() = programador.probarAhora()
}
