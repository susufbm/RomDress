package com.romdress.app.notificaciones

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Programa y cancela los trabajos periódicos de WorkManager. WorkManager los guarda y los vuelve
 * a lanzar aunque se cierre la app o se reinicie el móvil, así que basta con programarlos una vez.
 */
@Singleton
class ProgramadorNotificaciones @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val workManager: WorkManager
        get() = WorkManager.getInstance(context)

    /** Recordatorio cada día a las 21:00 y aviso de prendas sin usar cada semana (domingo por la tarde, aprox.). */
    fun programar() {
        val diario = PeriodicWorkRequestBuilder<RecordatorioDiarioWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(msHasta(HORA_RECORDATORIO), TimeUnit.MILLISECONDS) // Primer aviso a la hora fijada.
            .build()
        val semanal = PeriodicWorkRequestBuilder<PrendasSinUsoWorker>(7, TimeUnit.DAYS)
            .setInitialDelay(msHasta(HORA_SIN_USO), TimeUnit.MILLISECONDS)
            .build()
        // Un nombre único por trabajo: si ya estaba programado, se actualiza en vez de duplicarse.
        workManager.enqueueUniquePeriodicWork(TRABAJO_DIARIO, ExistingPeriodicWorkPolicy.UPDATE, diario)
        workManager.enqueueUniquePeriodicWork(TRABAJO_SEMANAL, ExistingPeriodicWorkPolicy.UPDATE, semanal)
    }

    /** Quita los dos trabajos (recordatorios desactivados). */
    fun cancelar() {
        workManager.cancelUniqueWork(TRABAJO_DIARIO)
        workManager.cancelUniqueWork(TRABAJO_SEMANAL)
    }

    /** Lanza los dos trabajos una vez ahora mismo, para probar las notificaciones sin esperar. */
    fun probarAhora() {
        workManager.enqueue(
            OneTimeWorkRequestBuilder<RecordatorioDiarioWorker>()
                .setInputData(workDataOf(RecordatorioDiarioWorker.FORZAR to true))
                .build(),
        )
        workManager.enqueue(OneTimeWorkRequestBuilder<PrendasSinUsoWorker>().build())
    }

    // Milisegundos desde ahora hasta la próxima vez que el reloj marque [hora]:00 (hoy o mañana).
    private fun msHasta(hora: Int): Long {
        val ahora = LocalDateTime.now()
        var objetivo = ahora.toLocalDate().atTime(hora, 0)
        if (!objetivo.isAfter(ahora)) objetivo = objetivo.plusDays(1)
        return Duration.between(ahora, objetivo).toMillis()
    }

    private companion object {
        const val TRABAJO_DIARIO = "recordatorio_diario"
        const val TRABAJO_SEMANAL = "prendas_sin_uso"
        const val HORA_RECORDATORIO = 21
        const val HORA_SIN_USO = 19
    }
}
