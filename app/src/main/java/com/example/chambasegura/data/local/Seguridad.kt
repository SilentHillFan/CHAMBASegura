package com.example.chambasegura.data.local

import java.security.MessageDigest

/**
 * Utilidades de seguridad de las cuentas.
 *
 * La contrasena se almacena como SHA-256 con una sal fija de la aplicacion.
 * En un proyecto con backend real esto se reemplazaria por bcrypt/argon2 con
 * sal aleatoria por usuario; aqui se documenta la decision para que la suite
 * de pruebas pueda verificar que nunca se guarda texto plano.
 */
object Seguridad {

    private const val SAL = "CHAMBASegura::v1::"

    fun hash(contra: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((SAL + contra).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun coincide(contra: String, hashGuardado: String): Boolean =
        hash(contra) == hashGuardado
}
