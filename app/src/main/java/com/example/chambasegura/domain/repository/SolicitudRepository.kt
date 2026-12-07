package com.example.chambasegura.domain.repository

import com.example.chambasegura.domain.model.Resena
import com.example.chambasegura.domain.model.Solicitud
import kotlinx.coroutines.flow.Flow

/** Contrato del ciclo de vida de una solicitud de servicio. */
interface SolicitudRepository {

    /** Emite las solicitudes del cliente en orden cronologico inverso. */
    fun observarSolicitudes(clienteId: Long): Flow<List<Solicitud>>

    suspend fun enviar(solicitud: NuevaSolicitud): Result<Long>

    suspend fun cambiarEstado(solicitudId: Long, estado: String)

    suspend fun obtener(solicitudId: Long): Solicitud?

    suspend fun contarSolicitudes(clienteId: Long): Int
}

/** Datos del formulario de la pantalla de tramite. */
data class NuevaSolicitud(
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
    val montoEstimado: Int
)

/** Contrato de las resenas que se muestran en el perfil del trabajador. */
interface ResenaRepository {
    fun observarResenas(trabajadorId: Long): Flow<List<Resena>>
    suspend fun contarResenas(trabajadorId: Long): Int
}
