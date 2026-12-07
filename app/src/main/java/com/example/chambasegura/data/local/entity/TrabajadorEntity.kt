package com.example.chambasegura.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Fila de la tabla `trabajadores`.
 *
 * [colonias] se guarda como texto separado por comas porque Room no tiene un
 * convertidor natural de listas y el catalogo es pequeno; el mapper lo separa
 * al recuperar el registro. [calificacion] y [totalResenas] se mantienen
 * denormalizados para poder ordenar el listado sin hacer join en cada consulta.
 */
@Entity(tableName = "trabajadores")
data class TrabajadorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val oficio: String,
    val categoria: String,
    val calificacion: Double,
    val totalResenas: Int,
    val precioDesde: Int,
    val colonias: String,
    val disponibleHoy: Boolean,
    val verificado: Boolean,
    val experienciaAnios: Int,
    val descripcion: String,
    val telefono: String,
    val serviciosRealizados: Int
)
