package com.example.chambasegura.domain.model

/** Estados posibles de una solicitud de servicio. */
enum class EstadoSolicitud(val titulo: String) {
    PENDIENTE("Pendiente"),
    ACEPTADA("Aceptada"),
    EN_CAMINO("En camino"),
    COMPLETADA("Completada"),
    CANCELADA("Cancelada")
}

/**
 * Solicitud de servicio que un cliente envia a un trabajador.
 * Se persiste en Room y es el objeto que dispara la notificacion en segundo
 * plano mediante WorkManager.
 */
data class Solicitud(
    val id: Long,
    val trabajadorId: Long,
    val clienteId: Long,
    val clienteNombre: String,
    val oficio: String,
    val descripcion: String,
    val fecha: String,
    val hora: String,
    val direccion: String,
    val colonia: String,
    val fotoUri: String?,
    val estado: EstadoSolicitud,
    val montoEstimado: Int
)
