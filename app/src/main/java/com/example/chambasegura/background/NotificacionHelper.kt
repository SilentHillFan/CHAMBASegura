package com.example.chambasegura.background

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Canal y emision de notificaciones.
 *
 * El canal se crea una sola vez (idempotente) y se usan prioridades distintas
 * para no confundir al usuario: `canal_solicitudes` para una solicitud que acaba de
 * llegar y `canal_refresco` para recordatorios de disponibilidad.
 */
@Singleton
class NotificacionHelper @Inject constructor(
    @ApplicationContext private val contexto: Context
) {

    companion object {
        const val CANAL_SOLICITUDES = "canal_solicitudes"
        const val CANAL_REFRESCO = "canal_refresco"
        private const val ID_NOTIFICACION = 1601
    }

    fun crearCanales() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = contexto.getSystemService(NotificationManager::class.java) ?: return

        val solicitudes = NotificationChannel(
            CANAL_SOLICITUDES,
            "Solicitudes de servicio",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Aviso cuando un cliente envia una solicitud"
        }

        val refresco = NotificationChannel(
            CANAL_REFRESCO,
            "Actualizaciones del catalogo",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Recordatorio periodico de disponibilidad"
        }

        manager.createNotificationChannel(solicitudes)
        manager.createNotificationChannel(refresco)
    }

    /**
     * Devuelve false si el sistema no nos dejo publicar (Android 13+ exige
     * que el usuario conceda POST_NOTIFICATIONS). El worker no falla por eso:
     * solo no muestra la alerta.
     */
    fun notificarSolicitud(oficio: String, cliente: String): Boolean {
        crearCanales()
        if (!puedeNotificar()) return false

        val notificacion = NotificationCompat.Builder(contexto, CANAL_SOLICITUDES)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Nueva solicitud de $oficio")
            .setContentText(cliente)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(contexto).notify(ID_NOTIFICACION, notificacion)
            true
        } catch (e: SecurityException) {
            false
        }
    }

    fun notificarRefresco(cantidad: Int): Boolean {
        crearCanales()
        if (!puedeNotificar()) return false

        val notificacion = NotificationCompat.Builder(contexto, CANAL_REFRESCO)
            .setSmallIcon(android.R.drawable.ic_popup_sync)
            .setContentTitle("Catalogo actualizado")
            .setContentText("$cantidad profesionales disponibles hoy")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(contexto).notify(ID_NOTIFICACION + 1, notificacion)
            true
        } catch (e: SecurityException) {
            false
        }
    }

    private fun puedeNotificar(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            contexto, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }
}
