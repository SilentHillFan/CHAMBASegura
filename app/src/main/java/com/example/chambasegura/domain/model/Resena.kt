package com.example.chambasegura.domain.model

/**
 * Resena que un cliente deja a un trabajador. Al crearla se recalcula el
 * promedio que se muestra en el listado (ver [domain.repository.TrabajadorRepository.calificar]).
 */
data class Resena(
    val id: Long,
    val trabajadorId: Long,
    val clienteNombre: String,
    val estrellas: Int,
    val comentario: String,
    val fecha: String
)
