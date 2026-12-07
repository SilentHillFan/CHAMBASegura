package com.example.chambasegura.domain.repository

import com.example.chambasegura.domain.model.Usuario

/**
 * Contrato de autenticacion y registro.
 *
 * La app no tiene backend: las credenciales se validan contra Room y la
 * sesion se mantiene en memoria del ViewModel. Esta separacion deja el punto
 * exacto donde se conectaria una API real (sustituir la implementacion de
 * [data.repository.AuthRepositoryImpl] por una basada en Retrofit).
 */
interface AuthRepository {

    /** Registra la cuenta completa del cliente, incluyendo los URIs de la INE. */
    suspend fun registrar(usuario: NuevoUsuario): Result<Long>

    /** Devuelve el error en espanol, o null si las credenciales son correctas. */
    suspend fun iniciarSesion(correo: String, contrasena: String): Result<Usuario>

    suspend fun obtenerPorCorreo(correo: String): Usuario?

    suspend fun actualizarVerificacion(usuarioId: Long)
}

/** Datos de alta de cuenta; la contrasena se guarda hasheada, nunca en claro. */
data class NuevoUsuario(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val telefono: String,
    val colonia: String,
    val ineFrenteUri: String?,
    val ineReversoUri: String?,
    val selfieUri: String?
)
