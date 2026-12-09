package com.romdress.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Carga una foto guardada en el móvil (p. ej. Prenda.rutaFoto) como ImageBitmap, reducida a [ladoMaximo] píxeles.
 * Se lee en segundo plano; mientras tanto (o si la ruta es null o no existe) devuelve null.
 */
@Composable
fun rememberImagenLocal(ruta: String?, ladoMaximo: Int = 512): ImageBitmap? {
    // produceState lanza la carga cuando cambia la ruta y repinta al terminar.
    val imagen by produceState<ImageBitmap?>(initialValue = null, ruta, ladoMaximo) {
        value = ruta?.let { withContext(Dispatchers.IO) { leerReducida(it, ladoMaximo)?.asImageBitmap() } }
    }
    return imagen
}

// Lee primero solo el tamaño y luego la imagen con la escala justa.
private fun leerReducida(ruta: String, ladoMaximo: Int) = run {
    val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(ruta, limites)
    if (limites.outWidth <= 0) return@run null
    var escala = 1
    while (maxOf(limites.outWidth, limites.outHeight) / escala > ladoMaximo) escala *= 2
    BitmapFactory.decodeFile(ruta, BitmapFactory.Options().apply { inSampleSize = escala })
}
