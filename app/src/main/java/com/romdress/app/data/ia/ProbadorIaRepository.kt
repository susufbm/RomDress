package com.romdress.app.data.ia

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.romdress.app.domain.Conjunto
import com.romdress.app.domain.Prenda
import com.romdress.app.domain.Zona
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * «Verme con este conjunto»: a partir de la foto del usuario y las fotos de las prendas del conjunto,
 * pide a Gemini una imagen de la persona vestida con ellas. EXPERIMENTO fuera de la entrega.
 *
 * Es un repositorio más detrás del probador: la pantalla no sabe que hay una IA detrás,
 * igual que el armario no sabe que hay Room.
 */
@Singleton
class ProbadorIaRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gemini: GeminiImagenes,
) {
    val disponible: Boolean get() = gemini.configurado

    private val carpeta: File get() = File(context.filesDir, "ia").apply { mkdirs() }

    /** Ruta de la última imagen generada para un conjunto, si existe. */
    fun ultimaImagen(conjuntoId: Long): String? =
        File(carpeta, "conjunto_$conjuntoId.jpg").takeIf { it.exists() }?.absolutePath

    /**
     * Genera la imagen y la guarda en filesDir/ia/conjunto_<id>.jpg. Devuelve su ruta.
     * Lanza GeminiImagenes.GeminiException con un mensaje legible si algo falla.
     */
    suspend fun generar(fotoUsuario: String, conjunto: Conjunto): String = withContext(Dispatchers.IO) {
        val persona = GeminiImagenes.cargarReducida(fotoUsuario, 1024)
            ?: throw GeminiImagenes.GeminiException("No se puede leer tu foto; vuelve a elegirla en Ajustes")

        // Prendas con foto van como imagen de referencia; las que no la tienen, descritas en el texto.
        val porZona = Zona.entries.mapNotNull { zona -> conjunto.prendas[zona]?.let { zona to it } }
        val conFoto = porZona.filter { (_, p) -> p.rutaFoto != null }
        val referencias = conFoto.mapNotNull { (_, p) -> GeminiImagenes.cargarReducida(p.rutaFoto!!, 768) }

        val prompt = construirPrompt(porZona, conFoto.map { it.second })
        val bytes = gemini.generar(prompt, listOf(persona) + referencias)

        val destino = File(carpeta, "conjunto_${conjunto.id}.jpg")
        destino.writeBytes(bytes)
        destino.absolutePath
    }

    /** Uri de FileProvider para compartir la imagen generada con otras apps. */
    fun uriParaCompartir(ruta: String): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(ruta))

    private fun construirPrompt(porZona: List<Pair<Zona, Prenda>>, conFoto: List<Prenda>): String {
        val lineas = porZona.map { (zona, p) ->
            val fuente = if (p in conFoto) "foto de referencia ${conFoto.indexOf(p) + 2}" else "sin foto: ${p.color}"
            "- ${zona.name.lowercase()}: ${p.nombre} (${p.categoria.etiqueta}, color ${p.color}; $fuente)"
        }
        return """
            La primera imagen es una foto de una persona. Genera una fotografía realista de ESA MISMA persona,
            con su cara, su cuerpo, su postura y el mismo fondo y encuadre, vestida con este conjunto:
            ${lineas.joinToString("\n")}
            Las demás imágenes son fotos de las prendas: reprodúcelas con fidelidad (corte, color, estampado),
            adaptadas al cuerpo de la persona con pliegues y luz naturales. No cambies la identidad de la persona,
            no añadas prendas que no estén en la lista y no incluyas texto en la imagen.
        """.trimIndent()
    }
}
