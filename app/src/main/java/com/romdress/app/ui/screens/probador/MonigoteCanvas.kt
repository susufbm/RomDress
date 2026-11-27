package com.romdress.app.ui.screens.probador

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.romdress.app.domain.Conjunto
import com.romdress.app.domain.Zona
import com.romdress.app.ui.components.toComposeColor
import com.romdress.app.ui.screens.conjuntos.MiniaturaPrenda
import com.romdress.app.ui.screens.conjuntos.etiqueta

/**
 * Pinta el monigote de un conjunto sobre un DrawScope: cada zona se rellena con el color
 * de su prenda (Prenda.color) y las zonas vacías con el color neutro. Lo usan la pantalla
 * (Canvas) y la imagen que se comparte (CompartirMonigote), así las dos salen iguales.
 */
fun DrawScope.dibujarMonigote(
    geometria: GeometriaMonigote,
    conjunto: Conjunto,
    colorVacio: Color,
    colorContorno: Color,
) {
    drawPath(geometria.resto, colorVacio)
    geometria.zonas.forEach { (zona, path) ->
        val color = conjunto.prendas[zona]?.color?.toComposeColor() ?: colorVacio
        drawPath(path, color)
        // El contorno hace visible una prenda blanca sobre fondo blanco.
        drawPath(path, colorContorno, style = Stroke(width = 1.5.dp.toPx()))
    }
}

/**
 * Monigote del probador: el Canvas con la silueta y, a su derecha, la miniatura y el nombre
 * de cada prenda a la altura de su zona.
 */
@Composable
fun MonigoteConMiniaturas(
    conjunto: Conjunto,
    silueta: TipoSilueta,
    modifier: Modifier = Modifier,
) {
    val colorVacio = MaterialTheme.colorScheme.surfaceVariant
    val colorContorno = MaterialTheme.colorScheme.outline
    val densidad = LocalDensity.current

    BoxWithConstraints(modifier) {
        // El monigote ocupa todo el alto disponible (o lo que quepa a lo ancho dejando sitio a las etiquetas).
        val altoMonigote: Dp = min(maxHeight, maxWidth * 0.55f / PROPORCION_MONIGOTE)
        val anchoMonigote: Dp = altoMonigote * PROPORCION_MONIGOTE
        val anchoEtiquetas: Dp = maxWidth - anchoMonigote
        val sizePx = with(densidad) { Size(anchoMonigote.toPx(), altoMonigote.toPx()) }
        val geometria = remember(silueta, sizePx) { silueta.geometria(sizePx) }

        Canvas(
            modifier = Modifier
                .size(anchoMonigote, altoMonigote)
                .semantics {
                    contentDescription = "Monigote con el conjunto ${conjunto.nombre}: " +
                        Zona.entries.joinToString { zona ->
                            "${zona.etiqueta} ${conjunto.prendas[zona]?.nombre ?: "vacía"}"
                        }
                },
        ) {
            dibujarMonigote(geometria, conjunto, colorVacio, colorContorno)
        }

        // Una miniatura por zona ocupada, centrada en la altura de su zona. La separación
        // entre zonas es ~1/4 del alto, así que la miniatura se limita a 0.16 del alto para no
        // pisarse; si el monigote es bajo (móvil en horizontal) solo se pone el nombre en una línea.
        val compacto = altoMonigote < 260.dp
        val lado = min(48.dp, altoMonigote * 0.16f)
        geometria.limites.forEach { (zona, rect) ->
            val prenda = conjunto.prendas[zona] ?: return@forEach
            val centroY = with(densidad) { rect.center.y.toDp() }
            Box(
                Modifier
                    .offset(x = anchoMonigote + 12.dp, y = centroY - lado / 2)
                    .width((anchoEtiquetas - 12.dp).coerceAtLeast(lado)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MiniaturaPrenda(prenda = prenda, modifier = Modifier.size(lado))
                    Column(Modifier.offset(x = 8.dp)) {
                        if (!compacto) {
                            Text(
                                text = zona.etiqueta,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = prenda.nombre,
                            style = if (compacto) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
                            maxLines = if (compacto) 1 else 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
