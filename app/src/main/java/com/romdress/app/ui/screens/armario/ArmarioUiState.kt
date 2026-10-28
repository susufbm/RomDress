package com.romdress.app.ui.screens.armario

import com.romdress.app.domain.Categoria
import com.romdress.app.domain.Prenda

/** Estado inmutable de la pantalla del armario. La UI solo lee esto. */
data class ArmarioUiState(
    val prendas: List<Prenda> = emptyList(),
    val filtroCategoria: Categoria? = null,
    val textoBusqueda: String = "",
    val cargando: Boolean = true,
)
