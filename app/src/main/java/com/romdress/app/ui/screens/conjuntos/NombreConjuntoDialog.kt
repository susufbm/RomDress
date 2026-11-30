package com.romdress.app.ui.screens.conjuntos

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * Diálogo para poner nombre a un conjunto (crear o renombrar).
 * El texto va en rememberSaveable: sobrevive al giro de pantalla.
 */
@Composable
fun NombreConjuntoDialog(
    titulo: String,
    textoConfirmar: String,
    nombreInicial: String = "",
    onConfirmar: (String) -> Unit,
    onCancelar: () -> Unit,
) {
    var nombre by rememberSaveable { mutableStateOf(nombreInicial) }
    var intentado by rememberSaveable { mutableStateOf(false) }
    val error = intentado && nombre.isBlank()

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                isError = error,
                supportingText = if (error) { { Text("El nombre es obligatorio") } } else null,
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = {
                intentado = true
                if (nombre.isNotBlank()) onConfirmar(nombre.trim())
            }) { Text(textoConfirmar) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        },
    )
}
