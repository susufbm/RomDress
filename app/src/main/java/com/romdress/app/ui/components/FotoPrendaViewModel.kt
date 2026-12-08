package com.romdress.app.ui.components

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romdress.app.data.fotos.AlmacenFotos
import com.romdress.app.data.fotos.FotoGuardada
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Lógica del componente FotoPrenda: pide ficheros al AlmacenFotos y procesa la foto en segundo plano. */
@HiltViewModel
class FotoPrendaViewModel @Inject constructor(
    private val almacen: AlmacenFotos,
) : ViewModel() {

    // true mientras se reduce y analiza la foto: la UI enseña un indicador de carga.
    private val _procesando = MutableStateFlow(false)
    val procesando: StateFlow<Boolean> = _procesando

    // Fichero vacío + Uri para la app de cámara.
    fun nuevoFicheroCamara(): Pair<String, Uri> = almacen.nuevoFicheroCamara()

    // La cámara terminó bien: procesa el fichero que escribió.
    fun procesarCamara(ruta: String, onListo: (FotoGuardada) -> Unit) =
        procesar(onListo) { almacen.procesarFotoCamara(ruta) }

    // Se eligió una imagen de la galería: la copia a la app.
    fun procesarGaleria(uri: Uri, onListo: (FotoGuardada) -> Unit) =
        procesar(onListo) { almacen.guardarDesdeGaleria(uri) }

    // La cámara se canceló: borra el fichero vacío.
    fun descartar(ruta: String) = almacen.borrar(ruta)

    // Ejecuta la acción en segundo plano con el indicador encendido y avisa al terminar.
    private fun procesar(onListo: (FotoGuardada) -> Unit, accion: suspend () -> FotoGuardada?) {
        viewModelScope.launch {
            _procesando.value = true
            accion()?.let(onListo)
            _procesando.value = false
        }
    }
}
