package com.example.chambasegura.data.repository

import com.example.chambasegura.background.GestorTrabajos
import com.example.chambasegura.data.local.dao.ResenaDao
import com.example.chambasegura.data.local.dao.SolicitudDao
import com.example.chambasegura.data.local.entity.ResenaEntity
import com.example.chambasegura.data.local.entity.SolicitudEntity
import com.example.chambasegura.domain.model.EstadoSolicitud
import com.example.chambasegura.domain.model.Resena
import com.example.chambasegura.domain.model.Solicitud
import com.example.chambasegura.domain.repository.NuevaSolicitud
import com.example.chambasegura.domain.repository.ResenaRepository
import com.example.chambasegura.domain.repository.SolicitudRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SolicitudRepositoryImpl @Inject constructor(
    private val solicitudDao: SolicitudDao,
    private val gestorTrabajos: GestorTrabajos
) : SolicitudRepository {

    override fun observarSolicitudes(clienteId: Long): Flow<List<Solicitud>> =
        solicitudDao.observarPorCliente(clienteId).map { lista -> lista.map { it.aModelo() } }

    override suspend fun enviar(solicitud: NuevaSolicitud): Result<Long> {
        if (solicitud.descripcion.trim().length < 10) {
            return Result.failure(IllegalArgumentException(
                "Describe el trabajo con al menos 10 caracteres"
            ))
        }
        if (solicitud.direccion.isBlank()) {
            return Result.failure(IllegalArgumentException("Captura la direccion del trabajo"))
        }
        val id = solicitudDao.insertar(
            SolicitudEntity(
                trabajadorId = solicitud.trabajadorId,
                clienteId = solicitud.clienteId,
                clienteNombre = solicitud.clienteNombre,
                oficio = solicitud.oficio,
                descripcion = solicitud.descripcion.trim(),
                fecha = solicitud.fecha,
                hora = solicitud.hora,
                direccion = solicitud.direccion.trim(),
                colonia = solicitud.colonia,
                fotoUri = solicitud.fotoUri,
                estado = EstadoSolicitud.PENDIENTE.name,
                montoEstimado = solicitud.montoEstimado
            )
        )
        // El aviso se dispara desde aqui para que ocurra aunque la UI se cierre
        // inmediatamente despues del envio: WorkManager garantiza que el
        // trabajo se ejecute en segundo plano.
        gestorTrabajos.avisarNuevaSolicitud(
            trabajadorId = solicitud.trabajadorId,
            cliente = solicitud.clienteNombre,
            oficio = solicitud.oficio
        )
        return Result.success(id)
    }

    override suspend fun cambiarEstado(solicitudId: Long, estado: String) =
        solicitudDao.cambiarEstado(solicitudId, estado)

    override suspend fun obtener(solicitudId: Long): Solicitud? =
        solicitudDao.porId(solicitudId)?.aModelo()

    override suspend fun contarSolicitudes(clienteId: Long): Int =
        solicitudDao.contarPorCliente(clienteId)
}

@Singleton
class ResenaRepositoryImpl @Inject constructor(
    private val resenaDao: ResenaDao
) : ResenaRepository {

    override fun observarResenas(trabajadorId: Long): Flow<List<Resena>> =
        resenaDao.observarPorTrabajador(trabajadorId).map { lista -> lista.map { it.aModelo() } }

    override suspend fun contarResenas(trabajadorId: Long): Int =
        resenaDao.contar(trabajadorId)
}

private fun SolicitudEntity.aModelo(): Solicitud = Solicitud(
    id = id,
    trabajadorId = trabajadorId,
    clienteId = clienteId,
    clienteNombre = clienteNombre,
    oficio = oficio,
    descripcion = descripcion,
    fecha = fecha,
    hora = hora,
    direccion = direccion,
    colonia = colonia,
    fotoUri = fotoUri,
    estado = runCatching { EstadoSolicitud.valueOf(estado) }
        .getOrDefault(EstadoSolicitud.PENDIENTE),
    montoEstimado = montoEstimado
)

private fun ResenaEntity.aModelo(): Resena = Resena(
    id = id,
    trabajadorId = trabajadorId,
    clienteNombre = clienteNombre,
    estrellas = estrellas,
    comentario = comentario,
    fecha = fecha
)
