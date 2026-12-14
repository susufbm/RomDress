package com.romdress.app.data.ia

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.romdress.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cliente mínimo de la API REST de Gemini para generar una imagen a partir de un texto
 * y varias imágenes de referencia (Nano Banana 2, `gemini-3.1-flash-image`).
 *
 * Sin dependencias nuevas: HttpURLConnection + kotlinx.serialization, que ya están en el proyecto.
 * La clave viene de BuildConfig.GEMINI_API_KEY (local.properties). EXPERIMENTO: no entra en la entrega.
 */
@Singleton
class GeminiImagenes @Inject constructor() {

    val configurado: Boolean get() = BuildConfig.GEMINI_API_KEY.isNotBlank()

    class GeminiException(mensaje: String) : Exception(mensaje)

    /**
     * Devuelve los bytes JPEG/PNG de la imagen generada.
     * @param referencias imágenes de entrada ya reducidas (la primera debería ser la persona).
     */
    suspend fun generar(prompt: String, referencias: List<Bitmap>): ByteArray = withContext(Dispatchers.IO) {
        if (!configurado) throw GeminiException("Falta GEMINI_API_KEY en local.properties")

        val partes = buildJsonArray {
            add(buildJsonObject { put("text", prompt) })
            referencias.forEach { bmp ->
                add(
                    buildJsonObject {
                        put(
                            "inline_data",
                            buildJsonObject {
                                put("mime_type", "image/jpeg")
                                put("data", Base64.encodeToString(bmp.aJpeg(), Base64.NO_WRAP))
                            },
                        )
                    },
                )
            }
        }
        val cuerpo = buildJsonObject {
            put("contents", buildJsonArray { add(buildJsonObject { put("parts", partes) }) })
            put(
                "generationConfig",
                buildJsonObject {
                    put("responseModalities", buildJsonArray { add("IMAGE") })
                },
            )
        }.toString()

        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODELO:generateContent")
        val con = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 30_000
            readTimeout = 120_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("x-goog-api-key", BuildConfig.GEMINI_API_KEY)
        }
        try {
            con.outputStream.use { it.write(cuerpo.toByteArray()) }
            val codigo = con.responseCode
            val texto = (if (codigo in 200..299) con.inputStream else con.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (codigo !in 200..299) throw GeminiException(mensajeDeError(codigo, texto))
            extraerImagen(texto) ?: throw GeminiException(
                "El modelo no ha devuelto ninguna imagen" + (extraerTexto(texto)?.let { ": $it" } ?: ""),
            )
        } finally {
            con.disconnect()
        }
    }

    private fun extraerImagen(respuesta: String): ByteArray? {
        val raiz = Json.parseToJsonElement(respuesta).jsonObject
        val partes = raiz["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("content")?.jsonObject?.get("parts")?.jsonArray ?: return null
        val datos = partes.firstNotNullOfOrNull { parte ->
            val inline = parte.jsonObject["inlineData"] ?: parte.jsonObject["inline_data"]
            inline?.jsonObject?.get("data")?.jsonPrimitive?.content
        } ?: return null
        return Base64.decode(datos, Base64.DEFAULT)
    }

    private fun extraerTexto(respuesta: String): String? = runCatching {
        val raiz = Json.parseToJsonElement(respuesta).jsonObject
        raiz["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("content")?.jsonObject?.get("parts")?.jsonArray
            ?.firstNotNullOfOrNull { it.jsonObject["text"]?.jsonPrimitive?.content }
            ?: raiz["promptFeedback"]?.jsonObject?.get("blockReason")?.jsonPrimitive?.content
    }.getOrNull()

    private fun mensajeDeError(codigo: Int, texto: String): String {
        val detalle = runCatching {
            Json.parseToJsonElement(texto).jsonObject["error"]?.jsonObject?.get("message")?.jsonPrimitive?.content
        }.getOrNull()
        return when (codigo) {
            400 -> "Petición rechazada: ${detalle ?: texto.take(200)}"
            403 -> "Clave de API no válida o sin permiso"
            429 -> "Límite de uso alcanzado, prueba en un minuto"
            else -> "Error $codigo${detalle?.let { ": $it" } ?: ""}"
        }
    }

    private fun Bitmap.aJpeg(calidad: Int = 88): ByteArray =
        ByteArrayOutputStream().also { compress(Bitmap.CompressFormat.JPEG, calidad, it) }.toByteArray()

    companion object {
        const val MODELO = "gemini-3.1-flash-image"

        /** Lee un fichero de imagen reducido a [ladoMaximo] px por el lado mayor. */
        fun cargarReducida(ruta: String, ladoMaximo: Int = 1024): Bitmap? {
            val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(ruta, limites)
            if (limites.outWidth <= 0) return null
            var escala = 1
            while (maxOf(limites.outWidth, limites.outHeight) / escala > ladoMaximo) escala *= 2
            return BitmapFactory.decodeFile(ruta, BitmapFactory.Options().apply { inSampleSize = escala })
        }
    }
}
