package com.romdress.app.domain

/**
 * Entrada del catálogo precargado (assets/catalogo.json): lo que el escáner busca por código de barras
 * para prerrellenar el formulario de prenda. Las tiendas no publican API, así que el catálogo es propio.
 */
data class CatalogoItem(
    val codigoBarras: String,
    val nombre: String,
    val tienda: String,
    val referencia: String,
    val categoria: Categoria,
    val precio: Double,
    val color: String,
    val temporada: Temporada,
    val estilo: Estilo,
)
