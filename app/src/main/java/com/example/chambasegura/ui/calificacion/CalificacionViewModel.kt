package com.example.chambasegura.ui.calificacion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chambasegura.di.SesionManager
import com.example.chambasegura.domain.model.EstadoSolicitud
import com.example.chambasegura.domain.model.Solicitud
import com.example.chambasegura.domain.model.Trabajador
import com.example.chambasegura.domain.repository.SolicitudRepository
import com.example.chambasegura.domain.repository.TrabajadorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface EstadoCalificacion {
    data object Cargando : EstadoCalificacion
    data object Guardando : EstadoCalificacion
    data object Guardada : EstadoCalificacion
    data class Error(val mensaje: String) : EstadoCalificacion
}

/**
 * ViewModel de la pantalla de calificacion.
 *
 * La solicitud y el trabajador se observan desde Room; las estrellas y el
 * comentario viven en un estado local hasta que se confirma el envio, momento
 * en el que se escribe la resena y se recalcula el promedio del trabajador.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalificacionViewModel @Inject constructor(
    private val solicitudRepository: SolicitudRepository,
    private val trabajadorRepository: TrabajadorRepository,
    private val sesion: SesionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val solicitudId: Long = checkNotNull(savedStateHandle["solicitudId"])
    private val clienteId: Long = sesion.actual?.id ?: -1L

    /** Solicitud concreta de esta pantalla, filtrada del flujo del cliente. */
    val solicitud: StateFlow<Solicitud?> = solicitudRepository
        .observarSolicitudes(clienteId)
        .map { lista -> lista.firstOrNull { it.id == solicitudId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Se encadena el flujo de la solicitud con el del trabajador asociado. */
    val trabajador: StateFlow<Trabajador?> = solicitud
        .map { it?.trabajadorId ?: SIN_TRABAJADOR }
        .flatMapLatest { id -> trabajadorRepository.observarTrabajador(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _estrellas = MutableStateFlow(0)
    val estrellas: StateFlow<Int> = _estrellas.asStateFlow()

    private val _comentario = MutableStateFlow("")
    val comentario: StateFlow<String> = _comentario.asStateFlow()

    private val _estado = MutableStateFlow<EstadoCalificacion>(EstadoCalificacion.Cargando)
    val estado: StateFlow<EstadoCalificacion> = _estado.asStateFlow()

    fun calificar(estrellas: Int) {
        _estrellas.value = estrellas.coerceIn(1, 5)
        if (_estado.value is EstadoCalificacion.Error) {
            _estado.value = EstadoCalificacion.Cargando
        }
    }

    fun comentar(texto: String) {
        _comentario.value = texto
        if (_estado.value is EstadoCalificacion.Error) {
            _estado.value = EstadoCalificacion.Cargando
        }
    }

    /** Guarda la resena, recalcula el promedio y marca la solicitud como completada. */
    fun guardar() {
        val estrellas = _estrellas.value
        val trabajadorId = trabajador.value?.id

        if (estrellas !in 1..5) {
            _estado.value = EstadoCalificacion.Error("Selecciona de 1 a 5 estrellas")
            return
        }
        if (trabajadorId == null) {
            _estado.value = EstadoCalificacion.Error("La solicitud no esta disponible")
            return
        }

        _estado.value = EstadoCalificacion.Guardando
        viewModelScope.launch {
            try {
                trabajadorRepository.calificar(
                    trabajadorId = trabajadorId,
                    estrellas = estrellas,
                    comentario = _comentario.value,
                    cliente = sesion.actual?.nombre ?: "Cliente"
                )
                solicitudRepository.cambiarEstado(solicitudId, EstadoSolicitud.COMPLETADA.name)
                _estado.value = EstadoCalificacion.Guardada
            } catch (e: Exception) {
                _estado.value = EstadoCalificacion.Error(
                    e.message ?: "No se pudo guardar la calificacion"
                )
            }
        }
    }

    private companion object {
        const val SIN_TRABAJADOR = -1L
    }
}
