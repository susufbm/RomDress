package com.romdress.app.domain

import java.util.UUID

/**
 * Modelo de dominio: lo que ven la UI y los ViewModels.
 * No lleva anotaciones de Room; la entidad de la tabla es PrendaEntity (data/local).
 */
data class Prenda(
    val id: Long = 0,
    /** Identificador estable entre dispositivos (Firestore no puede usar el autoincrement local). */
    val uuid: String = UUID.randomUUID().toString(),
    val nombre: String,
    val categoria: Categoria,
    /** Color principal en hexadecimal "#RRGGBB". */
    val color: String,
    val tienda: String? = null,
    val referencia: String? = null,
    val codigoBarras: String? = null,
    val precio: Double? = null,
    val temporada: Temporada = Temporada.TODO,
    val estilo: Estilo = Estilo.CASUAL,
    /** Ruta absoluta del JPEG en almacenamiento interno, o null si no hay foto. */
    val rutaFoto: String? = null,
    val fechaAlta: Long = System.currentTimeMillis(),
    val fechaModificacion: Long = fechaAlta,
)

/**
 * Coste por uso: precio dividido entre las veces que se ha llevado (mínimo 1, para que una prenda
 * sin estrenar muestre su precio completo). Null si la prenda no tiene precio.
 */
fun Prenda.costePorUso(vecesUsada: Int): Double? = precio?.let { it / maxOf(vecesUsada, 1) }
