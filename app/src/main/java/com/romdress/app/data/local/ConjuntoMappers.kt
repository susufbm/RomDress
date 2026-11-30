package com.romdress.app.data.local

import com.romdress.app.domain.Conjunto
import com.romdress.app.domain.Zona

/** Conjunto con sus zonas (Room) → modelo de dominio. Las zonas con un valor desconocido se ignoran. */
fun ConjuntoConZonas.asExternalModel(): Conjunto = Conjunto(
    id = conjunto.id,
    uuid = conjunto.uuid,
    nombre = conjunto.nombre,
    favorito = conjunto.favorito,
    prendas = zonas.mapNotNull { fila ->
        val zona = Zona.entries.firstOrNull { it.name == fila.enlace.zona }
        val prenda = fila.prenda
        if (zona != null && prenda != null) zona to prenda.asExternalModel() else null
    }.toMap(),
    fechaAlta = conjunto.fechaAlta,
    fechaModificacion = conjunto.fechaModificacion,
)

/** Solo los datos del conjunto, sin prendas (para listados donde no hacen falta). */
fun ConjuntoEntity.asExternalModel(): Conjunto = Conjunto(
    id = id,
    uuid = uuid,
    nombre = nombre,
    favorito = favorito,
    fechaAlta = fechaAlta,
    fechaModificacion = fechaModificacion,
)

/** Modelo de dominio → fila de la tabla conjuntos. Las prendas se guardan aparte, en conjunto_prenda. */
fun Conjunto.asEntity(): ConjuntoEntity = ConjuntoEntity(
    id = id,
    uuid = uuid,
    nombre = nombre,
    favorito = favorito,
    fechaAlta = fechaAlta,
    fechaModificacion = fechaModificacion,
)
