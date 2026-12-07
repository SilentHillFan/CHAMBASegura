package com.example.chambasegura.ui.solicitud

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chambasegura.di.SesionManager
import com.example.chambasegura.domain.model.Trabajador
import com.example.chambasegura.domain.repository.NuevaSolicitud
import com.example.chambasegura.domain.repository.SolicitudRepository
import com.example.chambasegura.domain.repository.TrabajadorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Resultado del envio: la UI muestra el comprobante y navega a calificacion. */
sealed interface EstadoEnvio {
    data object Editando : EstadoEnvio
    data object Enviando : EstadoEnvio
    data class Enviado(val solicitudId: Long) : EstadoEnvio
    data class Error(val mensaje: String) : EstadoEnvio
}

/** Formulario del tramite, con validacion en vivo por campo. */
data class EstadoFormulario(
    val descripcion: String = "",
    val fecha: String = "",
    val hora: String = "",
    val direccion: String = "",
    val colonia: String = "",
    val fotoUri: String? = null,
    val errorDescripcion: String? = null,
    val errorFecha: String? = null,
    val errorDireccion: String? = null
) {
    /** El boton de enviar solo se habilita con el formulario completo. */
    val valido: Boolean
        get() = descripcion.trim().length >= 10 &&
            fecha.isNotBlank() &&
            hora.isNotBlank() &&
            direccion.trim().isNotBlank() &&
            colonia.trim().isNotBlank()
}

/**
 * ViewModel de la pantalla de tramite.
 *
 * Mantiene el formulario en un [MutableStateFlow] y expone el trabajador como
 * flujo de Room, de modo que si el perfil cambia el resumen se actualiza.
 */
@HiltViewModel
class SolicitudViewModel @Inject constructor(
    private val solicitudRepository: SolicitudRepository,
    trabajadorRepository: TrabajadorRepository,
    private val sesion: SesionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val trabajadorId: Long = checkNotNull(savedStateHandle["trabajadorId"])

    val trabajador: StateFlow<Trabajador?> = trabajadorRepository
        .observarTrabajador(trabajadorId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _formulario = MutableStateFlow(EstadoFormulario())
    val formulario: StateFlow<EstadoFormulario> = _formulario.asStateFlow()

    private val _estado = MutableStateFlow<EstadoEnvio>(EstadoEnvio.Editando)
    val estado: StateFlow<EstadoEnvio> = _estado.asStateFlow()

    fun actualizar(transform: (EstadoFormulario) -> EstadoFormulario) = _formulario.update {
        transform(it).copy(errorDescripcion = null, errorFecha = null, errorDireccion = null)
    }

    fun enviar() {
        val f = _formulario.value
        val usuario = sesion.actual
        val perfil = trabajador.value

        val errorDescripcion = if (f.descripcion.trim().length < 10)
            "Describe el trabajo con al menos 10 caracteres" else null
        val errorFecha = if (f.fecha.isBlank() || f.hora.isBlank())
            "Selecciona fecha y hora" else null
        val errorDireccion = if (f.direccion.isBlank())
            "Captura la direccion del trabajo" else null

        if (errorDescripcion != null || errorFecha != null || errorDireccion != null) {
            _formulario.update {
                it.copy(
                    errorDescripcion = errorDescripcion,
                    errorFecha = errorFecha,
                    errorDireccion = errorDireccion
                )
            }
            return
        }
        if (usuario == null || perfil == null) {
            _estado.value = EstadoEnvio.Error("Inicia sesion para enviar la solicitud")
            return
        }

        _estado.value = EstadoEnvio.Enviando
        viewModelScope.launch {
            solicitudRepository.enviar(
                NuevaSolicitud(
                    trabajadorId = trabajadorId,
                    clienteId = usuario.id,
                    clienteNombre = usuario.nombre,
                    oficio = perfil.oficio,
                    descripcion = f.descripcion,
                    fecha = f.fecha,
                    hora = f.hora,
                    direccion = f.direccion,
                    colonia = f.colonia,
                    fotoUri = f.fotoUri,
                    montoEstimado = perfil.precioDesde
                )
            ).onSuccess { id ->
                _estado.value = EstadoEnvio.Enviado(id)
            }.onFailure { e ->
                _estado.value = EstadoEnvio.Error(
                    e.message ?: "No se pudo enviar la solicitud"
                )
            }
        }
    }

    fun reiniciar() {
        _formulario.value = EstadoFormulario()
        _estado.value = EstadoEnvio.Editando
    }
}
