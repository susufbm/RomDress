package com.romdress.app.notificaciones

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.romdress.app.data.RegistroUsoRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/**
 * Trabajo diario de WorkManager: si hoy todavía no hay nada apuntado en el calendario,
 * enseña «¿Qué te has puesto hoy?». Con FORZAR = true la enseña siempre (botón de prueba).
 */
class RecordatorioDiarioWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    // WorkManager crea el Worker él solo, así que las dependencias se piden a Hilt con un EntryPoint.
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencias {
        fun registroUsoRepository(): RegistroUsoRepository
    }

    override suspend fun doWork(): Result {
        val repo = EntryPointAccessors.fromApplication(applicationContext, Dependencias::class.java).registroUsoRepository()
        val yaApuntado = repo.registroDelDia(LocalDate.now()).first() != null // Lee una vez el Flow de Room.
        if (inputData.getBoolean(FORZAR, false) || !yaApuntado) {
            Notificaciones.mostrarRecordatorio(applicationContext)
        }
        return Result.success()
    }

    companion object {
        const val FORZAR = "forzar"
    }
}
