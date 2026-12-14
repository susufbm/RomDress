package com.romdress.app.notificaciones

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.romdress.app.data.EstadisticasRepository
import com.romdress.app.data.PrendaRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Trabajo semanal de WorkManager: cuenta las prendas que llevan más de 90 días sin usarse
 * (o sin estrenar desde hace más de 90 días) y, si hay alguna, avisa.
 */
class PrendasSinUsoWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    // Dependencias pedidas a Hilt, igual que en RecordatorioDiarioWorker.
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencias {
        fun prendaRepository(): PrendaRepository
        fun estadisticasRepository(): EstadisticasRepository
    }

    override suspend fun doWork(): Result {
        val deps = EntryPointAccessors.fromApplication(applicationContext, Dependencias::class.java)
        val prendas = deps.prendaRepository().prendas.first()
        val ultimos = deps.estadisticasRepository().ultimoUsoPorPrenda.first()
        val limite = LocalDate.now().minusDays(DIAS_SIN_USO)

        // Desde cuándo no se usa: el último uso o, si nunca se ha llevado, el día que se dio de alta.
        val cuantas = prendas.count { p ->
            val desde = ultimos[p.id] ?: Instant.ofEpochMilli(p.fechaAlta).atZone(ZoneId.systemDefault()).toLocalDate()
            desde.isBefore(limite)
        }
        if (cuantas > 0) Notificaciones.mostrarSinUso(applicationContext, cuantas)
        return Result.success()
    }

    private companion object {
        const val DIAS_SIN_USO = 90L
    }
}
