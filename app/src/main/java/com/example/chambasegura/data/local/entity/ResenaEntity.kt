package com.example.chambasegura.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Resena dejada por un cliente a un trabajador. */
@Entity(
    tableName = "resenas",
    foreignKeys = [
        ForeignKey(
            entity = TrabajadorEntity::class,
            parentColumns = ["id"],
            childColumns = ["trabajadorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("trabajadorId")]
)
data class ResenaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trabajadorId: Long,
    val clienteNombre: String,
    val estrellas: Int,
    val comentario: String,
    val fecha: String,
    val creadoEn: Long = System.currentTimeMillis()
)
