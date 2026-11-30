package com.romdress.app.domain

/** Tema elegido en ajustes. SISTEMA sigue el modo claro/oscuro del móvil. */
enum class Tema(val etiqueta: String) {
    SISTEMA("Según el sistema"),
    CLARO("Claro"),
    OSCURO("Oscuro"),
}

/** Moneda con la que se muestran los precios. */
enum class Moneda(val simbolo: String, val etiqueta: String) {
    EUR("€", "Euro (€)"),
    USD("$", "Dólar estadounidense ($)"),
    GBP("£", "Libra esterlina (£)"),
}