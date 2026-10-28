package com.romdress.app.domain

/**
 * Categoría de la prenda. Cada una sugiere una zona del monigote por defecto;
 * la zona definitiva se guarda en la tabla cruzada conjunto_prenda (bloque B).
 */
enum class Categoria(val zona: Zona, val etiqueta: String) {
    GORRO(Zona.CABEZA, "Gorro"),
    GAFAS(Zona.CABEZA, "Gafas"),
    CAMISETA(Zona.TORSO, "Camiseta"),
    CAMISA(Zona.TORSO, "Camisa"),
    SUDADERA(Zona.TORSO, "Sudadera"),
    JERSEY(Zona.TORSO, "Jersey"),
    CHAQUETA(Zona.TORSO, "Chaqueta"),
    ABRIGO(Zona.TORSO, "Abrigo"),
    VESTIDO(Zona.TORSO, "Vestido"),
    PANTALON(Zona.PIERNAS, "Pantalón"),
    VAQUERO(Zona.PIERNAS, "Vaquero"),
    FALDA(Zona.PIERNAS, "Falda"),
    SHORT(Zona.PIERNAS, "Short"),
    ZAPATILLAS(Zona.PIES, "Zapatillas"),
    ZAPATOS(Zona.PIES, "Zapatos"),
    BOTAS(Zona.PIES, "Botas"),
    ACCESORIO(Zona.TORSO, "Accesorio"),
}
