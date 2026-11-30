package com.romdress.app.ui.screens.conjuntos

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.romdress.app.domain.Prenda
import com.romdress.app.ui.components.toComposeColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Miniatura de una prenda para conjuntos y probador.
 * Si la prenda tiene foto (rutaFoto, la rellenará FotoPrenda del bloque D) se pinta la foto
 * reducida; si no, un cuadrado de su color. prenda == null es una zona vacía.
 */
@Composable
fun MiniaturaPrenda(
    prenda: Prenda?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
) {
    val ruta = prenda?.rutaFoto
    val foto by produceState<ImageBitmap?>(initialValue = null, ruta) {
        value = ruta?.let { withContext(Dispatchers.IO) { decodificarReducida(it, LADO_MAX_PX) } }
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
    ) {
        val bitmap = foto
        when {
            bitmap != null -> Image(
                bitmap = bitmap,
                contentDescription = prenda?.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            prenda != null -> Box(
                Modifier
                    .fillMaxSize()
                    .background(prenda.color.toComposeColor()),
            )
        }
    }
}

private const val LADO_MAX_PX = 256

/** Decodifica la foto a un tamaño cercano a ladoMax para no cargar el JPEG entero en memoria. */
private fun decodificarReducida(ruta: String, ladoMax: Int): ImageBitmap? = runCatching {
    val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(ruta, limites)
    if (limites.outWidth <= 0 || limites.outHeight <= 0) return null

    var muestreo = 1
    while (limites.outWidth / (muestreo * 2) >= ladoMax && limites.outHeight / (muestreo * 2) >= ladoMax) {
        muestreo *= 2
    }
    BitmapFactory.decodeFile(ruta, BitmapFactory.Options().apply { inSampleSize = muestreo })
        ?.asImageBitmap()
}.getOrNull()
