package com.romdress.app.ui.components

import androidx.compose.ui.graphics.Color

/** "#RRGGBB" → Color. Si el texto no es válido, gris. */
fun String.toComposeColor(): Color = runCatching {
    Color(android.graphics.Color.parseColor(this))
}.getOrDefault(Color.Gray)

/** Colores predefinidos para elegir en el formulario (hasta que D meta Palette). */
val coloresBasicos: List<Pair<String, String>> = listOf(
    "Negro" to "#000000",
    "Blanco" to "#FFFFFF",
    "Gris" to "#9E9E9E",
    "Azul marino" to "#1A237E",
    "Azul" to "#1E88E5",
    "Rojo" to "#E53935",
    "Verde" to "#43A047",
    "Beige" to "#D7CCC8",
    "Marrón" to "#6D4C41",
    "Amarillo" to "#FDD835",
    "Rosa" to "#EC407A",
    "Morado" to "#8E24AA",
)
