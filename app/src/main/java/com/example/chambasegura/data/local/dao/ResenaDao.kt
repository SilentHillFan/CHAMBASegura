package com.example.chambasegura.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.chambasegura.data.local.entity.ResenaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResenaDao {

    @Query("SELECT * FROM resenas WHERE trabajadorId = :trabajadorId ORDER BY creadoEn DESC")
    fun observarPorTrabajador(trabajadorId: Long): Flow<List<ResenaEntity>>

    @Insert
    suspend fun insertar(resena: ResenaEntity): Long

    @Query("SELECT COUNT(*) FROM resenas WHERE trabajadorId = :trabajadorId")
    suspend fun contar(trabajadorId: Long): Int
}
