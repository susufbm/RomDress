package com.romdress.app.ui.screens.conjuntos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.romdress.app.domain.Prenda
import com.romdress.app.domain.Zona

/** Nombre legible de cada zona del monigote (Zona es del bloque A y no lleva etiqueta). */
val Zona.etiqueta: String
    get() = when (this) {
        Zona.CABEZA -> "Cabeza"
        Zona.TORSO -> "Torso"
        Zona.PIERNAS -> "Piernas"
        Zona.PIES -> "Pies"
    }

/**
 * Selector de prendas para una zona: muestra solo las prendas cuya categoría cae en esa zona
 * (Categoria.zona). Al tocar una se devuelve con onElegir.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorPrendasZona(
    zona: Zona,
    prendas: List<Prenda>,
    seleccionadaId: Long?,
    onElegir: (Prenda) -> Unit,
    onCerrar: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onCerrar) {
        Text(
            text = "Elegir prenda · ${zona.etiqueta}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (prendas.isEmpty()) {
            Text(
                text = "No tienes prendas para esta zona. Añádelas desde el armario.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                items(prendas, key = { it.id }) { prenda ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onElegir(prenda) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        MiniaturaPrenda(prenda = prenda, modifier = Modifier.size(48.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = prenda.nombre,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = prenda.categoria.etiqueta,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (prenda.id == seleccionadaId) {
                            Icon(Icons.Default.Check, contentDescription = "Seleccionada")
                        }
                    }
                }
            }
        }
    }
}
