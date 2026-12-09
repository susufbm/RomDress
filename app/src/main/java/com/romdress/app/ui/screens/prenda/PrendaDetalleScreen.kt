package com.romdress.app.ui.screens.prenda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romdress.app.domain.costePorUso
import com.romdress.app.ui.components.MiniaturaPrenda

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrendaDetalleScreen(
    onEditar: () -> Unit,
    onVolver: () -> Unit,
    viewModel: PrendaDetalleViewModel = hiltViewModel(),
) {
    val prenda by viewModel.prenda.collectAsStateWithLifecycle()
    val vecesUsada by viewModel.vecesUsada.collectAsStateWithLifecycle()
    var confirmarBorrado by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(prenda?.nombre ?: "") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = onEditar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = { confirmarBorrado = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Borrar")
                    }
                },
            )
        },
    ) { innerPadding ->
        val p = prenda
        if (p == null) {
            Box(Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MiniaturaPrenda(
                prenda = p,
                ladoMaximo = 1024,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
            )
            Text(p.nombre, style = MaterialTheme.typography.headlineSmall)
            Campo("Categoría", p.categoria.etiqueta)
            Campo("Temporada", p.temporada.etiqueta)
            Campo("Estilo", p.estilo.etiqueta)
            p.tienda?.let { Campo("Tienda", it) }
            p.referencia?.let { Campo("Referencia", it) }
            p.codigoBarras?.let { Campo("Código de barras", it) }
            p.precio?.let { Campo("Precio", "%.2f €".format(it)) }
            Campo("Veces llevada", if (vecesUsada == 0) "Sin estrenar" else "$vecesUsada")
            p.costePorUso(vecesUsada)?.let { Campo("Coste por uso", "%.2f €".format(it)) }
        }
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Borrar prenda?") },
            text = { Text("Desaparecerá también de los conjuntos en los que esté.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBorrado = false
                    viewModel.borrar(onBorrada = onVolver)
                }) { Text("Borrar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun Campo(etiqueta: String, valor: String) {
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}
