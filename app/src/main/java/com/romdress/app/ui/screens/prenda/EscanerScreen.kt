package com.romdress.app.ui.screens.prenda

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

/**
 * Escáner de la etiqueta: CameraX enseña la cámara y ML Kit (modelo empaquetado en el APK,
 * sin descargas) lee el código de barras. Al primer código leído se devuelve a la pantalla anterior.
 *
 * Permiso de cámara: se pide al entrar; si se deniega, la pantalla lo dice y ofrece volver
 * para escribir la referencia a mano (la app sigue funcionando sin cámara).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EscanerScreen(
    onCodigoLeido: (String) -> Unit,
    onVolver: () -> Unit,
) {
    val context = LocalContext.current
    var permisoConcedido by rememberSaveable {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var permisoPedido by rememberSaveable { mutableStateOf(false) }

    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        permisoConcedido = concedido
        permisoPedido = true
    }

    LaunchedEffect(Unit) {
        if (!permisoConcedido && !permisoPedido) pedirPermiso.launch(Manifest.permission.CAMERA)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Escanear etiqueta") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding).fillMaxSize()) {
            when {
                permisoConcedido -> VistaCamara(onCodigoLeido = onCodigoLeido)
                permisoPedido -> Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "Sin permiso de cámara no se puede escanear. Puedes escribir la referencia de la etiqueta a mano.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Button(onClick = { pedirPermiso.launch(Manifest.permission.CAMERA) }, modifier = Modifier.padding(top = 16.dp)) {
                        Text("Volver a pedir permiso")
                    }
                    Button(onClick = onVolver, modifier = Modifier.padding(top = 8.dp)) {
                        Text("Escribir a mano")
                    }
                }
            }
        }
    }
}

@Composable
private fun VistaCamara(onCodigoLeido: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Solo EAN/UPC (los de las etiquetas de tienda). Code 128 y QR se dejan fuera: dan falsos positivos
    // con cualquier textura a rayas (un teclado, una persiana).
    val scanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E,
                )
                .build(),
        )
    }
    // Se exige leer el MISMO código en dos frames seguidos antes de darlo por bueno,
    // y se entrega una sola vez aunque la cámara siga enfocándolo.
    var ultimoLeido by remember { mutableStateOf<String?>(null) }
    var entregado by remember { mutableStateOf(false) }

    val controller = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            setImageAnalysisAnalyzer(
                ContextCompat.getMainExecutor(context),
                MlKitAnalyzer(listOf(scanner), COORDINATE_SYSTEM_VIEW_REFERENCED, ContextCompat.getMainExecutor(context)) { result ->
                    val codigo = result?.getValue(scanner)?.firstOrNull()?.rawValue
                        ?.takeIf { it.length in 8..13 && it.all(Char::isDigit) }
                    if (codigo != null && !entregado) {
                        if (codigo == ultimoLeido) {
                            entregado = true
                            onCodigoLeido(codigo)
                        } else {
                            ultimoLeido = codigo
                        }
                    }
                },
            )
        }
    }

    DisposableEffect(lifecycleOwner) {
        controller.bindToLifecycle(lifecycleOwner)
        onDispose {
            controller.unbind()
            scanner.close()
        }
    }

    AndroidView(
        factory = { ctx -> PreviewView(ctx).apply { this.controller = controller } },
        modifier = Modifier.fillMaxSize(),
    )
}
