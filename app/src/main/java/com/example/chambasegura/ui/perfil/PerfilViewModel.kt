package com.example.chambasegura.ui.perfil

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chambasegura.domain.model.Resena
import com.example.chambasegura.domain.model.Trabajador
import com.example.chambasegura.domain.repository.ResenaRepository
import com.example.chambasegura.domain.repository.TrabajadorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Estado de la ficha del trabajador: datos + resenas en un solo flujo. */
data class EstadoPerfil(
    val trabajador: Trabajador? = null,
    val resenas: List<Resena> = emptyList(),
    val cargando: Boolean = true
) {
    val existe: Boolean get() = trabajador != null
}

/**
 * ViewModel de la ficha profesional.
 *
 * Los dos `Flow` de Room se exponen por separado y la UI los combina: asi el
 * perfil se actualiza en vivo si se agrega una resena desde otra pantalla,
 * sin recargar nada.
 */
@HiltViewModel
class PerfilViewModel @Inject constructor(
    trabajadorRepository: TrabajadorRepository,
    resenaRepository: ResenaRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val trabajadorId: Long = checkNotNull(savedStateHandle["trabajadorId"])

    val trabajador: StateFlow<Trabajador?> = trabajadorRepository
        .observarTrabajador(trabajadorId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val resenas: StateFlow<List<Resena>> = resenaRepository
        .observarResenas(trabajadorId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val id: Long get() = trabajadorId
}
