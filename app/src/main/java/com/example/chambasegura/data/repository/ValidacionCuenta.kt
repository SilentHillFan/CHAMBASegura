package com.example.chambasegura.data.repository

import com.example.chambasegura.domain.repository.NuevoUsuario

/**
 * Reglas de validacion del alta de cuenta, separadas de la UI para poder
 * probarlas como pruebas unitarias puras (sin Android ni Hilt).
 */
object ValidacionCuenta {

    const val MINIMO_CONTRASENA = 6

    /** Devuelve el primer mensaje de error, o null si todo es valido. */
    fun validar(usuario: NuevoUsuario): String? = when {
        usuario.nombre.trim().length < 3 -> "Captura tu nombre completo"
        !esCorreoValido(usuario.correo) -> "Captura un correo valido"
        usuario.contrasena.length < MINIMO_CONTRASENA ->
            "La contrasena debe tener al menos $MINIMO_CONTRASENA caracteres"
        usuario.telefono.trim().length < 10 -> "Captura un telefono de 10 digitos"
        usuario.colonia.trim().isEmpty() -> "Captura tu colonia"
        else -> null
    }

    fun esCorreoValido(correo: String): Boolean =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
            .matches(correo.trim())
}
