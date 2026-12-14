package com.romdress.app.ui.screens.probador

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romdress.app.domain.Conjunto
import com.romdress.app.ui.components.EstadoVacio

/**
 * Pantalla `probador`: el monigote dibujado con Compose Canvas, cada zona del color de su
 * prenda y la miniatura al lado. Se elige el conjunto y la silueta, y se puede compartir
 * el resultado como imagen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProbadorScreen(
    onVerConjunto: (Long) -> Unit,
    onIrAConjuntos: () -> Unit,
    /** EXPERIMENTO: abre «Verme con este conjunto» (imagen generada con IA). */
    onVermeConIa: (Long) -> Unit = {},
    onVolver: () -> Unit,
    viewModel: ProbadorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Probador") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (state.seleccionado != null) {
                        if (state.compartiendo) {
                            CircularProgressIndicator(Modifier.padding(12.dp).size(24.dp), strokeWidth = 2.dp)
                        } else {
                            IconButton(onClick = {
                                viewModel.compartir { uri, nombre ->
                                    context.startActivity(intentCompartir(uri, nombre))
                                }
                            }) {
                                Icon(Icons.Default.Share, contentDescription = "Compartir el conjunto como imagen")
                            }
                        }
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
                // En horizontal (o tablet) el monigote va a la izquierda y los controles a la derecha:
                // en vertical no cabría a lo alto.
                else -> BoxWithConstraints(Modifier.fillMaxSize()) {
                    val horizontal = maxWidth > maxHeight
                    if (horizontal) {
                        Row(Modifier.fillMaxSize()) {
                            MonigoteConMiniaturas(
                                conjunto = seleccionado,
                                silueta = state.silueta,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(16.dp),
                            )
                            Column(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                Selectores(state, seleccionado, viewModel::elegir, viewModel::elegirSilueta)
                                PieProbador(seleccionado, onVerConjunto, onVermeConIa)
                            }
                        }
                    } else {
                        Column(Modifier.fillMaxSize()) {
                            Selectores(state, seleccionado, viewModel::elegir, viewModel::elegirSilueta)
                            MonigoteConMiniaturas(
                                conjunto = seleccionado,
                                silueta = state.silueta,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(16.dp),
                            )
                            PieProbador(seleccionado, onVerConjunto, onVermeConIa)
                        }
                    }
                }
            }
        }
    }
}

/** Elegir conjunto y silueta (la silueta, provisional hasta que esté en Ajustes). */
@Composable
private fun Selectores(
    state: ProbadorUiState,
    seleccionado: Conjunto,
    onElegir: (Conjunto) -> Unit,
    onElegirSilueta: (TipoSilueta) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(state.conjuntos, key = { it.id }) { conjunto ->
            FilterChip(
                selected = conjunto.id == seleccionado.id,
                onClick = { onElegir(conjunto) },
                label = { Text(conjunto.nombre) },
            )
        }
    }
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        TipoSilueta.entries.forEachIndexed { i, tipo ->
            SegmentedButton(
                selected = tipo == state.silueta,
                onClick = { onElegirSilueta(tipo) },
                shape = SegmentedButtonDefaults.itemShape(i, TipoSilueta.entries.size),
                label = { Text(tipo.etiqueta) },
            )
        }
    }
}

/** Aviso de conjunto vacío y botón para editarlo. */
@Composable
private fun PieProbador(seleccionado: Conjunto, onVerConjunto: (Long) -> Unit, onVermeConIa: (Long) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        if (seleccionado.prendas.isEmpty()) {
            Text(
                text = "Este conjunto aún no tiene prendas",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 8.dp),
            )
        }
        OutlinedButton(
            onClick = { onVerConjunto(seleccionado.id) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Editar «${seleccionado.nombre}»")
        }
        if (seleccionado.prendas.isNotEmpty()) {
            OutlinedButton(
                onClick = { onVermeConIa(seleccionado.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Verme con este conjunto (IA)")
            }
        }
    }
}
