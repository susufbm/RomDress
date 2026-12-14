package com.romdress.app.ui.screens.probador

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romdress.app.ui.components.rememberImagenLocal

/**
 * EXPERIMENTO · «Verme con este conjunto»: pide a Gemini una foto de la persona vestida con el conjunto.
 * Necesita la foto del usuario (Ajustes) y la clave de API en local.properties. Fuera de la entrega.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProbadorIaScreen(
    onIrAAjustes: () -> Unit,
    onVolver: () -> Unit,
    viewModel: ProbadorIaViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val imagen = rememberImagenLocal(state.imagen, 1536)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.conjunto?.let { "Verme con «${it.nombre}»" } ?: "Verme con el conjunto") },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
                },
                actions = {
                    if (state.imagen != null && !state.generando) {
                        IconButton(onClick = {
                            viewModel.uriParaCompartir()?.let { uri ->
                                context.startActivity(intentCompartir(uri, state.conjunto?.nombre ?: "conjunto"))
                            }
                        }) { Icon(Icons.Default.Share, contentDescription = "Compartir") }
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when {
                !state.disponible -> Aviso(
                    "Falta la clave de Gemini. Añade GEMINI_API_KEY=... en local.properties y vuelve a compilar.",
                )
                state.fotoUsuario == null -> {
                    Aviso("Para verte con el conjunto hace falta una foto tuya de cuerpo entero.")
                    Button(onClick = onIrAAjustes) { Text("Elegir mi foto en Ajustes") }
                }
                state.conjunto?.prendas.isNullOrEmpty() -> Aviso("Este conjunto no tiene prendas.")
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(3f / 4f),
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            state.generando -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Text(
                                    "Generando… suele tardar entre 5 y 20 segundos",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 12.dp),
                                )
                            }
                            imagen != null -> Image(
                                bitmap = imagen,
                                contentDescription = "Tú con el conjunto",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize(),
                            )
                            else -> Text(
                                "Pulsa «Generar» para ver cómo te queda.",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    state.error?.let { Aviso(it, esError = true) }
                    Button(
                        onClick = viewModel::generar,
                        enabled = !state.generando,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(if (state.imagen == null) "Generar" else "Generar otra vez") }
                    OutlinedButton(onClick = onIrAAjustes, modifier = Modifier.fillMaxWidth()) {
                        Text("Cambiar mi foto")
                    }
                    Text(
                        "Las prendas sin foto se describen por nombre y color. La imagen se genera con Gemini y lleva marca de agua SynthID.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun Aviso(texto: String, esError: Boolean = false) {
    Text(
        texto,
        style = MaterialTheme.typography.bodyMedium,
        color = if (esError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}
