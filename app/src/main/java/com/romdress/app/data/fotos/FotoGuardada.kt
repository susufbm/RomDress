package com.romdress.app.data.fotos

/** Resultado de guardar una foto: dónde ha quedado el JPEG y su color dominante ("#RRGGBB"), si se pudo sacar. */
data class FotoGuardada(
    val ruta: String,      // Ruta absoluta del JPEG en filesDir/fotos/.
    val colorHex: String?, // Color dominante según Palette; null si la imagen no da para sacarlo.
)
