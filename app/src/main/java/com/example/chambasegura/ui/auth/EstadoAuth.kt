package com.example.chambasegura.ui.auth

/** Estados que puede atravesar el flujo de acceso (login y registro). */
sealed interface EstadoAuth {
    /** Sin peticion en curso; los mensajes de error se muestran inline. */
    data object Inactivo : EstadoAuth

    data object Cargando : EstadoAuth

    /** Mensaje de error en espanol neutro listo para la UI. */
    data class Error(val mensaje: String) : EstadoAuth

    /** Credenciales validas: la navegacion se dispara desde aqui. */
    data object Autenticado : EstadoAuth

    /** Cuenta creada: se regresa al login con confirmacion. */
    data class Registrado(val nombre: String) : EstadoAuth
}

/** Estado completo de la pantalla de login. */
data class EstadoLogin(
    val correo: String = "",
    val contrasena: String = "",
    val contrasenaVisible: Boolean = false,
    val recordarme: Boolean = true,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null
) {
    /** El boton se habilita solo cuando ambos campos tienen contenido. */
    val puedeEnviar: Boolean get() = correo.isNotBlank() && contrasena.isNotBlank()
}

/**
 * Estado del registro en 3 pasos.
 *
 * Paso 1: datos de cuenta. Paso 2: INE frente/reverso y selfie (Photo Picker).
 * Paso 3: resumen y confirmacion. El progreso se deriva de [paso], de modo que
 * el LinearProgressIndicator nunca se desfasa de la UI.
 */
data class EstadoRegistro(
    val paso: Int = 1,
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val telefono: String = "",
    val colonia: String = "",
    val ineFrenteUri: String? = null,
    val ineReversoUri: String? = null,
    val selfieUri: String? = null,
    val errorPaso1: String? = null,
    val errorDocumentos: String? = null
) {
    val progreso: Float get() = paso / 3f

    val paso1Completo: Boolean
        get() = nombre.trim().length >= 3 &&
            Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(correo.trim()) &&
            contrasena.length >= 6 &&
            telefono.trim().length >= 10 &&
            colonia.trim().isNotEmpty()

    val documentosCompletos: Boolean
        get() = ineFrenteUri != null && ineReversoUri != null && selfieUri != null

    val puedeAvanzar: Boolean
        get() = when (paso) {
            1 -> paso1Completo
            2 -> documentosCompletos
            else -> true
        }
}
