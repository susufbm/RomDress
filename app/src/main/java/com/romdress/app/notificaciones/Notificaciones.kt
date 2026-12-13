package com.romdress.app.notificaciones

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.romdress.app.MainActivity

/**
 * Crea y enseña las notificaciones de la app. Al tocarlas se abre la pantalla correspondiente
 * mediante un enlace (deep link) que entiende el NavHost: romdress://calendario o romdress://estadisticas.
 */
object Notificaciones {

    // Enlaces que abren cada pantalla; NavigationWrapper los registra con navDeepLink.
    const val ENLACE_CALENDARIO = "romdress://calendario"
    const val ENLACE_ESTADISTICAS = "romdress://estadisticas"

    private const val CANAL = "recordatorios"
    private const val ID_RECORDATORIO = 1
    private const val ID_SIN_USO = 2

    /** «¿Qué te has puesto hoy?» → abre el calendario. */
    fun mostrarRecordatorio(context: Context) = mostrar(
        context = context,
        id = ID_RECORDATORIO,
        titulo = "¿Qué te has puesto hoy?",
        texto = "Apúntalo en el calendario para llevar la cuenta de tus prendas.",
        enlace = ENLACE_CALENDARIO,
    )

    /** Aviso de prendas que llevan más de 90 días sin usarse → abre las estadísticas. */
    fun mostrarSinUso(context: Context, cuantas: Int) = mostrar(
        context = context,
        id = ID_SIN_USO,
        titulo = if (cuantas == 1) "Tienes 1 prenda sin usar" else "Tienes $cuantas prendas sin usar",
        texto = "Llevan más de 90 días en el armario sin salir. Échales un vistazo.",
        enlace = ENLACE_ESTADISTICAS,
    )

    // El canal agrupa las notificaciones en los ajustes del móvil; crearlo varias veces no hace nada.
    private fun crearCanal(context: Context) {
        val canal = NotificationChannelCompat.Builder(CANAL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName("Recordatorios")
            .setDescription("Recordatorio diario del calendario y aviso de prendas sin usar")
            .build()
        NotificationManagerCompat.from(context).createNotificationChannel(canal)
    }

    // Comprueba el permiso (Android 13+), crea el canal y publica la notificación con su enlace.
    @SuppressLint("MissingPermission") // El permiso se comprueba justo antes.
    private fun mostrar(context: Context, id: Int, titulo: String, texto: String, enlace: String) {
        val sinPermiso = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (sinPermiso) return
        crearCanal(context)

        // Intent explícito a MainActivity con el enlace como dato; CLEAR_TASK para empezar la navegación desde cero.
        val intent = Intent(Intent.ACTION_VIEW, enlace.toUri(), context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        val alTocar = PendingIntent.getActivity(
            context, id, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(alTocar)
            .setAutoCancel(true) // Desaparece al tocarla.
            .build()
        NotificationManagerCompat.from(context).notify(id, notificacion)
    }
}
