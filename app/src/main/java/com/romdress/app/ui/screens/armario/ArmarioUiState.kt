package com.romdress.app.ui.screens.armario

import com.romdress.app.domain.Categoria
import com.romdress.app.domain.Prenda

/** Criterios de orden de la rejilla. */
enum class OrdenArmario(val etiqueta: String) {
    RECIENTES("Más recientes"),
    NOMBRE("Nombre"),
    MAS_USADAS("Más llevadas"),
    COSTE_POR_USO("Mejor coste por uso"),
}

/** Estado inmutable de la pantalla del armario. La UI solo lee esto. */
data class ArmarioUiState(
    val prendas: List<Prenda> = emptyList(),
    /** id de prenda → veces llevada (0 si no aparece). */
    val usos: Map<Long, Int> = emptyMap(),
    val filtroCategoria: Categoria? = null,
    val textoBusqueda: String = "",
    val orden: OrdenArmario = OrdenArmario.RECIENTES,
    val cargando: Boolean = true,
)
