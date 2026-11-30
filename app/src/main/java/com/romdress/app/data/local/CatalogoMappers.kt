package com.romdress.app.data.local

import com.romdress.app.domain.CatalogoItem
import com.romdress.app.domain.Categoria
import com.romdress.app.domain.Estilo
import com.romdress.app.domain.Temporada
import kotlinx.serialization.Serializable

/** Forma de cada entrada en assets/catalogo.json. */
@Serializable
data class CatalogoItemJson(
    val codigoBarras: String,
    val nombre: String,
    val tienda: String,
    val referencia: String,
    val categoria: String,
    val precio: Double,
    val color: String,
    val temporada: String,
    val estilo: String,
)

fun CatalogoItemJson.asEntity(): CatalogoItemEntity = CatalogoItemEntity(
    codigoBarras = codigoBarras,
    nombre = nombre,
    tienda = tienda,
    referencia = referencia,
    categoria = categoria,
    precio = precio,
    color = color,
    temporada = temporada,
    estilo = estilo,
)

fun CatalogoItemEntity.asExternalModel(): CatalogoItem = CatalogoItem(
    codigoBarras = codigoBarras,
    nombre = nombre,
    tienda = tienda,
    referencia = referencia,
    categoria = Categoria.valueOf(categoria),
    precio = precio,
    color = color,
    temporada = Temporada.valueOf(temporada),
    estilo = Estilo.valueOf(estilo),
)
