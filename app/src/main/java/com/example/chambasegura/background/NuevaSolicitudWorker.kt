package com.example.chambasegura.background

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import com.example.chambasegura.domain.repository.TrabajadorRepository

/**
 * Worker que avisa en segundo plano cuando llega una solicitud.
 *
 * Extiende [CoroutineWorker] y entrega `Result.success()` / `Result.failure()`
 * de forma explicita: `success` cuando el aviso se mostro (o cuando el usuario
 * no concedio el permiso, que no es un error del trabajo) y `failure` cuando
 * algo fallo de verdad. Las anotaciones `@HiltWorker` + `@AssistedInject`
 * permiten inyectar dependencias del grafo de Hilt dentro del worker.
 */
@HiltWorker
class NuevaSolicitudWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val trabajadorRepository: TrabajadorRepository,
    private val notificacionHelper: NotificacionHelper
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val trabajadorId = inputData.getLong(EXTRA_TRABAJADOR_ID, -1L)
        val cliente = inputData.getString(EXTRA_CLIENTE) ?: ""
        val oficio = inputData.getString(EXTRA_OFICIO) ?: ""

        return try {
            if (trabajadorId == -1L) {
                // Entrada incompleta: se descarta el trabajo como fallido para
                // que WorkManager no lo reintente con los mismos datos.
                return Result.failure()
            }

            val perfil = trabajadorRepository.obtener(trabajadorId)
            val titulo = oficio.ifBlank { perfil?.oficio ?: "servicio" }

            notificacionHelper.notificarSolicitud(titulo, cliente)
            Result.success()
        } catch (e: Exception) {
            // Solo se marca fallido el error irrecuperable; un fallo transitorio
            // (por ejemplo red) se reintentaria con Result.retry().
            Result.failure()
        }
    }

    companion object {
        const val NOMBRE = "nueva-solicitud"
        const val EXTRA_TRABAJADOR_ID = "trabajadorId"
        const val EXTRA_CLIENTE = "cliente"
        const val EXTRA_OFICIO = "oficio"
    }
}
