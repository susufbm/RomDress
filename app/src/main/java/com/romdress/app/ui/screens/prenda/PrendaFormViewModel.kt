package com.romdress.app.ui.screens.prenda

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.romdress.app.data.PrendaRepository
import com.romdress.app.data.fotos.FotoGuardada
import com.romdress.app.domain.Categoria
import com.romdress.app.domain.Estilo
import com.romdress.app.domain.Prenda
import com.romdress.app.domain.Temporada
import com.romdress.app.ui.navigation.PrendaForm
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Formulario de alta y edición. Los campos viven en SavedStateHandle, así que
 * sobreviven al giro de pantalla y a que el sistema mate el proceso.
 */
@HiltViewModel
class PrendaFormViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repo: PrendaRepository,
) : ViewModel() {

    private val ruta = savedStateHandle.toRoute<PrendaForm>()
    val esEdicion: Boolean = ruta.id != null

    val nombre = savedStateHandle.getStateFlow("nombre", "")
    val categoria = savedStateHandle.getStateFlow("categoria", Categoria.CAMISETA.name)
    val color = savedStateHandle.getStateFlow("color", "#1E88E5")
    val tienda = savedStateHandle.getStateFlow("tienda", "")
    val referencia = savedStateHandle.getStateFlow("referencia", "")
    val precio = savedStateHandle.getStateFlow("precio", "")
    val temporada = savedStateHandle.getStateFlow("temporada", Temporada.TODO.name)
    val estilo = savedStateHandle.getStateFlow("estilo", Estilo.CASUAL.name)
    val errorNombre = savedStateHandle.getStateFlow<String?>("errorNombre", null)
    /** Ruta del JPEG de la foto (bloque D, FotoPrenda); null si no tiene. */
    val rutaFoto = savedStateHandle.getStateFlow<String?>("rutaFoto", null)

    /** La prenda que se está editando, para conservar id, uuid, fechas y foto. */
    private var original: Prenda? = null

    init {
        val id = ruta.id
        // Solo carga si es edición y el formulario aún no se ha rellenado (p. ej. tras un giro no se vuelve a cargar).
        if (id != null && savedStateHandle.get<Boolean>("cargado") != true) {
            viewModelScope.launch {
                repo.getById(id).first()?.let { p ->
                    original = p
                    savedStateHandle["nombre"] = p.nombre
                    savedStateHandle["categoria"] = p.categoria.name
                    savedStateHandle["color"] = p.color
                    savedStateHandle["tienda"] = p.tienda.orEmpty()
                    savedStateHandle["referencia"] = p.referencia.orEmpty()
                    savedStateHandle["precio"] = p.precio?.toString().orEmpty()
                    savedStateHandle["temporada"] = p.temporada.name
                    savedStateHandle["estilo"] = p.estilo.name
                    savedStateHandle["rutaFoto"] = p.rutaFoto
                    savedStateHandle["cargado"] = true
                }
            }
        } else if (id != null) {
            viewModelScope.launch { original = repo.getById(id).first() }
        }
    }

    fun onNombre(v: String) { savedStateHandle["nombre"] = v; savedStateHandle["errorNombre"] = null }
    fun onCategoria(v: Categoria) { savedStateHandle["categoria"] = v.name }
    fun onColor(v: String) { savedStateHandle["color"] = v }
    fun onTienda(v: String) { savedStateHandle["tienda"] = v }
    fun onReferencia(v: String) { savedStateHandle["referencia"] = v }
    fun onPrecio(v: String) { savedStateHandle["precio"] = v.replace(',', '.') }
    fun onTemporada(v: Temporada) { savedStateHandle["temporada"] = v.name }
    fun onEstilo(v: Estilo) { savedStateHandle["estilo"] = v.name }

    /** Foto nueva desde FotoPrenda: guarda la ruta y pone su color dominante como color de la prenda (se puede cambiar después). */
    fun onFoto(foto: FotoGuardada) {
        savedStateHandle["rutaFoto"] = foto.ruta
        foto.colorHex?.let { savedStateHandle["color"] = it }
    }

    fun guardar(onGuardado: () -> Unit) {
        if (nombre.value.isBlank()) {
            savedStateHandle["errorNombre"] = "El nombre es obligatorio"
            return
        }
        val base = original ?: Prenda(nombre = "", categoria = Categoria.CAMISETA, color = "")
        val prenda = base.copy(
            nombre = nombre.value.trim(),
            categoria = Categoria.valueOf(categoria.value),
            color = color.value,
            tienda = tienda.value.trim().ifBlank { null },
            referencia = referencia.value.trim().ifBlank { null },
            precio = precio.value.trim().toDoubleOrNull(),
            temporada = Temporada.valueOf(temporada.value),
            estilo = Estilo.valueOf(estilo.value),
            rutaFoto = rutaFoto.value,
        )
        viewModelScope.launch {
            repo.guardar(prenda)
            onGuardado()
        }
    }
}
