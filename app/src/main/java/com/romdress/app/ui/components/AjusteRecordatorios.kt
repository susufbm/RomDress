package com.romdress.app.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Ajuste «Recordatorios» (bloque D) para la pantalla de Ajustes: interruptor que pide el permiso de
 * notificaciones al activarlo (Android 13+) y programa los trabajos de WorkManager.
 */
@Composable
fun AjusteRecordatorios(
    modifier: Modifier = Modifier,
    viewModel: RecordatoriosViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val activados by viewModel.activados.collectAsStateWithLifecycle()
    // Aviso si se deniega el permiso; rememberSaveable para que no se pierda al girar.
    var sinPermiso by rememberSaveable { mutableStateOf(false) }

    // Antes de Android 13 no hace falta pedir permiso para notificar.
    fun tienePermiso() = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    // Pide el permiso; si lo conceden, activa los recordatorios.
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) viewModel.activar() else sinPermiso = true
    }

    Column(modifier) {
        // Toda la fila es pulsable y TalkBack la anuncia como interruptor.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = activados,
                    role = Role.Switch,
                    onValueChange = { quiere ->
                        sinPermiso = false
                        when {
                            !quiere -> viewModel.desactivar()
                            tienePermiso() -> viewModel.activar()
                            else -> pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                ),
        ) {
            Column(Modifier.weight(1f)) {
                Text("Recordatorios", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Cada noche a las 21:00 si no has apuntado el día, y cada semana si hay prendas sin usar en 90 días.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = activados, onCheckedChange = null) // null: el clic lo gestiona la fila.
        }

        // Si el permiso está denegado (o bloqueado tras dos negativas), se explica y se ofrece ir a los ajustes del móvil.
        if (sinPermiso) {
            Text(
                "Sin permiso de notificaciones. Si no vuelve a preguntarlo, actívalo en los ajustes del móvil.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
            TextButton(onClick = {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                context.startActivity(intent)
            }) { Text("Abrir ajustes del móvil") }
        }

        // Para comprobar las notificaciones sin esperar a las 21:00.
        if (activados) {
            TextButton(onClick = viewModel::probar) { Text("Enviar una de prueba") }
        }
    }
}
