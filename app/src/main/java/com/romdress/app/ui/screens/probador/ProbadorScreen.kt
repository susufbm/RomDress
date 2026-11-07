package com.romdress.app.ui.screens.probador

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romdress.app.R
import com.romdress.app.domain.Conjunto
import com.romdress.app.ui.components.EstadoVacio
import com.romdress.app.ui.screens.conjuntos.MiniaturaPrenda

/**
 * Pantalla `probador` v1: la silueta como imagen y, encima, la miniatura de la prenda
 * de cada zona colocada con un Box. En la semana 5 el monigote pasa a Compose Canvas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProbadorScreen(
    onVerConjunto: (Long) -> Unit,
    onIrAConjuntos: () -> Unit,
    onVolver: () -> Unit,
    viewModel: ProbadorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Probador") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { innerPadding ->
        val seleccionado = state.seleccionado
        Box(Modifier.padding(innerPadding).fillMaxSize()) {
            when {
                state.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                seleccionado == null -> EstadoVacio(
                    mensaje = "Aún no tienes conjuntos para probarte",
                    textoBoton = "Crear conjunto",
                    onClick = onIrAConjuntos,
                )
                else -> Column(Modifier.fillMaxSize()) {
                    // Elegir conjunto desde el probador
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.conjuntos, key = { it.id }) { conjunto ->
                            FilterChip(
                                selected = conjunto.id == seleccionado.id,
                                onClick = { viewModel.elegir(conjunto) },
                                label = { Text(conjunto.nombre) },
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        MonigoteV1(
                            conjunto = seleccionado,
                            modifier = Modifier
                                .fillMaxHeight()
                                .aspectRatio(SiluetaMonigote.PROPORCION),
                        )
                    }

                    if (seleccionado.prendas.isEmpty()) {
                        Text(
                            text = "Este conjunto aún no tiene prendas",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                    }
                    OutlinedButton(
                        onClick = { onVerConjunto(seleccionado.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        Text("Editar «${seleccionado.nombre}»")
                    }
                }
            }
        }
    }
}

/**
 * Monigote v1: imagen de la silueta + una miniatura cuadrada centrada en cada zona.
 * Las posiciones salen de SiluetaMonigote (coordenadas 0-1) multiplicadas por el tamaño real.
 */
@Composable
private fun MonigoteV1(conjunto: Conjunto, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        Image(
            painter = painterResource(R.drawable.silueta_monigote),
            contentDescription = "Silueta con el conjunto ${conjunto.nombre}",
            contentScale = ContentScale.FillBounds,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxSize(),
        )
        SiluetaMonigote.zonas.forEach { (zona, rect) ->
            val prenda = conjunto.prendas[zona] ?: return@forEach
            val anchoZona = maxWidth * rect.width
            val altoZona = maxHeight * rect.height
            val lado = minOf(anchoZona, altoZona)
            MiniaturaPrenda(
                prenda = prenda,
                modifier = Modifier
                    .offset(
                        x = maxWidth * rect.left + (anchoZona - lado) / 2,
                        y = maxHeight * rect.top + (altoZona - lado) / 2,
                    )
                    .size(lado),
            )
        }
    }
}
