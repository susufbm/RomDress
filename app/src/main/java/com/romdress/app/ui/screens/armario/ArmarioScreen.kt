package com.romdress.app.ui.screens.armario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romdress.app.domain.Categoria
import com.romdress.app.domain.costePorUso
import com.romdress.app.ui.components.EstadoVacio
import com.romdress.app.ui.components.PrendaCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArmarioScreen(
    onPrendaClick: (Long) -> Unit,
    onNuevaPrenda: () -> Unit,
    viewModel: ArmarioViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi armario") },
                actions = {
                    // Menú de orden: un icono con desplegable, el criterio actual marcado.
                    var abierto by remember { mutableStateOf(false) }
                    IconButton(onClick = { abierto = true }) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Ordenar")
                    }
                    DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                        OrdenArmario.entries.forEach { o ->
                            DropdownMenuItem(
                                text = { Text(o.etiqueta) },
                                leadingIcon = {
                                    if (o == state.orden) Icon(Icons.Default.Check, contentDescription = null)
                                },
                                onClick = { viewModel.onOrden(o); abierto = false },
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevaPrenda) {
                Icon(Icons.Default.Add, contentDescription = "Añadir prenda")
            }
        },
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            OutlinedTextField(
                value = state.textoBusqueda,
                onValueChange = viewModel::onBusqueda,
                label = { Text("Buscar") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = state.filtroCategoria == null,
                        onClick = { viewModel.onFiltro(null) },
                        label = { Text("Todas") },
                    )
                }
                items(Categoria.entries) { categoria ->
                    FilterChip(
                        selected = state.filtroCategoria == categoria,
                        onClick = { viewModel.onFiltro(categoria) },
                        label = { Text(categoria.etiqueta) },
                    )
                }
            }

            when {
                state.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.prendas.isEmpty() -> EstadoVacio(
                    mensaje = if (state.textoBusqueda.isBlank() && state.filtroCategoria == null)
                        "Aún no tienes prendas en el armario"
                    else
                        "Ninguna prenda coincide con el filtro",
                    textoBoton = "Añadir prenda",
                    onClick = onNuevaPrenda,
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.prendas, key = { it.id }) { prenda ->
                        val veces = state.usos[prenda.id] ?: 0
                        val coste = prenda.costePorUso(veces)
                        PrendaCard(
                            prenda = prenda,
                            onClick = { onPrendaClick(prenda.id) },
                            detalle = when {
                                veces == 0 && coste == null -> null
                                veces == 0 -> "Sin estrenar"
                                coste == null -> "$veces usos"
                                else -> "%d usos · %.2f €/uso".format(veces, coste)
                            },
                        )
                    }
                }
            }
        }
    }
}
