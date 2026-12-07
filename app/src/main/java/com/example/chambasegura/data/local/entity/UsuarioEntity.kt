package com.example.chambasegura.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Cuenta de usuario. [correo] tiene indice unico para que el registro sea
 * idempotente y la consulta de login use un indice en lugar de un barrido.
 *
 * [contrasenaHash] es un hash SHA-256 con sal fija: en una app sin backend no
 * se puede usar bcrypt con salt aleatorio por registro sin persistir la sal,
 * pero nunca se guarda la contrasena en claro.
 */
@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["correo"], unique = true)]
)
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val correo: String,
    val contrasenaHash: String,
    val telefono: String,
    val colonia: String,
    val ineFrenteUri: String? = null,
    val ineReversoUri: String? = null,
    val selfieUri: String? = null,
    val esVerificado: Boolean = false
)
