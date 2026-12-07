package com.example.chambasegura

import com.example.chambasegura.ui.auth.EstadoLogin
import com.example.chambasegura.ui.auth.EstadoRegistro
import com.example.chambasegura.ui.solicitud.EstadoFormulario
import com.example.chambasegura.ui.home.EstadoHome
import com.example.chambasegura.domain.model.Categoria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Prueba de la logica de habilitacion de botones y del progreso del registro.
 * Son propiedades derivadas del estado: si cambian, la UI se comporta distinto,
 * por lo que conviene bloquearlas con pruebas.
 */
class EstadosUiTest {

    @Test
    fun `el login solo se puede enviar con ambos campos capturados`() {
        assertFalse(EstadoLogin().puedeEnviar)
        assertFalse(EstadoLogin(correo = "a@b.com").puedeEnviar)
        assertFalse(EstadoLogin(contrasena = "123").puedeEnviar)
        assertTrue(EstadoLogin(correo = "a@b.com", contrasena = "123").puedeEnviar)
    }

    @Test
    fun `el progreso del registro refleja el paso actual`() {
        assertEquals(1f / 3f, EstadoRegistro(paso = 1).progreso, 0.001f)
        assertEquals(2f / 3f, EstadoRegistro(paso = 2).progreso, 0.001f)
        assertEquals(1f, EstadoRegistro(paso = 3).progreso, 0.001f)
    }

    @Test
    fun `el paso 1 completo exige todos los datos validos`() {
        val incompleto = EstadoRegistro(
            nombre = "Humberto Ayala",
            correo = "ayalahumberto200@gmail.com",
            contrasena = "secreta123",
            telefono = "6671234567",
            colonia = ""
        )
        assertFalse(incompleto.paso1Completo)

        assertTrue(incompleto.copy(colonia = "Centro").paso1Completo)
        assertFalse(incompleto.copy(colonia = "Centro", contrasena = "123").puedeAvanzar)
    }

    @Test
    fun `los documentos se exigen completos antes del paso 3`() {
        val paso2 = EstadoRegistro(paso = 2, ineFrenteUri = "content://frente")
        assertFalse(paso2.documentosCompletos)
        assertFalse(paso2.puedeAvanzar)

        val completo = paso2.copy(ineReversoUri = "content://reverso", selfieUri = "content://selfie")
        assertTrue(completo.documentosCompletos)
        assertTrue(completo.puedeAvanzar)
    }

    @Test
    fun `el formulario de solicitud requiere todos los campos obligatorios`() {
        val vacio = EstadoFormulario()
        assertFalse(vacio.valido)

        val casi = vacio.copy(
            descripcion = "Se necesita electricista para cambiar el tablero",
            fecha = "12/12/2026",
            hora = "10:30"
        )
        assertFalse(casi.valido) // falta direccion

        assertTrue(casi.copy(direccion = "Av. Universitarios 123", colonia = "Centro").valido)
    }

    @Test
    fun `la descripcion corta no valida el formulario`() {
        val corto = EstadoFormulario(
            descripcion = "arreglo",
            fecha = "12/12/2026",
            hora = "10:30",
            direccion = "Calle 1",
            colonia = "Centro"
        )
        assertFalse(corto.valido)
    }

    @Test
    fun `el titulo del listado refleja la categoria seleccionada`() {
        val sinFiltro = EstadoHome()
        assertEquals("12 profesionales cerca de ti", sinFiltro.tituloListado)

        val conFiltro = EstadoHome(categoria = Categoria.PLOMERO)
        assertEquals("Plomero", conFiltro.tituloListado)
    }

    @Test
    fun `los filtros activos se detectan correctamente`() {
        assertFalse(EstadoHome().hayFiltrosActivos)
        assertTrue(EstadoHome(textoBusqueda = "electricista").hayFiltrosActivos)
        assertTrue(EstadoHome(categoria = Categoria.PINTOR).hayFiltrosActivos)
        assertTrue(EstadoHome(soloDisponibles = true).hayFiltrosActivos)
    }
}
