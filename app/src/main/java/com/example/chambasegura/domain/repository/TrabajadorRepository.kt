package com.example.chambasegura.domain.repository

import com.example.chambasegura.domain.model.Trabajador
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de acceso a los profesionales del catalogo.
 *
 * La UI nunca habla con Room directamente: solo con esta interfaz. Eso permite
 * sustituir la implementacion local por una remota sin tocar los ViewModels
 * (principio de sustitucion de interfaces / arquitectura por capas).
 */
interface TrabajadorRepository {

    /** Listado reactivamente: cada cambio en la tabla emite una lista nueva. */
    fun observarTrabajadores(): Flow<List<Trabajador>>

    fun observarTrabajador(id: Long): Flow<Trabajador?>

    /** Busca por nombre, oficio o colonia y opcionalmente filtra por categoria. */
    fun buscar(
        texto: String = "",
        categoria: String? = null,
        soloDisponibles: Boolean = false
    ): Flow<List<Trabajador>>

    suspend fun obtener(id: Long): Trabajador?

    /** Inserta una resena y recalcula el promedio y el total del trabajador. */
    suspend fun calificar(trabajadorId: Long, estrellas: Int, comentario: String, cliente: String)

    suspend fun contarTrabajadores(): Int
}
