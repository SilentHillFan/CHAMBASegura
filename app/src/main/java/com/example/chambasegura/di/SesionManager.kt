package com.example.chambasegura.di

import com.example.chambasegura.domain.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sesion de la aplicacion.
 *
 * Es un contenedor de alcance [Singleton] con un [StateFlow]: cualquier
 * pantalla que necesite al usuario autenticado lo observa y se actualiza sola
 * cuando cambia. Al no vivir en un ViewModel, la sesion sobrevive a la
 * rotacion y a la navegacion entre pantallas.
 *
 * En una app con backend aqui se guardaria el token de acceso; al no haber
 * servidor, se conserva el objeto de dominio [Usuario].
 */
@Singleton
class SesionManager @Inject constructor() {

    private val _usuario = MutableStateFlow<Usuario?>(null)

    /** null significa "sin iniciar sesion" y la UI navega a login. */
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    fun iniciar(usuario: Usuario) {
        _usuario.value = usuario
    }

    fun cerrar() {
        _usuario.value = null
    }

    val actual: Usuario? get() = _usuario.value
}
