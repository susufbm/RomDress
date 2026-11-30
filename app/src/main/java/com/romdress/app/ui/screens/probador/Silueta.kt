package com.romdress.app.ui.screens.probador

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import com.romdress.app.domain.Zona

/**
 * Siluetas del monigote. Cada una se define con unas pocas medidas relativas al ancho
 * del lienzo (proporción 1:2, ancho:alto) y a partir de ellas se generan los Path de cada zona.
 * Así añadir una silueta nueva es añadir una línea, sin dibujar nada a mano.
 */
enum class TipoSilueta(
    val etiqueta: String,
    /** Radio de la cabeza. */
    val radioCabeza: Float,
    /** Media anchura de los hombros. */
    val hombros: Float,
    /** Media anchura de la cintura (donde empiezan las piernas). */
    val cintura: Float,
    /** Grosor del brazo. */
    val brazo: Float,
    /** Anchura de cada pierna en el tobillo. */
    val tobillo: Float,
) {
    CLASICA("Clásica", radioCabeza = 0.13f, hombros = 0.33f, cintura = 0.20f, brazo = 0.08f, tobillo = 0.11f),
    ESBELTA("Esbelta", radioCabeza = 0.12f, hombros = 0.27f, cintura = 0.16f, brazo = 0.065f, tobillo = 0.09f),
    ANCHA("Ancha", radioCabeza = 0.15f, hombros = 0.34f, cintura = 0.25f, brazo = 0.09f, tobillo = 0.13f),
}

/** Ancho / alto del lienzo del monigote. */
const val PROPORCION_MONIGOTE = 0.5f

/** Los Path de un monigote ya calculados para un tamaño concreto. */
class GeometriaMonigote(
    /** Contorno de cada zona; se rellena con el color de la prenda que la ocupa. */
    val zonas: Map<Zona, Path>,
    /** Partes que no son de ninguna zona (el cuello): siempre del color neutro. */
    val resto: Path,
) {
    /** Rectángulo que ocupa cada zona: sirve para colocar la miniatura a su altura. */
    val limites: Map<Zona, Rect> = zonas.mapValues { (_, path) -> path.getBounds() }
}

// Alturas, en fracciones del alto del lienzo. Iguales para todas las siluetas.
private const val CENTRO_CABEZA = 0.075f
private const val FIN_CUELLO = 0.18f
private const val HOMBROS_Y = 0.18f
private const val CINTURA_Y = 0.50f
private const val MANOS_Y = 0.48f
private const val TOBILLOS_Y = 0.88f
private const val SUELO_Y = 0.955f
private const val SEPARACION_PIERNAS = 0.02f

fun TipoSilueta.geometria(size: Size): GeometriaMonigote {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    fun x(fraccion: Float) = fraccion * w
    fun y(fraccion: Float) = fraccion * h

    // ---- Cabeza ----
    val r = x(radioCabeza)
    val cabeza = Path().apply {
        addOval(Rect(center = Offset(cx, y(CENTRO_CABEZA)), radius = r))
    }
    val cuello = Path().apply {
        val mitad = x(0.04f)
        addRect(Rect(cx - mitad, y(CENTRO_CABEZA) + r * 0.8f, cx + mitad, y(FIN_CUELLO) + 1f))
    }

    // ---- Torso: tronco + dos brazos ----
    val torso = Path().apply {
        moveTo(cx - x(hombros), y(HOMBROS_Y))
        lineTo(cx + x(hombros), y(HOMBROS_Y))
        lineTo(cx + x(cintura), y(CINTURA_Y))
        lineTo(cx - x(cintura), y(CINTURA_Y))
        close()
        for (lado in listOf(-1f, 1f)) {
            val hombro = cx + lado * x(hombros)
            moveTo(hombro, y(HOMBROS_Y))
            lineTo(hombro + lado * x(brazo), y(HOMBROS_Y + 0.02f))
            lineTo(hombro + lado * x(brazo + 0.03f), y(MANOS_Y))
            lineTo(hombro + lado * x(0.03f), y(MANOS_Y))
            lineTo(hombro - lado * x(0.01f), y(HOMBROS_Y + 0.06f))
            close()
        }
    }

    // ---- Piernas: de la cintura a los tobillos, estrechándose ----
    val mitadHueco = x(SEPARACION_PIERNAS) / 2f
    val anchoArriba = x(cintura) - mitadHueco
    val anchoAbajo = x(tobillo)
    val piernas = Path()
    val pies = Path()
    for (lado in listOf(-1f, 1f)) {
        val interiorArriba = cx + lado * mitadHueco
        val exteriorArriba = cx + lado * (mitadHueco + anchoArriba)
        val interiorAbajo = cx + lado * (mitadHueco + x(0.01f))
        val exteriorAbajo = interiorAbajo + lado * anchoAbajo
        piernas.apply {
            moveTo(interiorArriba, y(CINTURA_Y))
            lineTo(exteriorArriba, y(CINTURA_Y))
            lineTo(exteriorAbajo, y(TOBILLOS_Y))
            lineTo(interiorAbajo, y(TOBILLOS_Y))
            close()
        }
        // ---- Pies: un poco más anchos que el tobillo, hacia fuera ----
        val izquierda = minOf(interiorAbajo, exteriorAbajo + lado * x(0.05f))
        val derecha = maxOf(interiorAbajo, exteriorAbajo + lado * x(0.05f))
        pies.addRoundRect(
            RoundRect(
                rect = Rect(izquierda, y(TOBILLOS_Y), derecha, y(SUELO_Y)),
                cornerRadius = CornerRadius(x(0.04f)),
            ),
        )
    }

    return GeometriaMonigote(
        zonas = mapOf(
            Zona.CABEZA to cabeza,
            Zona.TORSO to torso,
            Zona.PIERNAS to piernas,
            Zona.PIES to pies,
        ),
        resto = cuello,
    )
}
