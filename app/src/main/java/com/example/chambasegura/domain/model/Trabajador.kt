package com.example.chambasegura.domain.model

/**
 * Profesional disponible en CHAMBASegura.
 *
 * Modelo de dominio: no conoce Room, ni Compose, ni Hilt. La capa de datos
 * traduce sus entidades a este tipo mediante el mapper de [domain.repository.TrabajadorRepository].
 */
data class Trabajador(
    val id: Long,
    val nombre: String,
    val oficio: String,
    val categoria: Categoria,
    val calificacion: Double,
    val totalResenas: Int,
    val precioDesde: Int,
    val colonias: List<String>,
    val disponibleHoy: Boolean,
    val verificado: Boolean,
    val experienciaAnios: Int,
    val descripcion: String,
    val telefono: String,
    val serviciosRealizados: Int
)

/**
 * Categorias del catalogo de oficios. Cada una define el icono y el color
 * con el que se representa en el listado y en los filtros rapidos.
 */
enum class Categoria(val titulo: String, val claveIcono: String) {
    ELECTRICISTA("Electricista", "bolt"),
    PLOMERO("Plomero", "plumbing"),
    CARPINTERO("Carpintero", "carpenter"),
    PINTOR("Pintor", "format_paint"),
    ALBANIL("Albañil", "construction"),
    GASFITERO("Gasfitero", "gas_meter"),
    CELULAR("Reparación de celulares", "smartphone"),
    COMPUTADORA("Reparación de computadoras", "computer"),
    JARDINERO("Jardinero", "grass"),
    LIMPIEZA("Limpieza", "cleaning_services"),
    MUDANZA("Mudanzas", "local_shipping"),
    SEGURIDAD("Cerrajería", "lock")
}
