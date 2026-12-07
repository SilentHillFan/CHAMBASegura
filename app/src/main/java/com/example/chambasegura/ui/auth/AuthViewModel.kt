package com.example.chambasegura.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chambasegura.data.repository.ValidacionCuenta
import com.example.chambasegura.di.SesionManager
import com.example.chambasegura.domain.repository.AuthRepository
import com.example.chambasegura.domain.repository.NuevoUsuario
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel de login y registro.
 *
 * Expone dos flujos inmutables: el estado de los formularios y el resultado de
 * la peticion. La UI solo los observa con `collectAsState` y nunca muta nada,
 * lo que evita estados inconsistente entre recomposiciones (manejo de estados
 * de la rurbica: un unico origen de verdad).
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sesion: SesionManager
) : ViewModel() {

    private val _login = MutableStateFlow(EstadoLogin())
    val login: StateFlow<EstadoLogin> = _login.asStateFlow()

    private val _registro = MutableStateFlow(EstadoRegistro())
    val registro: StateFlow<EstadoRegistro> = _registro.asStateFlow()

    private val _estado = MutableStateFlow<EstadoAuth>(EstadoAuth.Inactivo)
    val estado: StateFlow<EstadoAuth> = _estado.asStateFlow()

    // ---------------------------------------------------------------- login

    fun cambiarCorreo(valor: String) = _login.update {
        it.copy(correo = valor, errorCorreo = null)
    }

    fun cambiarContrasena(valor: String) = _login.update {
        it.copy(contrasena = valor, errorContrasena = null)
    }

    fun alternarVisibilidadContrasena() = _login.update {
        it.copy(contrasenaVisible = !it.contrasenaVisible)
    }

    fun alternarRecordarme() = _login.update { it.copy(recordarme = !it.recordarme) }

    fun iniciarSesion() {
        val actual = _login.value
        val errorCorreo = if (!ValidacionCuenta.esCorreoValido(actual.correo))
            "Captura un correo valido" else null
        val errorContrasena = if (actual.contrasena.isBlank())
            "Captura tu contrasena" else null

        if (errorCorreo != null || errorContrasena != null) {
            _login.update { it.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena) }
            return
        }

        _estado.value = EstadoAuth.Cargando
        viewModelScope.launch {
            authRepository.iniciarSesion(actual.correo, actual.contrasena)
                .onSuccess { usuario ->
                    sesion.iniciar(usuario)
                    _estado.value = EstadoAuth.Autenticado
                }
                .onFailure { error ->
                    _estado.value = EstadoAuth.Error(
                        error.message ?: "No se pudo iniciar sesion"
                    )
                }
        }
    }

    fun limpiarError() {
        if (_estado.value is EstadoAuth.Error) _estado.value = EstadoAuth.Inactivo
    }

    // ------------------------------------------------------------- registro

    fun cambiarDatoRegistro(transform: (EstadoRegistro) -> EstadoRegistro) =
        _registro.update { transform(it).copy(errorPaso1 = null, errorDocumentos = null) }

    /** Valida el paso 1 antes de pasar a los documentos. */
    fun avanzarPaso() {
        val actual = _registro.value
        if (actual.paso == 1) {
            if (!actual.paso1Completo) {
                _registro.update {
                    it.copy(errorPaso1 = "Revisa los campos marcados: faltan datos o el formato no es valido")
                }
                return
            }
            _registro.update { it.copy(paso = 2, errorPaso1 = null) }
            return
        }
        if (actual.paso == 2) {
            if (!actual.documentosCompletos) {
                _registro.update {
                    it.copy(errorDocumentos = "Adjunta los tres documentos para continuar")
                }
                return
            }
            _registro.update { it.copy(paso = 3, errorDocumentos = null) }
        }
    }

    fun retrocederPaso() = _registro.update {
        it.copy(paso = (it.paso - 1).coerceAtLeast(1), errorPaso1 = null, errorDocumentos = null)
    }

    fun registrar() {
        val r = _registro.value
        val error = ValidacionCuenta.validar(r.aNuevoUsuario())
        if (error != null) {
            _registro.update { it.copy(errorPaso1 = error, paso = 1) }
            return
        }

        _estado.value = EstadoAuth.Cargando
        viewModelScope.launch {
            authRepository.registrar(r.aNuevoUsuario())
                .onSuccess { _estado.value = EstadoAuth.Registrado(r.nombre.trim()) }
                .onFailure { e ->
                    _estado.value = EstadoAuth.Error(e.message ?: "No se pudo crear la cuenta")
                }
        }
    }

    fun volverAlLogin(nombre: String) {
        val n = _registro.value.nombre
        _registro.value = EstadoRegistro(nombre = n)
        _login.update { it.copy(correo = _login.value.correo) }
        _estado.value = EstadoAuth.Inactivo
    }

    private fun EstadoRegistro.aNuevoUsuario() = NuevoUsuario(
        nombre = nombre,
        correo = correo,
        contrasena = contrasena,
        telefono = telefono,
        colonia = colonia,
        ineFrenteUri = ineFrenteUri,
        ineReversoUri = ineReversoUri,
        selfieUri = selfieUri
    )
}
