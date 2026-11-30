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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.romdress.app.domain.Conjunto
import com.romdress.app.domain.Zona
import com.romdress.app.ui.components.EstadoVacio

/** Pantalla `conjuntos`: lista de conjuntos y alta de uno nuevo con nombre. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConjuntosScreen(
    onConjuntoClick: (Long) -> Unit,
    onProbador: () -> Unit,
    viewModel: ConjuntosViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var mostrarNuevo by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Conjuntos") },
                actions = {
                    IconButton(onClick = onProbador) {
                        Icon(Icons.Default.Person, contentDescription = "Abrir el probador")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarNuevo = true }) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo conjunto")
            }
        },
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding).fillMaxSize()) {
            when {
                state.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.conjuntos.isEmpty() -> EstadoVacio(
                    mensaje = "Aún no tienes conjuntos",
                    textoBoton = "Crear conjunto",
                    onClick = { mostrarNuevo = true },
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.conjuntos, key = { it.id }) { conjunto ->
                        ConjuntoCard(
                            conjunto = conjunto,
                            onClick = { onConjuntoClick(conjunto.id) },
                            onFavorito = { viewModel.alternarFavorito(conjunto) },
                        )
                    }
                }
            }
        }
    }

    if (mostrarNuevo) {
        NombreConjuntoDialog(
            titulo = "Nuevo conjunto",
            textoConfirmar = "Crear",
            onConfirmar = { nombre ->
                mostrarNuevo = false
                viewModel.crear(nombre, onCreado = onConjuntoClick)
            },
            onCancelar = { mostrarNuevo = false },
        )
    }
}

@Composable
private fun ConjuntoCard(
    conjunto: Conjunto,
    onClick: () -> Unit,
    onFavorito: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = conjunto.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${conjunto.prendas.size} de ${Zona.entries.size} zonas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onFavorito) {
                    Icon(
                        imageVector = if (conjunto.favorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (conjunto.favorito) "Quitar de favoritos" else "Marcar como favorito",
                        tint = if (conjunto.favorito) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            // Una miniatura por zona, en orden cabeza → pies; las vacías salen en gris.
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                Zona.entries.forEach { zona ->
                    MiniaturaPrenda(prenda = conjunto.prendas[zona], modifier = Modifier.size(48.dp))
                }
            }
        }
    }
}
