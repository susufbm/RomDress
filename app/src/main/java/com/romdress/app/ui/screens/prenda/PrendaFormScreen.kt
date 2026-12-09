package com.romdress.app.ui.screens.prenda

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romdress.app.domain.Categoria
import com.romdress.app.domain.Estilo
import com.romdress.app.domain.Temporada
import com.romdress.app.ui.components.FotoPrenda
import com.romdress.app.ui.components.coloresBasicos
import com.romdress.app.ui.components.toComposeColor

/**
 * Alta y edición de prenda a mano. El escáner (semana 3) y la foto de D (semana 4)
 * entrarán aquí como dos vías más de rellenar el formulario.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrendaFormScreen(
    onGuardado: () -> Unit,
    onEscanear: () -> Unit,
    codigoEscaneado: String? = null,
    onCodigoConsumido: () -> Unit = {},
    viewModel: PrendaFormViewModel = hiltViewModel(),
) {
    // Resultado del escáner: se entrega al ViewModel una sola vez y se limpia de la entrada de navegación.
    LaunchedEffect(codigoEscaneado) {
        codigoEscaneado?.let {
            viewModel.onCodigoEscaneado(it)
            onCodigoConsumido()
        }
    }

    val nombre by viewModel.nombre.collectAsStateWithLifecycle()
    val categoria by viewModel.categoria.collectAsStateWithLifecycle()
    val color by viewModel.color.collectAsStateWithLifecycle()
    val tienda by viewModel.tienda.collectAsStateWithLifecycle()
    val referencia by viewModel.referencia.collectAsStateWithLifecycle()
    val codigoBarras by viewModel.codigoBarras.collectAsStateWithLifecycle()
    val mensajeCatalogo by viewModel.mensajeCatalogo.collectAsStateWithLifecycle()
    val precio by viewModel.precio.collectAsStateWithLifecycle()
    val temporada by viewModel.temporada.collectAsStateWithLifecycle()
    val estilo by viewModel.estilo.collectAsStateWithLifecycle()
    val errorNombre by viewModel.errorNombre.collectAsStateWithLifecycle()
    val rutaFoto by viewModel.rutaFoto.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (viewModel.esEdicion) "Editar prenda" else "Nueva prenda") })
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Las tres vías de alta: foto (D), etiqueta escaneada o escrita (A), y a mano.
            Seccion("Foto")
            FotoPrenda(
                rutaFoto = rutaFoto,
                onFotoGuardada = viewModel::onFoto,
                modifier = Modifier.fillMaxWidth(),
            )

            // Vía 2 de alta: escanear la etiqueta y buscar en el catálogo. Sin cámara, el código se escribe a mano.
            Seccion("Etiqueta")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = codigoBarras,
                    onValueChange = viewModel::onCodigoBarras,
                    label = { Text("Código de barras") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(onClick = viewModel::buscarEnCatalogo, enabled = codigoBarras.isNotBlank()) {
                    Text("Buscar")
                }
            }
            Button(onClick = onEscanear, modifier = Modifier.fillMaxWidth()) {
                Text("Escanear etiqueta")
            }
            mensajeCatalogo?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (it.startsWith("Encontrada")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                )
            }

            Seccion("Prenda")
            OutlinedTextField(
                value = nombre,
                onValueChange = viewModel::onNombre,
                label = { Text("Nombre *") },
                isError = errorNombre != null,
                supportingText = errorNombre?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Seccion("Categoría")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Categoria.entries) { c ->
                    FilterChip(
                        selected = categoria == c.name,
                        onClick = { viewModel.onCategoria(c) },
                        label = { Text(c.etiqueta) },
                    )
                }
            }

            Seccion("Color")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                items(coloresBasicos) { (_, hex) ->
                    val seleccionado = color.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .border(
                                width = if (seleccionado) 3.dp else 1.dp,
                                color = if (seleccionado) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline,
                                shape = CircleShape,
                            )
                            .padding(3.dp)
                            .background(hex.toComposeColor(), CircleShape)
                            .clickable { viewModel.onColor(hex) },
                    )
                }
            }

            Seccion("Temporada")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Temporada.entries) { t ->
                    FilterChip(
                        selected = temporada == t.name,
                        onClick = { viewModel.onTemporada(t) },
                        label = { Text(t.etiqueta) },
                    )
                }
            }

            Seccion("Estilo")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Estilo.entries) { e ->
                    FilterChip(
                        selected = estilo == e.name,
                        onClick = { viewModel.onEstilo(e) },
                        label = { Text(e.etiqueta) },
                    )
                }
            }

            OutlinedTextField(
                value = tienda,
                onValueChange = viewModel::onTienda,
                label = { Text("Tienda") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = referencia,
                onValueChange = viewModel::onReferencia,
                label = { Text("Referencia de la etiqueta") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = precio,
                onValueChange = viewModel::onPrecio,
                label = { Text("Precio (€)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = { viewModel.guardar(onGuardado) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) {
                Text("Guardar")
            }
        }
    }
}

@Composable
private fun Seccion(titulo: String) {
    Text(titulo, style = MaterialTheme.typography.labelLarge)
}
