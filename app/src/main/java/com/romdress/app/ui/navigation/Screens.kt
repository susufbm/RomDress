package com.romdress.app.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Rutas tipadas de Navigation Compose. Nada de cadenas "prenda/{id}":
 * los parámetros van en el constructor y se leen con toRoute<...>().
 * Cada bloque añade aquí sus rutas (B: Conjuntos, Probador · C: Splash, Login… · D: Calendario, Estadisticas).
 */
@Serializable data object Armario
@Serializable data class PrendaDetalle(val id: Long)
/** id == null → alta; id → edición. */
@Serializable data class PrendaForm(val id: Long? = null)
/** Devuelve el código leído a PrendaForm por su SavedStateHandle ("codigoEscaneado"). */
@Serializable data object Escaner

// ---- Bloque B · Conjuntos y probador ----
@Serializable data object Conjuntos
@Serializable data class ConjuntoDetalle(val id: Long)
/** conjuntoId == null → el probador abre con el primer conjunto de la lista. */
@Serializable data class Probador(val conjuntoId: Long? = null)
/** EXPERIMENTO: «Verme con este conjunto» (imagen generada con Gemini). */
@Serializable data class ProbadorIa(val conjuntoId: Long)

// ---- Bloque C · Cuenta ----
@Serializable data object Splash
@Serializable data object Login
@Serializable data object Registro
@Serializable data object Ajustes

// ---- Bloque D · Seguimiento y multimedia ----
@Serializable data object Calendario
@Serializable data object Estadisticas
