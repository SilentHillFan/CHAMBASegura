package com.example.chambasegura.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Solicitud de servicio.
 *
 * La relacion con el trabajador es por clave foranea para que, si el catalogo
 * cambia, no queden solicitudes apuntando a un registro inexistente. Los datos
 * que el trabajador necesita ver (oficio, nombre del cliente) se copian en la
 * fila para no requerir un join en la notificacion de WorkManager.
 */
@Entity(
    tableName = "solicitudes",
    foreignKeys = [
        ForeignKey(
            entity = TrabajadorEntity::class,
            parentColumns = ["id"],
            childColumns = ["trabajadorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("trabajadorId"), Index("clienteId")]
)
data class SolicitudEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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
    val estado: String,
    val montoEstimado: Int,
    val creadoEn: Long = System.currentTimeMillis()
)
