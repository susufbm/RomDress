package com.romdress.app.ui.screens.ajustes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romdress.app.domain.Moneda
import com.romdress.app.domain.Tema
import com.romdress.app.ui.components.AjusteRecordatorios
import com.romdress.app.ui.components.FotoPrenda
import com.romdress.app.ui.screens.probador.TipoSilueta

/**
 * Pestaña de ajustes. Al ser un destino de la barra inferior no lleva flecha «atrás»:
 * se sale con la propia barra o con el botón atrás del sistema.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesScreen(
    onSesionCerrada: () -> Unit,
    viewModel: AjustesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmarCierre by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Ajustes") })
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
            Seccion("Cuenta")
            Text(state.email ?: "", style = MaterialTheme.typography.bodyLarge)

            HorizontalDivider()
            Seccion("Tema")
            GrupoOpciones(
                opciones = Tema.entries,
                seleccionada = state.tema,
                etiqueta = { it.etiqueta },
                onSeleccion = viewModel::onTema,
            )

            HorizontalDivider()
            Seccion("Silueta del monigote")
            GrupoOpciones(
                opciones = TipoSilueta.entries,
                seleccionada = state.silueta,
                etiqueta = { it.etiqueta },
                onSeleccion = viewModel::onSilueta,
            )

            HorizontalDivider()
            Seccion("Moneda")
            GrupoOpciones(
                opciones = Moneda.entries,
                seleccionada = state.moneda,
                etiqueta = { it.etiqueta },
                onSeleccion = viewModel::onMoneda,
            )

            // Bloque D: recordatorios con WorkManager y permiso de notificaciones pedido aquí, no al arrancar.
            HorizontalDivider()
            Seccion("Notificaciones")
            AjusteRecordatorios(Modifier.fillMaxWidth())

            HorizontalDivider()
            Seccion("Mi foto (probador con IA, experimental)")
            Text(
                "Una foto tuya de cuerpo entero, de frente y con buena luz. Solo se usa para generar la imagen del probador.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FotoPrenda(
                rutaFoto = state.fotoUsuario,
                onFotoGuardada = { viewModel.onFotoUsuario(it.ruta) },
                modifier = Modifier.fillMaxWidth(),
            )

            HorizontalDivider()
            OutlinedButton(
                onClick = { confirmarCierre = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Cerrar sesión")
            }
        }
    }

    if (confirmarCierre) {
        AlertDialog(
            onDismissRequest = { confirmarCierre = false },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Tendrás que volver a iniciar sesión para ver tu armario.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarCierre = false
                    viewModel.cerrarSesion(onSesionCerrada)
                }) { Text("Cerrar sesión") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCierre = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun Seccion(titulo: String) {
    Text(titulo, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
}

/**
 * Lista de opciones con RadioButton. Toda la fila es pulsable (no solo el círculo)
 * y TalkBack la anuncia como botón de opción gracias a selectable + Role.RadioButton.
 */
@Composable
private fun <T> GrupoOpciones(
    opciones: List<T>,
    seleccionada: T,
    etiqueta: (T) -> String,
    onSeleccion: (T) -> Unit,
) {
    Column(Modifier.selectableGroup()) {
        opciones.forEach { opcion ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = opcion == seleccionada,
                        onClick = { onSeleccion(opcion) },
                        role = Role.RadioButton,
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = opcion == seleccionada, onClick = null)
                Text(etiqueta(opcion), Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}