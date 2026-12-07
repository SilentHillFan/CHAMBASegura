package com.example.chambasegura.domain.model

/**
 * Cuenta de usuario de la aplicacion.
 *
 * [ineFrenteUri], [ineReversoUri] y [selfieUri] guardan los URIs que devolvio
 * el Photo Picker; no se copian binarios a la base de datos, solo la referencia,
 * de acuerdo a lo justificado en la Actividad 6.1 (analisis de requerimientos de UI).
 */
data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val colonia: String,
    val ineFrenteUri: String? = null,
    val ineReversoUri: String? = null,
    val selfieUri: String? = null,
    val esVerificado: Boolean = false
)
