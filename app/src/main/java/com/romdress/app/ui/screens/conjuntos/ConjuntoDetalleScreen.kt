package com.romdress.app.ui.screens.conjuntos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romdress.app.domain.Prenda
import com.romdress.app.domain.Zona

/**
 * Pantalla `conjunto/{id}`: las cuatro zonas con su prenda. Desde aquí se elige o cambia
 * la prenda de cada zona, se marca como favorito, se renombra, se borra, se abre en el probador
 * y se apunta en el calendario de hoy («me lo he puesto hoy»), con las veces que se ha usado.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConjuntoDetalleScreen(
    onProbar: () -> Unit,
    onVolver: () -> Unit,
    viewModel: ConjuntoDetalleViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val conjunto = state.conjunto

    // Estado de diálogos y selector en rememberSaveable: sobreviven al giro.
    var zonaEnSelector by rememberSaveable { mutableStateOf<String?>(null) }
    var mostrarRenombrar by rememberSaveable { mutableStateOf(false) }
    var confirmarBorrado by rememberSaveable { mutableStateOf(false) }
    var confirmarCambioHoy by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(conjunto?.nombre.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (conjunto != null) {
                        IconButton(onClick = viewModel::alternarFavorito) {
                            Icon(
                                imageVector = if (conjunto.favorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (conjunto.favorito) "Quitar de favoritos" else "Marcar como favorito",
                            )
                        }
                        IconButton(onClick = { mostrarRenombrar = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Cambiar nombre")
                        }
                        IconButton(onClick = { confirmarBorrado = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Borrar conjunto")
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding).fillMaxSize()) {
            when {
                state.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                conjunto == null -> Text(
                    text = "Este conjunto ya no existe",
                    modifier = Modifier.align(Alignment.Center),
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "uso") {
                        UsoTarjeta(
                            vecesUsado = state.vecesUsado,
                            puestoHoy = state.puestoHoy,
                            onPonermeloHoy = {
                                if (state.otroConjuntoHoy) {
                                    confirmarCambioHoy = true
                                } else {
                                    viewModel.ponermeloHoy()
                                }
                            },
                        )
                    }
                    items(Zona.entries, key = { it.name }) { zona ->
                        ZonaFila(
                            zona = zona,
                            prenda = conjunto.prendas[zona],
                            onElegir = { zonaEnSelector = zona.name },
                            onQuitar = { viewModel.quitarPrenda(zona) },
                        )
                    }
                    item {
                        OutlinedButton(
                            onClick = onProbar,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null)
                            Text("Ver en el probador", Modifier.padding(start = 8.dp))
                        }
                    }
                }
            }
        }
    }

    val zonaAbierta = zonaEnSelector?.let { nombre -> Zona.entries.firstOrNull { it.name == nombre } }
    if (zonaAbierta != null && conjunto != null) {
        SelectorPrendasZona(
            zona = zonaAbierta,
            prendas = state.prendasPorZona[zonaAbierta].orEmpty(),
            seleccionadaId = conjunto.prendas[zonaAbierta]?.id,
            onElegir = { prenda ->
                viewModel.ponerPrenda(zonaAbierta, prenda)
                zonaEnSelector = null
            },
            onCerrar = { zonaEnSelector = null },
        )
    }

    if (mostrarRenombrar && conjunto != null) {
        NombreConjuntoDialog(
            titulo = "Cambiar nombre",
            textoConfirmar = "Guardar",
            nombreInicial = conjunto.nombre,
            onConfirmar = { nombre ->
                mostrarRenombrar = false
                viewModel.renombrar(nombre)
            },
            onCancelar = { mostrarRenombrar = false },
        )
    }

    if (confirmarCambioHoy) {
        AlertDialog(
            onDismissRequest = { confirmarCambioHoy = false },
            title = { Text("¿Cambiar el conjunto de hoy?") },
            text = { Text("Hoy ya tienes apuntado otro conjunto en el calendario. Se sustituirá por este.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarCambioHoy = false
                    viewModel.ponermeloHoy()
                }) { Text("Cambiar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCambioHoy = false }) { Text("Cancelar") }
            },
        )
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Borrar conjunto?") },
            text = { Text("Las prendas seguirán en el armario; solo se borra el conjunto.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBorrado = false
                    viewModel.borrar(onBorrado = onVolver)
                }) { Text("Borrar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun ZonaFila(
    zona: Zona,
    prenda: Prenda?,
    onElegir: () -> Unit,
    onQuitar: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            MiniaturaPrenda(prenda = prenda, modifier = Modifier.size(64.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = zona.etiqueta,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = prenda?.nombre ?: "Vacía",
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                prenda?.let {
                    Text(
                        text = it.categoria.etiqueta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                TextButton(onClick = onElegir) { Text(if (prenda == null) "Elegir" else "Cambiar") }
                if (prenda != null) {
                    TextButton(onClick = onQuitar) { Text("Quitar") }
                }
            }
        }
    }
}

/** Veces usado y botón para apuntar el conjunto en el calendario de hoy. */
@Composable
private fun UsoTarjeta(
    vecesUsado: Int,
    puestoHoy: Boolean,
    onPonermeloHoy: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(
                text = when (vecesUsado) {
                    0 -> "Aún no te lo has puesto"
                    1 -> "Usado 1 vez"
                    else -> "Usado $vecesUsado veces"
                },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            if (puestoHoy) {
                OutlinedButton(onClick = {}, enabled = false) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Puesto hoy", Modifier.padding(start = 6.dp))
                }
            } else {
                Button(onClick = onPonermeloHoy) { Text("Me lo he puesto hoy") }
            }
        }
    }
}
