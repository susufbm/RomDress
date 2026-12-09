package com.romdress.app.ui.components

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romdress.app.data.fotos.FotoGuardada

/**
 * Componente reutilizable para la foto de una prenda: enseña la foto actual y deja hacer una con la cámara
 * o elegirla de la galería. Al terminar llama a [onFotoGuardada] con la ruta del JPEG y su color dominante.
 * El permiso de cámara se pide al pulsar «Cámara»; si se deniega, la galería sigue funcionando.
 */
@Composable
fun FotoPrenda(
    rutaFoto: String?,
    onFotoGuardada: (FotoGuardada) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FotoPrendaViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val procesando by viewModel.procesando.collectAsStateWithLifecycle()
    // Fichero en el que está escribiendo la cámara; rememberSaveable para no perderlo si se gira mientras está abierta.
    var rutaPendiente by rememberSaveable { mutableStateOf<String?>(null) }
    // Mensaje si no se puede usar la cámara (permiso denegado o no hay app de cámara).
    var aviso by rememberSaveable { mutableStateOf<String?>(null) }

    // Antes de avisar, ajusta el color de la foto al círculo más parecido del formulario, para que se vea cuál se ha elegido.
    val alGuardar: (FotoGuardada) -> Unit = { foto ->
        onFotoGuardada(foto.copy(colorHex = foto.colorHex?.let(::colorBasicoMasCercano)))
    }

    // Abre la app de cámara; cuando vuelve, procesa la foto o borra el fichero vacío.
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { hecha ->
        val ruta = rutaPendiente ?: return@rememberLauncherForActivityResult
        rutaPendiente = null
        if (hecha) viewModel.procesarCamara(ruta, alGuardar) else viewModel.descartar(ruta)
    }

    // Abre el selector de fotos del sistema (no necesita ningún permiso).
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.procesarGaleria(uri, alGuardar)
    }

    // Prepara el fichero y lanza la cámara.
    fun abrirCamara() {
        val (ruta, uri) = viewModel.nuevoFicheroCamara()
        rutaPendiente = ruta
        try {
            camara.launch(uri)
        } catch (e: ActivityNotFoundException) {
            viewModel.descartar(ruta)
            rutaPendiente = null
            aviso = "No hay ninguna app de cámara. Elige la foto de la galería."
        }
    }

    // Pide el permiso de cámara; si lo conceden, abre la cámara.
    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) abrirCamara() else aviso = "Sin permiso de cámara. Puedes elegir la foto de la galería."
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Recuadro con la foto actual, un indicador mientras se procesa o «Sin foto».
        val imagen = rememberImagenLocal(rutaFoto)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            when {
                procesando -> CircularProgressIndicator()
                imagen != null -> Image(
                    bitmap = imagen,
                    contentDescription = "Foto de la prenda",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> Text("Sin foto", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Botones: cámara (pide permiso si hace falta) y galería.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                enabled = !procesando,
                onClick = {
                    aviso = null
                    val concedido = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                        PackageManager.PERMISSION_GRANTED
                    if (concedido) abrirCamara() else permisoCamara.launch(Manifest.permission.CAMERA)
                },
            ) { Text("Cámara") }
            OutlinedButton(
                enabled = !procesando,
                onClick = {
                    aviso = null
                    galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            ) { Text("Galería") }
        }

        // Aviso si la cámara no se pudo usar.
        aviso?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// Busca, entre los colores del formulario (coloresBasicos), el que más se parece al color de la foto.
// Primero mira si el color "tiene color" (saturación) o es neutro (negro, blanco, gris, beige), y solo compara
// con los de su grupo; así un azul marino oscuro no acaba en negro. Dentro del grupo, el más cercano en Lab.
private fun colorBasicoMasCercano(hex: String): String {
    val foto = hex.toComposeColor().toArgb()
    val esNeutro = { argb: Int -> FloatArray(3).also { ColorUtils.colorToHSL(argb, it) }.let { it[1] < 0.2f || it[2] < 0.06f } }
    val fotoNeutra = esNeutro(foto)
    val candidatos = coloresBasicos.filter { (_, basico) -> esNeutro(basico.toComposeColor().toArgb()) == fotoNeutra }
        .ifEmpty { coloresBasicos }
    return candidatos.minBy { (_, basico) -> distanciaLab(foto, basico.toComposeColor().toArgb()) }.second
}

// Distancia entre dos colores en el espacio Lab, que se parece más a cómo ve el ojo que comparar RGB.
private fun distanciaLab(a: Int, b: Int): Double {
    val labA = DoubleArray(3).also { ColorUtils.colorToLAB(a, it) }
    val labB = DoubleArray(3).also { ColorUtils.colorToLAB(b, it) }
    return ColorUtils.distanceEuclidean(labA, labB)
}
