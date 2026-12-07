package com.example.chambasegura

import com.example.chambasegura.data.local.SeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifica la coherencia del catalogo sembrado: el promedio y el total que
 * anuncia el listado deben coincidir con las reseñas que realmente existen en
 * la tabla. Si no fuera asi, el perfil mostraria "87 resenas" con la lista
 * vacia (o con un promedio distinto), una contradiccion visible para el
 * usuario.
 */
class SeedDataTest {

    @Test
    fun `el_catalogo_tiene_doce_perfiles`() {
        assertEquals(12, SeedData.trabajadores.size)
    }

    @Test
    fun `cada_perfil_tiene_tantas_resenas_como_anuncia`() {
        SeedData.trabajadores.forEachIndexed { indice, perfil ->
            val id = (indice + 1).toLong()
            assertEquals(
                "totalResenas de ${perfil.nombre}",
                perfil.totalResenas,
                SeedData.resenasDe(id).size
            )
        }
    }

    @Test
    fun `el_promedio_de_las_resenas_coincide_con_la_calificacion_anunciada`() {
        SeedData.trabajadores.forEachIndexed { indice, perfil ->
            val resenas = SeedData.resenasDe((indice + 1).toLong())
            val promedio = resenas.map { it.estrellas }.average()

            assertEquals(
                "promedio de ${perfil.nombre}",
                perfil.calificacion,
                promedio,
                0.05 // tolerancia de redondeo a un decimal
            )
        }
    }

    @Test
    fun `las_resenas_pertenecen_a_un_trabajador_del_catalogo_y_tienen_estrellas_validas`() {
        val idsValidos = (1..SeedData.trabajadores.size).map { it.toLong() }.toSet()
        val resenas = SeedData.resenas()

        assertTrue(resenas.isNotEmpty())
        resenas.forEach { r ->
            assertTrue(r.trabajadorId in idsValidos)
            assertTrue(r.estrellas in 1..5)
            assertTrue(r.clienteNombre.isNotBlank())
            assertTrue(r.comentario.isNotBlank())
            assertTrue(r.fecha.matches(Regex("""\d{2}/\d{2}/\d{4}""")))
        }
    }

    @Test
    fun `las_resenas_de_cada_perfil_tienen_fechas_y_autores_distintos`() {
        val resenas = SeedData.resenasDe(1L)
        // Varios autores distintos (los 12 clientes giran entre las reseñas).
        assertTrue(resenas.map { it.clienteNombre }.distinct().size > 1)
        // Fechas: al menos dos distintas para que el orden sea estable.
        assertTrue(resenas.map { it.fecha }.distinct().size > 1)
        // creadoEn decreciente: la primera es la mas reciente.
        assertTrue(resenas.first().creadoEn > resenas.last().creadoEn)
    }
}
