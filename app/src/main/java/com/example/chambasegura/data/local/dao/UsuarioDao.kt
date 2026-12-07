package com.example.chambasegura.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.chambasegura.data.local.entity.UsuarioEntity

@Dao
interface UsuarioDao {

    /** indice unico sobre `correo`, por eso la consulta es puntual. */
    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun porCorreo(correo: String): UsuarioEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: UsuarioEntity): Long

    @Query("UPDATE usuarios SET esVerificado = 1 WHERE id = :id")
    suspend fun marcarVerificado(id: Long)

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contar(): Int
}
