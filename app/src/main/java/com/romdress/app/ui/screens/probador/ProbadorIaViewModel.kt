package com.romdress.app.ui.screens.probador

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.romdress.app.data.ConjuntoRepository
import com.romdress.app.data.ia.GeminiImagenes
import com.romdress.app.data.ia.ProbadorIaRepository
import com.romdress.app.data.preferences.AjustesRepository
import com.romdress.app.domain.Conjunto
import com.romdress.app.ui.navigation.ProbadorIa
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProbadorIaUiState(
    val conjunto: Conjunto? = null,
    val fotoUsuario: String? = null,
    /** Ruta de la imagen generada (la última guardada o la recién creada). */
    val imagen: String? = null,
    val generando: Boolean = false,
    val error: String? = null,
    val disponible: Boolean = true,
)

/** EXPERIMENTO: probador con IA. Fuera de la entrega. */
@HiltViewModel
class ProbadorIaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    conjuntos: ConjuntoRepository,
    ajustes: AjustesRepository,
    private val repo: ProbadorIaRepository,
) : ViewModel() {

    private val ruta = savedStateHandle.toRoute<ProbadorIa>()
    private val imagen = MutableStateFlow(repo.ultimaImagen(ruta.conjuntoId))
    private val generando = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProbadorIaUiState> =
        combine(conjuntos.getById(ruta.conjuntoId), ajustes.fotoUsuario, imagen, generando, error) { c, foto, img, gen, err ->
            ProbadorIaUiState(
                conjunto = c,
                fotoUsuario = foto,
                imagen = img,
                generando = gen,
                error = err,
                disponible = repo.disponible,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProbadorIaUiState(disponible = repo.disponible))

    fun generar() {
        val estado = uiState.value
        val conjunto = estado.conjunto ?: return
        val foto = estado.fotoUsuario ?: return
        if (generando.value) return
        viewModelScope.launch {
            generando.value = true
            error.value = null
            try {
                imagen.value = repo.generar(foto, conjunto)
            } catch (e: GeminiImagenes.GeminiException) {
                error.value = e.message
            } catch (e: Exception) {
                error.value = "No se ha podido generar la imagen: ${e.message ?: e::class.simpleName}"
            } finally {
                generando.value = false
            }
        }
    }

    fun uriParaCompartir(): Uri? = imagen.value?.let(repo::uriParaCompartir)
}
