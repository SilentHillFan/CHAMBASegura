package com.example.chambasegura.background

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.WorkerParameters
import com.example.chambasegura.domain.repository.TrabajadorRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Trabajo periodico que refresca la disponibilidad del catalogo.
 *
 * Declara restricciones **explicitas de red y de bateria**: solo corre cuando
 * hay conexion (`NetworkType.CONNECTED`) y la bateria no esta baja
 * (`setRequiresBatteryNotLow`). Es la misma practica de la Practica 16, aqui
 * aplicada al contexto de la app de servicios.
 */
@HiltWorker
class RefrescoDisponibilidadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val trabajadorRepository: TrabajadorRepository,
    private val notificacionHelper: NotificacionHelper
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = try {
        val total = trabajadorRepository.contarTrabajadores()
        notificacionHelper.notificarRefresco(total)
        Result.success()
    } catch (e: Exception) {
        Result.failure()
    }

    companion object {
        const val NOMBRE = "refresco-disponibilidad"
        const val INTERVALO_HORAS = 6L

        /** Restricciones compartidas al encolar el trabajo. */
        fun restricciones(): Constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()
    }
}
