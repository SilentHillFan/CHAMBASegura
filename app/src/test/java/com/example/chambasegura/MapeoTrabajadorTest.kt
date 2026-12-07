package com.example.chambasegura

import com.example.chambasegura.data.local.entity.TrabajadorEntity
import com.example.chambasegura.data.repository.aModelo
import com.example.chambasegura.domain.model.Categoria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Prueba la traduccion entidad de Room -> modelo de dominio, en particular el
 * aplanado de colonias (se guarda como texto y se recupera como lista).
 */
class MapeoTrabajadorTest {

    private fun entidad(colonias: String = "Centro, Tres Rios, Guadalupe") =
        TrabajadorEntity(
            id = 7,
            nombre = "Luis Angel Cruz",
            oficio = "Electricista",
            categoria = "ELECTRICISTA",
            calificacion = 4.9,
            totalResenas = 87,
            precioDesde = 250,
            colonias = colonias,
            disponibleHoy = true,
            verificado = true,
            experienciaAnios = 12,
            descripcion = "Instalaciones y tableros",
            telefono = "6671234501",
            serviciosRealizados = 340
        )

    @Test
    fun `las colonias separadas por comas se convierten en lista`() {
        val modelo = entidad().aModelo()
        assertEquals(listOf("Centro", "Tres Rios", "Guadalupe"), modelo.colonias)
    }

    @Test
    fun `una colonia sola no genera elementos vacios`() {
        val modelo = entidad(colonias = "Centro").aModelo()
        assertEquals(listOf("Centro"), modelo.colonias)
    }

    @Test
    fun `los campos numericos y booleanos viajan sin perdida`() {
        val modelo = entidad().aModelo()
        assertEquals(7L, modelo.id)
        assertEquals(4.9, modelo.calificacion, 0.0001)
        assertEquals(87, modelo.totalResenas)
        assertEquals(250, modelo.precioDesde)
        assertTrue(modelo.disponibleHoy)
        assertTrue(modelo.verificado)
        assertEquals(12, modelo.experienciaAnios)
    }

    @Test
    fun `una categoria desconocida cae en un valor por defecto en lugar de fallar`() {
        val modelo = entidad().copy(categoria = "NO_EXISTE").aModelo()
        assertEquals(Categoria.ALBANIL, modelo.categoria)
    }

    @Test
    fun `una categoria valida se conserva`() {
        assertEquals(Categoria.ELECTRICISTA, entidad().aModelo().categoria)
        assertEquals(Categoria.PLOMERO, entidad().copy(categoria = "PLOMERO").aModelo().categoria)
    }
}
