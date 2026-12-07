package com.example.chambasegura

import com.example.chambasegura.data.repository.ValidacionCuenta
import com.example.chambasegura.domain.repository.NuevoUsuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias de las reglas de negocio del registro.
 * Son pruebas puras de JVM: no necesitan emulador ni dispositivo.
 */
class ValidacionCuentaTest {

    private fun usuario(
        nombre: String = "Humberto Ayala",
        correo: String = "ayalahumberto200@gmail.com",
        contrasena: String = "secreta123",
        telefono: String = "6671234567",
        colonia: String = "Centro"
    ) = NuevoUsuario(
        nombre = nombre,
        correo = correo,
        contrasena = contrasena,
        telefono = telefono,
        colonia = colonia,
        ineFrenteUri = null,
        ineReversoUri = null,
        selfieUri = null
    )

    @Test
    fun `una cuenta completa es valida`() {
        assertNull(ValidacionCuenta.validar(usuario()))
    }

    @Test
    fun `un nombre muy corto produce error`() {
        val error = ValidacionCuenta.validar(usuario(nombre = "Hu"))
        assertNotNull(error)
        assertTrue(error!!.contains("nombre"))
    }

    @Test
    fun `un correo sin arroba produce error`() {
        val error = ValidacionCuenta.validar(usuario(correo = "ayalahumberto200gmail.com"))
        assertNotNull(error)
        assertTrue(error!!.contains("correo"))
    }

    @Test
    fun `una contrasena corta produce error`() {
        val error = ValidacionCuenta.validar(usuario(contrasena = "12345"))
        assertNotNull(error)
        assertTrue(error!!.contains("6 caracteres"))
    }

    @Test
    fun `un telefono incompleto produce error`() {
        val error = ValidacionCuenta.validar(usuario(telefono = "667123"))
        assertNotNull(error)
        assertTrue(error!!.contains("10 digitos"))
    }

    @Test
    fun `una colonia vacia produce error`() {
        val error = ValidacionCuenta.validar(usuario(colonia = "   "))
        assertNotNull(error)
        assertTrue(error!!.contains("colonia"))
    }

    @Test
    fun `el validador de correo acepta formatos reales`() {
        assertTrue(ValidacionCuenta.esCorreoValido("a@b.com"))
        assertTrue(ValidacionCuenta.esCorreoValido("luis.angel+cruz@dominio.mx"))
        assertFalse(ValidacionCuenta.esCorreoValido("sin-arroba.com"))
        assertFalse(ValidacionCuenta.esCorreoValido(" @ "))
        assertFalse(ValidacionCuenta.esCorreoValido(""))
    }

    @Test
    fun `el minimo de contrasena es de seis caracteres`() {
        assertEquals(6, ValidacionCuenta.MINIMO_CONTRASENA)
        assertFalse(ValidacionCuenta.esCorreoValido("no-es-correo"))
    }
}
