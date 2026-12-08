package com.romdress.app.data.fotos

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import androidx.palette.graphics.Palette
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Guarda las fotos de las prendas en el almacenamiento interno (filesDir/fotos/) y saca su color dominante con Palette.
 * Es la única clase que toca ficheros de fotos: la UI solo recibe rutas y colores.
 */
@Singleton
class AlmacenFotos @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    // Carpeta de las fotos; se crea la primera vez que se usa.
    private val carpeta: File
        get() = File(context.filesDir, "fotos").apply { mkdirs() }

    /** Crea un fichero vacío para que la app de cámara escriba en él; devuelve su ruta y la Uri content:// que se le pasa a la cámara. */
    fun nuevoFicheroCamara(): Pair<String, Uri> {
        val fichero = nuevoFichero()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", fichero)
        return fichero.absolutePath to uri
    }

    /** La cámara ya escribió la foto en [ruta]: la reduce, la vuelve a guardar y saca su color. null si la foto está vacía. */
    suspend fun procesarFotoCamara(ruta: String): FotoGuardada? = withContext(Dispatchers.IO) {
        val fichero = File(ruta)
        val leida = decodificarReducida { opciones -> BitmapFactory.decodeFile(ruta, opciones) }
        if (leida == null) {
            fichero.delete() // La cámara se canceló o no escribió nada: no dejamos ficheros vacíos.
            return@withContext null
        }
        // La cámara del móvil guarda la foto "tumbada" y apunta en el EXIF cuánto hay que girarla.
        val bitmap = girar(leida, gradosExif { fichero.inputStream() })
        guardarJpeg(bitmap, fichero)
        FotoGuardada(fichero.absolutePath, colorDominante(bitmap))
    }

    /** Copia una imagen de la galería a filesDir/fotos/ (reducida) y saca su color. null si no se puede leer. */
    suspend fun guardarDesdeGaleria(uri: Uri): FotoGuardada? = withContext(Dispatchers.IO) {
        val leida = decodificarReducida { opciones ->
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
        } ?: return@withContext null
        val bitmap = girar(leida, gradosExif { context.contentResolver.openInputStream(uri) })
        val fichero = nuevoFichero()
        guardarJpeg(bitmap, fichero)
        FotoGuardada(fichero.absolutePath, colorDominante(bitmap))
    }

    /** Borra el fichero de una foto descartada (por ejemplo, si la cámara se cancela). */
    fun borrar(ruta: String) {
        File(ruta).delete()
    }

    // Nombre único para cada foto: prenda_<uuid>.jpg.
    private fun nuevoFichero(): File = File(carpeta, "prenda_${UUID.randomUUID()}.jpg")

    // Lee la imagen en dos pasadas: primero solo el tamaño, luego la imagen reducida para que no ocupe memoria de más.
    private inline fun decodificarReducida(decodificar: (BitmapFactory.Options) -> Bitmap?): Bitmap? {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        decodificar(limites)
        if (limites.outWidth <= 0 || limites.outHeight <= 0) return null
        var escala = 1
        while (maxOf(limites.outWidth, limites.outHeight) / escala > LADO_MAXIMO) escala *= 2
        return decodificar(BitmapFactory.Options().apply { inSampleSize = escala })
    }

    // Lee del EXIF cuántos grados hay que girar la foto (0 si no lo dice o no se puede leer).
    private fun gradosExif(abrir: () -> InputStream?): Int = runCatching {
        abrir()?.use { ExifInterface(it).rotationDegrees } ?: 0
    }.getOrDefault(0)

    // Gira el bitmap los grados indicados (no hace nada si son 0).
    private fun girar(bitmap: Bitmap, grados: Int): Bitmap {
        if (grados == 0) return bitmap
        val matriz = Matrix().apply { postRotate(grados.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)
    }

    // Escribe el bitmap como JPEG (calidad 85) en el fichero.
    private fun guardarJpeg(bitmap: Bitmap, fichero: File) {
        fichero.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, it) }
    }

    // Palette analiza los colores de la imagen; el "dominante" es el que ocupa más superficie.
    // Solo mira el centro (la mitad de ancho y alto), que es donde suele estar la prenda, para no coger el fondo.
    private fun colorDominante(bitmap: Bitmap): String? {
        val w = bitmap.width
        val h = bitmap.height
        val muestra = Palette.from(bitmap)
            .setRegion(w / 4, h / 4, w * 3 / 4, h * 3 / 4)
            .maximumColorCount(16)
            .generate()
            .dominantSwatch ?: return null
        return String.format(Locale.ROOT, "#%06X", 0xFFFFFF and muestra.rgb) // Entero ARGB → "#RRGGBB" (el formato de Prenda.color).
    }

    private companion object {
        const val LADO_MAXIMO = 1280 // Píxeles del lado largo; de sobra para una miniatura y el monigote.
        const val CALIDAD_JPEG = 85
    }
}
