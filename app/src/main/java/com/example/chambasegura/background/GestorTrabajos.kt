package com.example.chambasegura.background

import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Unica puerta de entrada a WorkManager desde la app.
 *
 * Concentrar aqui el encolado evita que la logica de segundo plano quede
 * repartida por ViewModels o repositorios: cualquier cambio en los nombres,
 * las restricciones o las politicas de reintento se hace en un solo archivo.
 */
@Singleton
class GestorTrabajos @Inject constructor(
    private val workManager: WorkManager
) {

    /**
     * Encola el aviso de una solicitud recien creada. Es un trabajo unico con
     * nombre estable para que dos envios seguidos no acumulen notificaciones
     * duplicadas.
     */
    fun avisarNuevaSolicitud(trabajadorId: Long, cliente: String, oficio: String) {
        val peticion = OneTimeWorkRequestBuilder<NuevaSolicitudWorker>()
            .setInputData(
                workDataOf(
                    NuevaSolicitudWorker.EXTRA_TRABAJADOR_ID to trabajadorId,
                    NuevaSolicitudWorker.EXTRA_CLIENTE to cliente,
                    NuevaSolicitudWorker.EXTRA_OFICIO to oficio
                )
            )
            .build()

        workManager.enqueueUniqueWork(
            NuevaSolicitudWorker.NOMBRE,
            androidx.work.ExistingWorkPolicy.KEEP,
            peticion
        )
    }

    /**
     * Programa el refresco periodico con restricciones de red y batería.
     * `KEEP` hace que el encolado sea idempotente: si ya existe, no se duplica.
     */
    fun programarRefresco() {
        val peticion = PeriodicWorkRequestBuilder<RefrescoDisponibilidadWorker>(
            repeatInterval = RefrescoDisponibilidadWorker.INTERVALO_HORAS,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        )
            .setConstraints(RefrescoDisponibilidadWorker.restricciones())
            .build()

        workManager.enqueueUniquePeriodicWork(
            RefrescoDisponibilidadWorker.NOMBRE,
            ExistingPeriodicWorkPolicy.KEEP,
            peticion
        )
    }
}
