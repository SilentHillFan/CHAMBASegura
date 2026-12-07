package com.example.chambasegura.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.chambasegura.data.local.entity.SolicitudEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SolicitudDao {

    @Query("SELECT * FROM solicitudes WHERE clienteId = :clienteId ORDER BY creadoEn DESC")
    fun observarPorCliente(clienteId: Long): Flow<List<SolicitudEntity>>

    @Query("SELECT * FROM solicitudes WHERE id = :id")
    suspend fun porId(id: Long): SolicitudEntity?

    @Insert
    suspend fun insertar(solicitud: SolicitudEntity): Long

    @Query("UPDATE solicitudes SET estado = :estado WHERE id = :id")
    suspend fun cambiarEstado(id: Long, estado: String)

    @Query("SELECT COUNT(*) FROM solicitudes WHERE clienteId = :clienteId")
    suspend fun contarPorCliente(clienteId: Long): Int
}
