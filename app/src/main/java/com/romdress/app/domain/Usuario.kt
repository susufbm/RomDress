package com.romdress.app.domain

/** Usuario con sesión iniciada. Ahora el uid es local; con Firebase será el uid de Firebase Auth. */
data class Usuario(
    val uid: String,
    val email: String,
)