package com.romdress.app.ui.screens.calendario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.romdress.app.domain.Conjunto
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Pantalla `calendario`: el mes en rejilla; al tocar un día se elige (o se quita) el conjunto que te pusiste. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarioScreen(
    viewModel: CalendarioViewModel = hiltViewModel(),
) {
    // Lee el UiState del ViewModel; cada cambio repinta la pantalla.
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Día tocado, en epochDay para que sobreviva al giro; null = diálogo cerrado.
    var diaElegido by rememberSaveable { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Calendario") }) },
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            CabeceraMes(
                mes = state.mes,
                onAnterior = viewModel::mesAnterior,
                onSiguiente = viewModel::mesSiguiente,
            )
            if (state.cargando) {
                CircularProgressIndicator(Modifier.padding(32.dp))
            } else {
                RejillaMes(
                    mes = state.mes,
                    diasConRegistro = state.registros.keys,
                    onDiaClick = { dia -> diaElegido = dia.toEpochDay() },
                )
            }
        }
    }

    // Si hay un día tocado, abre el diálogo para elegir el conjunto de ese día.
    diaElegido?.let { epochDay ->
        val dia = LocalDate.ofEpochDay(epochDay)
        val registro = state.registros[dia]
        ElegirConjuntoDialog(
            dia = dia,
            conjuntos = state.conjuntos,
            conjuntoActualId = registro?.conjuntoId,
            onElegir = { conjuntoId ->
                viewModel.registrar(dia, conjuntoId)
                diaElegido = null
            },
            onQuitar = registro?.let { r ->
                {
                    viewModel.borrar(r)
                    diaElegido = null
                }
            },
            onCerrar = { diaElegido = null },
        )
    }
}

/** Flechas para cambiar de mes y el nombre del mes en medio. */
@Composable
private fun CabeceraMes(
    mes: YearMonth,
    onAnterior: () -> Unit,
    onSiguiente: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .widthIn(max = ANCHO_MAXIMO)
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        IconButton(onClick = onAnterior) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mes anterior")
        }
        Text(
            text = mes.format(FORMATO_MES).replaceFirstChar { it.uppercase() }, // «Noviembre 2026».
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onSiguiente) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Mes siguiente")
        }
    }
}

/** Rejilla de 7 columnas (lunes a domingo) con los días del mes; los días con registro van rellenos. */
@Composable
private fun RejillaMes(
    mes: YearMonth,
    diasConRegistro: Set<LocalDate>,
    onDiaClick: (LocalDate) -> Unit,
) {
    val hoy = LocalDate.now()
    // Casillas vacías antes del día 1 (lunes = 0 … domingo = 6).
    val huecos = mes.atDay(1).dayOfWeek.value - 1

    Column(Modifier.widthIn(max = ANCHO_MAXIMO)) {
        // Fila con las iniciales de los días de la semana.
        Row(Modifier.fillMaxWidth()) {
            DIAS_SEMANA.forEach { inicial ->
                Text(
                    text = inicial,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
        ) {
            // Primero los huecos, luego un día por casilla.
            items(huecos) { Box(Modifier.aspectRatio(1f)) }
            items(mes.lengthOfMonth()) { i ->
                val dia = mes.atDay(i + 1)
                CeldaDia(
                    dia = dia,
                    conRegistro = dia in diasConRegistro,
                    esHoy = dia == hoy,
                    onClick = { onDiaClick(dia) },
                )
            }
        }
    }
}

/** Casilla de un día: círculo relleno si tiene registro y borde si es hoy. */
@Composable
private fun CeldaDia(
    dia: LocalDate,
    conRegistro: Boolean,
    esHoy: Boolean,
    onClick: () -> Unit,
) {
    val colores = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .aspectRatio(1f)
            .padding(3.dp)
            .clip(CircleShape)
            .background(if (conRegistro) colores.primary else Color.Transparent)
            .then(if (esHoy) Modifier.border(2.dp, colores.tertiary, CircleShape) else Modifier)
            .clickable(onClick = onClick),
    ) {
        Text(
            text = dia.dayOfMonth.toString(),
            color = if (conRegistro) colores.onPrimary else colores.onSurface,
        )
    }
}

/** Diálogo para elegir qué conjunto te pusiste un día, o quitar el que había. */
@Composable
private fun ElegirConjuntoDialog(
    dia: LocalDate,
    conjuntos: List<Conjunto>,
    conjuntoActualId: Long?,
    onElegir: (Long) -> Unit,
    onQuitar: (() -> Unit)?, // null si ese día no tiene registro (no se enseña «Quitar»).
    onCerrar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(dia.format(FORMATO_DIA).replaceFirstChar { it.uppercase() }) }, // «Lunes 30 de noviembre».
        text = {
            if (conjuntos.isEmpty()) {
                Text("Aún no tienes conjuntos. Crea uno en Conjuntos y vuelve aquí.")
            } else {
                // Lista de conjuntos; el que ya estaba apuntado lleva un check.
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items(conjuntos, key = { it.id }) { conjunto ->
                        ListItem(
                            headlineContent = { Text(conjunto.nombre) },
                            trailingContent = {
                                if (conjunto.id == conjuntoActualId) {
                                    Icon(Icons.Default.Check, contentDescription = "Apuntado este día")
                                }
                            },
                            modifier = Modifier.clickable { onElegir(conjunto.id) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) { Text("Cerrar") }
        },
        dismissButton = onQuitar?.let { quitar ->
            { TextButton(onClick = quitar) { Text("Quitar") } }
        },
    )
}

// Ancho máximo del calendario para que en tablet no se estire de lado a lado.
private val ANCHO_MAXIMO = 600.dp

// Formatos de fecha en español.
private val ESPANOL: Locale = Locale.forLanguageTag("es-ES")
private val FORMATO_MES: DateTimeFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", ESPANOL)
private val FORMATO_DIA: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", ESPANOL)

// Iniciales de lunes a domingo.
private val DIAS_SEMANA = listOf("L", "M", "X", "J", "V", "S", "D")
