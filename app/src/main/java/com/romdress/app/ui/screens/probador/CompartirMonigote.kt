package com.romdress.app.ui.screens.probador

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.FileProvider
import com.romdress.app.domain.Conjunto
import com.romdress.app.ui.components.toComposeColor
import com.romdress.app.ui.screens.conjuntos.etiqueta
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * Genera la imagen del monigote para compartirla. Dibuja con la misma función que la
 * pantalla (dibujarMonigote) sobre un bitmap, la guarda como PNG en la caché y devuelve
 * una Uri de FileProvider que otras apps pueden leer.
 */
class CompartirMonigote @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    suspend fun crearImagen(conjunto: Conjunto, silueta: TipoSilueta): Uri = withContext(Dispatchers.Default) {
        val bitmap = ImageBitmap(ANCHO, ALTO)
        CanvasDrawScope().draw(
            density = Density(2.5f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(bitmap),
            size = Size(ANCHO.toFloat(), ALTO.toFloat()),
        ) {
            drawRect(Color.White)

            // Título
            drawIntoCanvas { lienzo ->
                val canvas = lienzo.nativeCanvas
                canvas.drawText(conjunto.nombre, MARGEN, 110f, texto(64f, negrita = true))
            }

            // Monigote
            val tamano = Size(ALTO_MONIGOTE * PROPORCION_MONIGOTE, ALTO_MONIGOTE)
            val geometria = silueta.geometria(tamano)
            translate(left = MARGEN, top = ARRIBA_MONIGOTE) {
                dibujarMonigote(geometria, conjunto, COLOR_VACIO, COLOR_CONTORNO)
            }

            // Una línea por zona ocupada, a la altura de su zona: muestra de color + nombre.
            val xTexto = MARGEN + tamano.width + 60f
            geometria.limites.forEach { (zona, rect) ->
                val prenda = conjunto.prendas[zona] ?: return@forEach
                val centroY = ARRIBA_MONIGOTE + rect.center.y
                drawRect(
                    color = prenda.color.toComposeColor(),
                    topLeft = Offset(xTexto, centroY - 35f),
                    size = Size(70f, 70f),
                )
                drawRect(
                    color = COLOR_CONTORNO,
                    topLeft = Offset(xTexto, centroY - 35f),
                    size = Size(70f, 70f),
                    style = Stroke(width = 3f),
                )
                drawIntoCanvas { lienzo ->
                    val canvas = lienzo.nativeCanvas
                    canvas.drawText(zona.etiqueta, xTexto + 95f, centroY - 8f, texto(30f, colorTexto = COLOR_SECUNDARIO))
                    canvas.drawText(recortar(prenda.nombre, 16), xTexto + 95f, centroY + 32f, texto(40f))
                }
            }

            drawIntoCanvas { lienzo ->
                val canvas = lienzo.nativeCanvas
                canvas.drawText("Hecho con RomDress", MARGEN, ALTO - 50f, texto(30f, colorTexto = COLOR_SECUNDARIO))
            }
        }

        val carpeta = File(context.cacheDir, "compartir").apply { mkdirs() }
        val fichero = File(carpeta, "monigote.png")
        withContext(Dispatchers.IO) {
            fichero.outputStream().use { bitmap.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", fichero)
    }

    private fun texto(tamano: Float, negrita: Boolean = false, colorTexto: Color = Color.Black) = Paint().apply {
        isAntiAlias = true
        textSize = tamano
        color = colorTexto.toArgb()
        if (negrita) typeface = Typeface.DEFAULT_BOLD
    }

    private fun recortar(texto: String, max: Int) = if (texto.length <= max) texto else texto.take(max - 1) + "…"

    private companion object {
        const val ANCHO = 1080
        const val ALTO = 1350
        const val MARGEN = 80f
        const val ARRIBA_MONIGOTE = 170f
        const val ALTO_MONIGOTE = 1050f
        val COLOR_VACIO = Color(0xFFE7E0EC)
        val COLOR_CONTORNO = Color(0xFF79747E)
        val COLOR_SECUNDARIO = Color(0xFF49454F)
    }
}

/** Intent del sistema para compartir la imagen con cualquier app (WhatsApp, Instagram, correo…). */
fun intentCompartir(uri: Uri, nombreConjunto: String): Intent =
    Intent.createChooser(
        Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Mi conjunto «$nombreConjunto» en RomDress")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        },
        "Compartir conjunto",
    )
