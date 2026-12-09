package com.romdress.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.romdress.app.domain.Prenda

/**
 * Tarjeta de la rejilla del armario. La usa A en ArmarioScreen y B en el selector de prendas.
 * Muestra la foto si la prenda la tiene; si no, un bloque con su color.
 */
@Composable
fun PrendaCard(
    prenda: Prenda,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Texto pequeño bajo la categoría (p. ej. «3 usos · 3,32 €/uso»). */
    detalle: String? = null,
) {
    Card(onClick = onClick, modifier = modifier) {
        Column {
            MiniaturaPrenda(
                prenda = prenda,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = prenda.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = prenda.categoria.etiqueta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                detalle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Foto de la prenda reducida (rememberImagenLocal, de D) o, si no hay foto, su color.
 * Mientras la foto carga se ve el color, así la rejilla no «salta».
 */
@Composable
fun MiniaturaPrenda(
    prenda: Prenda,
    modifier: Modifier = Modifier,
    ladoMaximo: Int = 384,
) {
    val imagen = rememberImagenLocal(prenda.rutaFoto, ladoMaximo)
    Box(modifier = modifier.background(prenda.color.toComposeColor())) {
        if (imagen != null) {
            Image(
                bitmap = imagen,
                contentDescription = prenda.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
