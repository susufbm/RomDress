package com.romdress.app.ui.screens.estadisticas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.ProvideVicoTheme
import com.patrykandpatrick.vico.compose.m3.common.rememberM3VicoTheme
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.romdress.app.domain.Prenda
import com.romdress.app.ui.components.coloresBasicos
import com.romdress.app.ui.components.rememberImagenLocal
import com.romdress.app.ui.components.toComposeColor
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil

/**
 * Pantalla `estadisticas`: prendas por categoría y por color, días apuntados por mes (gráfico de Vico),
 * top 5 por coste por uso y prendas sin usar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstadisticasScreen(
    viewModel: EstadisticasViewModel = hiltViewModel(),
) {
    // Lee el UiState del ViewModel; cada cambio en Room repinta la pantalla.
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Estadísticas") }) },
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            when {
                state.cargando -> CircularProgressIndicator(Modifier.padding(32.dp))
                state.totalPrendas == 0 -> Text(
                    text = "Añade prendas al armario para ver tus estadísticas.",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(32.dp),
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .widthIn(max = ANCHO_MAXIMO) // En tablet no se estira de lado a lado.
                        .fillMaxSize(),
                ) {
                    item {
                        Seccion("Prendas por categoría (${state.totalPrendas})") {
                            BarrasHorizontales(
                                state.porCategoria.map { (categoria, total) ->
                                    Barra(categoria.etiqueta, total, MaterialTheme.colorScheme.primary)
                                },
                            )
                        }
                    }
                    item {
                        Seccion("Reparto de colores") {
                            BarrasHorizontales(
                                state.porColor.map { (hex, total) -> Barra(nombreColor(hex), total, hex.toComposeColor()) },
                            )
                        }
                    }
                    item {
                        Seccion("Días apuntados por mes") { GraficoUsosPorMes(state.usosPorMes) }
                    }
                    item {
                        Seccion("Mejor coste por uso") {
                            if (state.mejorCoste.isEmpty()) {
                                TextoAyuda("Apunta en el calendario conjuntos con prendas que tengan precio para ver cuáles amortizas mejor.")
                            } else {
                                state.mejorCoste.forEachIndexed { i, fila ->
                                    FilaPrenda(
                                        prenda = fila.prenda,
                                        titulo = "${i + 1}. ${fila.prenda.nombre}",
                                        subtitulo = if (fila.usos == 1) "1 uso" else "${fila.usos} usos",
                                        valor = String.format(Locale.getDefault(), "%.2f %s/uso", fila.coste, state.simboloMoneda),
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Seccion("Sin usar en 90 días (${state.sinUsar.size})") {
                            if (state.sinUsar.isEmpty()) {
                                TextoAyuda("Todas tus prendas se han usado en los últimos 90 días.")
                            } else {
                                state.sinUsar.forEach { fila ->
                                    FilaPrenda(
                                        prenda = fila.prenda,
                                        titulo = fila.prenda.nombre,
                                        subtitulo = fila.ultimoUso?.let { "Última vez: ${it.format(FORMATO_DIA)}" } ?: "Sin estrenar",
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Tarjeta con título para cada bloque de la pantalla. */
@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            contenido()
        }
    }
}

/** Una fila del gráfico de barras horizontales: etiqueta, valor y color de la barra. */
private data class Barra(val etiqueta: String, val total: Int, val color: Color)

/** Barras horizontales hechas con Compose: la más larga es la de mayor valor y el resto, proporcionales. */
@Composable
private fun BarrasHorizontales(barras: List<Barra>) {
    val maximo = barras.maxOfOrNull { it.total }?.coerceAtLeast(1) ?: 1
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        barras.forEach { barra ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = barra.etiqueta,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(96.dp),
                )
                // Hueco de la barra; dentro, la parte rellena según total / máximo.
                Box(
                    Modifier
                        .weight(1f)
                        .height(18.dp),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(barra.total / maximo.toFloat())
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(barra.color)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(4.dp)), // Para que se vea el blanco.
                    )
                }
                Text(
                    text = barra.total.toString(),
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(32.dp),
                )
            }
        }
    }
}

/** Gráfico de columnas de Vico con los días apuntados en el calendario en cada uno de los últimos meses. */
@Composable
private fun GraficoUsosPorMes(datos: List<Pair<YearMonth, Int>>) {
    if (datos.all { it.second == 0 }) {
        TextoAyuda("Aún no hay días apuntados en el calendario.")
        return
    }
    // El productor de modelo es donde Vico lee los datos; se rellena cada vez que cambian.
    val modelo = remember { CartesianChartModelProducer() }
    LaunchedEffect(datos) {
        modelo.runTransaction { columnSeries { series(datos.map { it.second }) } }
    }
    // Eje X: el número de columna (0, 1, 2…) se traduce al nombre corto del mes.
    val etiquetas = remember(datos) { datos.map { it.first.format(FORMATO_MES).replaceFirstChar { c -> c.uppercase() } } }
    val formatoMes = remember(etiquetas) { CartesianValueFormatter { _, x, _ -> etiquetas.getOrElse(x.toInt()) { "" } } }
    // Eje Y: saltos enteros (1, 2, 3…) y como mucho unas 5 marcas.
    val paso = remember(datos) { ceil(datos.maxOf { it.second } / 5.0).coerceAtLeast(1.0) }

    ProvideVicoTheme(rememberM3VicoTheme()) { // Colores del tema Material 3 de la app.
        CartesianChartHost(
            chart = rememberCartesianChart(
                rememberColumnCartesianLayer(),
                startAxis = VerticalAxis.rememberStart(itemPlacer = remember(paso) { VerticalAxis.ItemPlacer.step({ paso }) }),
                bottomAxis = HorizontalAxis.rememberBottom(valueFormatter = formatoMes),
            ),
            modelProducer = modelo,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
        )
    }
}

/** Fila de una prenda: miniatura (o su color), nombre, detalle y, opcionalmente, un valor a la derecha. */
@Composable
private fun FilaPrenda(prenda: Prenda, titulo: String, subtitulo: String, valor: String? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        val foto = rememberImagenLocal(prenda.rutaFoto, ladoMaximo = 128)
        if (foto != null) {
            Image(
                bitmap = foto,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
        } else {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(prenda.color.toComposeColor()),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        valor?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
    }
}

/** Texto gris para cuando una sección no tiene datos. */
@Composable
private fun TextoAyuda(texto: String) {
    Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

// Nombre del color si es uno de los del formulario; si no, el código "#RRGGBB".
private fun nombreColor(hex: String): String =
    coloresBasicos.firstOrNull { it.second.equals(hex, ignoreCase = true) }?.first ?: hex

// Ancho máximo del contenido en pantallas grandes.
private val ANCHO_MAXIMO = 700.dp

// Formatos de fecha en español: «Dic» para el eje y «3 dic 2026» para el último uso.
private val ESPANOL: Locale = Locale.forLanguageTag("es-ES")
private val FORMATO_MES: DateTimeFormatter = DateTimeFormatter.ofPattern("LLL", ESPANOL)
private val FORMATO_DIA: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", ESPANOL)
