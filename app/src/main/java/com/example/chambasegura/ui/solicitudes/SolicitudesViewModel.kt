package com.example.chambasegura.ui.solicitudes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chambasegura.di.SesionManager
import com.example.chambasegura.domain.model.Solicitud
import com.example.chambasegura.domain.repository.SolicitudRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Listado de solicitudes del cliente.
 *
 * El flujo de Room se queda activo mientras la pantalla esta visible: si la
 * app registra una solicitud nueva (en esta pantalla u otra), la lista se
 * actualiza sola sin llamar a "refrescar".
 */
@HiltViewModel
class SolicitudesViewModel @Inject constructor(
    solicitudRepository: SolicitudRepository,
    sesion: SesionManager
) : ViewModel() {

    private val clienteId: Long = sesion.actual?.id ?: -1L

    val solicitudes: StateFlow<List<Solicitud>> = solicitudRepository
        .observarSolicitudes(clienteId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
