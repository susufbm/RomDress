package com.romdress.app.data.local

import com.romdress.app.domain.Categoria
import com.romdress.app.domain.Estilo
import com.romdress.app.domain.Prenda
import com.romdress.app.domain.Temporada

/** Entidad de Room → modelo de dominio. */
fun PrendaEntity.asExternalModel(): Prenda = Prenda(
    id = id,
    uuid = uuid,
    nombre = nombre,
    categoria = Categoria.valueOf(categoria),
    color = color,
    tienda = tienda,
    referencia = referencia,
    codigoBarras = codigoBarras,
    precio = precio,
    temporada = Temporada.valueOf(temporada),
    estilo = Estilo.valueOf(estilo),
    rutaFoto = rutaFoto,
    fechaAlta = fechaAlta,
    fechaModificacion = fechaModificacion,
)

/** Modelo de dominio → entidad de Room. */
fun Prenda.asEntity(): PrendaEntity = PrendaEntity(
    id = id,
    uuid = uuid,
    nombre = nombre,
    categoria = categoria.name,
    color = color,
    tienda = tienda,
    referencia = referencia,
    codigoBarras = codigoBarras,
    precio = precio,
    temporada = temporada.name,
    estilo = estilo.name,
    rutaFoto = rutaFoto,
    fechaAlta = fechaAlta,
    fechaModificacion = fechaModificacion,
)
