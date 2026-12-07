package com.example.chambasegura

import com.example.chambasegura.data.local.Seguridad
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Garantiza que las contrasenas nunca se almacenan en texto plano y que el
 * hash es estable (mismo dato -> mismo hash) para poder validar el login.
 */
class SeguridadTest {

    @Test
    fun `el hash nunca contiene la contrasena en claro`() {
        val contrasena = "MiClaveSecreta2026"
        val hash = Seguridad.hash(contrasena)

        assertFalse(hash.contains(contrasena))
        assertEquals(64, hash.length) // SHA-256 = 32 bytes = 64 hex
    }

    @Test
    fun `la misma contrasena produce siempre el mismo hash`() {
        assertEquals(Seguridad.hash("chamba123"), Seguridad.hash("chamba123"))
    }

    @Test
    fun `contrasenas distintas producen hashes distintos`() {
        assertNotEquals(Seguridad.hash("chamba123"), Seguridad.hash("chamba124"))
    }

    @Test
    fun `coincide valida la contrasena correcta y rechaza la incorrecta`() {
        val hash = Seguridad.hash("secreta123")
        assertTrue(Seguridad.coincide("secreta123", hash))
        assertFalse(Seguridad.coincide("otraclave", hash))
    }

    @Test
    fun `el hash solo usa caracteres hexadecimales`() {
        assertTrue(Seguridad.hash("prueba").matches(Regex("^[0-9a-f]{64}$")))
    }
}
