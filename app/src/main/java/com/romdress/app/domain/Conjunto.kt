package com.romdress.app.domain

import java.util.UUID

/**
 * Modelo de dominio de un conjunto (bloque B): un nombre y, como mucho, una prenda por zona.
 * La UI trabaja con esto; la tabla de Room es ConjuntoEntity + la tabla cruzada conjunto_prenda.
 */
data class Conjunto(
    val id: Long = 0,
    /** Identificador estable entre dispositivos, igual que en Prenda (lo usa C para Firestore). */
    val uuid: String = UUID.randomUUID().toString(),
    val nombre: String,
    val favorito: Boolean = false,
    /** Prenda que ocupa cada zona. Una zona sin entrada está vacía. */
    val prendas: Map<Zona, Prenda> = emptyMap(),
    val fechaAlta: Long = System.currentTimeMillis(),
    val fechaModificacion: Long = fechaAlta,
)
