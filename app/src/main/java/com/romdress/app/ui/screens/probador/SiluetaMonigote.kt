package com.romdress.app.ui.screens.probador

import androidx.compose.ui.geometry.Rect
import com.romdress.app.domain.Zona

/**
 * Geometría del monigote (diseño de la semana 1). Todo en coordenadas relativas 0-1 sobre
 * un lienzo de proporción 1:2, el mismo que el drawable silueta_monigote.xml (100 x 200).
 * Así sirve igual para el probador v1 (Box + offsets) que para el Canvas de la semana 5:
 * basta con multiplicar por el ancho y el alto reales.
 */
object SiluetaMonigote {

    /** Ancho / alto del lienzo. */
    const val PROPORCION = 0.5f

    /** Rectángulo que ocupa cada zona (left, top, right, bottom) en fracciones del lienzo. */
    val zonas: Map<Zona, Rect> = mapOf(
        Zona.CABEZA to Rect(left = 0.36f, top = 0.00f, right = 0.64f, bottom = 0.15f),
        Zona.TORSO to Rect(left = 0.17f, top = 0.17f, right = 0.83f, bottom = 0.50f),
        Zona.PIERNAS to Rect(left = 0.28f, top = 0.50f, right = 0.72f, bottom = 0.88f),
        Zona.PIES to Rect(left = 0.26f, top = 0.88f, right = 0.74f, bottom = 0.97f),
    )
}
